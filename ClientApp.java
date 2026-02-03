package com.example.filetransfer;

import com.example.filetransfer.common.*;
import com.example.filetransfer.utils.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

public class ClientApp {
    private static final int DEFAULT_PORT = 4040;
    private static final int DEFAULT_CHUNK_SIZE = 8192;
    private static volatile Path tempFilePath = null; // Для удаления при Ctrl-C

    public static void main(String[] args) throws IOException {
        Map<String, String> params = parseArgs(args);
        
        String srcArg = params.get("-src");
        String dstArg = params.get("-dst");
        int port = Integer.parseInt(params.getOrDefault("-p", String.valueOf(DEFAULT_PORT)));
        int chunkSize = Integer.parseInt(params.getOrDefault("-chunk", String.valueOf(DEFAULT_CHUNK_SIZE)));

        OperationType opType;
        String serverIp, remotePath, localPath;

        if (dstArg.contains(":")) { // PUT: client -src local -dst ip:remote
            opType = OperationType.PUT;
            localPath = srcArg;
            serverIp = dstArg.split(":")[0];
            remotePath = dstArg.split(":")[1];
        } else { // GET: client -src ip:remote -dst local
            opType = OperationType.GET;
            localPath = dstArg;
            serverIp = srcArg.split(":")[0];
            remotePath = srcArg.split(":")[1];
        }

        // Shutdown hook для корректного удаления временного файла
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (tempFilePath != null) {
                System.out.println("\nInterrupt received, deleting temporary file...");
                try {
                    FileUtils.delete(tempFilePath);
                } catch (IOException e) { e.printStackTrace(); }
            }
        }));

        try (Socket socket = new Socket(serverIp, port);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {
            
            System.out.println("Connected to server " + serverIp + ":" + port);

            out.writeByte(opType.value);
            out.writeInt(remotePath.length());
            out.write(remotePath.getBytes());

            if (opType == OperationType.GET) {
                executeGet(in, localPath, chunkSize);
            } else {
                executePut(out, in, localPath, chunkSize);
            }
        }
    }

    private static void executeGet(DataInputStream in, String localPath, int chunkSize) throws IOException {
        byte status = in.readByte();
        if (status != ResponseStatus.OK.value) {
            System.err.println("Server error: " + ResponseStatus.fromByte(status));
            return;
        }

        long fileSize = in.readLong();
        System.out.println("Downloading file (" + fileSize + " bytes)...");
        tempFilePath = Paths.get(localPath + ".part");

        try (OutputStream fileOut = Files.newOutputStream(tempFilePath)) {
            byte[] buffer = new byte[chunkSize];
            long bytesReceived = 0;
            while (bytesReceived < fileSize) {
                int bytesToRead = (int) Math.min(buffer.length, fileSize - bytesReceived);
                int bytesRead = in.read(buffer, 0, bytesToRead);
                if (bytesRead == -1) break;
                fileOut.write(buffer, 0, bytesRead);
                bytesReceived += bytesRead;
                ProgressPrinter.printProgress(bytesReceived, fileSize);
            }
        }
        
        FileUtils.move(tempFilePath, Paths.get(localPath));
        System.out.println("File downloaded successfully.");
        tempFilePath = null; // Сбрасываем, чтобы hook не сработал
    }

    private static void executePut(DataOutputStream out, DataInputStream in, String localPath, int chunkSize) throws IOException {
        Path path = Paths.get(localPath);
        if(!Files.exists(path)) { System.err.println("Local file not found: " + localPath); return; }

        long fileSize = Files.size(path);
        out.writeLong(fileSize); // Отправляем размер файла

        byte status = in.readByte();
        if (status != ResponseStatus.OK.value) { System.err.println("Server denied upload"); return; }
        
        System.out.println("Uploading file (" + fileSize + " bytes)...");
        try (InputStream fileIn = Files.newInputStream(path)) {
            byte[] buffer = new byte[chunkSize];
            long bytesSent = 0;
            int bytesRead;
            while ((bytesRead = fileIn.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
                bytesSent += bytesRead;
                ProgressPrinter.printProgress(bytesSent, fileSize);
            }
        }
        System.out.println("File uploaded successfully.");
    }
    
    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("-") && i + 1 < args.length) {
                params.put(args[i], args[i+1]);
                i++;
            }
        }
        return params;
    }
}