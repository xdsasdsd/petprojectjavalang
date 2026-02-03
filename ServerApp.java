package com.example.filetransfer;

import com.example.filetransfer.common.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.concurrent.*;

public class ServerApp {
    private static final int DEFAULT_PORT = 4040;
    private static final int BUFFER_SIZE = 8192;

    public static void main(String[] args) throws IOException {
        int port = args.length > 1 && args[0].equals("-p") ? Integer.parseInt(args[1]) : DEFAULT_PORT;

        // Пул потоков - более эффективный способ управления потоками в Java
        ExecutorService executor = Executors.newCachedThreadPool();
        ServerSocket serverSocket = new ServerSocket(port);

        // Shutdown Hook для корректного завершения
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            executor.shutdownNow(); // Прерываем все активные задачи
            try {
                if (!serverSocket.isClosed()) {
                    serverSocket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }));

        System.out.println("Server listening on port " + port);

        while (!serverSocket.isClosed()) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Accepted connection from " + clientSocket.getRemoteSocketAddress());
                executor.submit(() -> handleClient(clientSocket));
            } catch (IOException e) {
                if (serverSocket.isClosed()) {
                    System.out.println("Server socket closed, stopping.");
                } else {
                    e.printStackTrace();
                }
            }
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (DataInputStream in = new DataInputStream(clientSocket.getInputStream());
             DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream())) {

            byte opCode = in.readByte();
            int pathLength = in.readInt();
            String remotePath = new String(in.readNBytes(pathLength));

            if (opCode == OperationType.GET.value) { // Клиент хочет скачать
                handleGetRequest(out, remotePath);
            } else if (opCode == OperationType.PUT.value) { // Клиент хочет загрузить
                handlePutRequest(in, out, remotePath);
            }
        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) { /* ignore */ }
        }
    }

    private static void handleGetRequest(DataOutputStream out, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            out.writeByte(ResponseStatus.ERROR_FILE_NOT_FOUND.value);
            return;
        }

        out.writeByte(ResponseStatus.OK.value);
        long fileSize = Files.size(path);
        out.writeLong(fileSize);

        try (InputStream fileIn = Files.newInputStream(path)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = fileIn.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
        System.out.println("Sent file: " + filePath);
    }

    private static void handlePutRequest(DataInputStream in, DataOutputStream out, String filePath) throws IOException {
        long fileSize = in.readLong();
        out.writeByte(ResponseStatus.OK.value); // Готов принимать

        Path tempPath = Paths.get(filePath + ".part");
        try (OutputStream fileOut = Files.newOutputStream(tempPath)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            long bytesReceived = 0;
            while (bytesReceived < fileSize) {
                int bytesToRead = (int) Math.min(buffer.length, fileSize - bytesReceived);
                int bytesRead = in.read(buffer, 0, bytesToRead);
                if (bytesRead == -1) break;
                fileOut.write(buffer, 0, bytesRead);
                bytesReceived += bytesRead;
            }
        }

        Files.move(tempPath, Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Received file: " + filePath);
    }
}