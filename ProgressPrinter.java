package com.example.filetransfer.utils;

import java.io.PrintStream;

// Аналог "динамической библиотеки для печати прогресса"
public class ProgressPrinter {
    public static void printProgress(long currentBytes, long totalBytes) {
        PrintStream out = System.out;
        if (totalBytes <= 0) return;

        double percentage = 100.0 * currentBytes / totalBytes;
        // \r (возврат каретки) обновляет строку в консоли
        out.printf("\rTransferred %d bytes / %d bytes (%.2f%%)", currentBytes, totalBytes, percentage);
        out.flush();

        if (currentBytes == totalBytes) {
            out.println();
        }
    }
}