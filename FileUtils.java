package com.example.filetransfer.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Аналог "библиотеки для работы с ФС"
public class FileUtils {
    public static void move(Path source, Path destination) throws IOException {
        Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void delete(Path path) throws IOException {
        Files.deleteIfExists(path);
    }
}