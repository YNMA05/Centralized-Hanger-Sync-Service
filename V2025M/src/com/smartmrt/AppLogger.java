/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.smartmrt;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AppLogger {

    private static final String LOG_DIR = "D:\\V20Logs";

    private AppLogger() {
        // prevent new instance
    }

    public static void log(String message) {
        try {
            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyyMMdd");
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");

            LocalDateTime now = LocalDateTime.now();
            String date = dateFmt.format(now);
            String timestamp = timeFmt.format(now);

            Path logDir = Paths.get(LOG_DIR);
            Files.createDirectories(logDir);

            Path logFile = logDir.resolve("DebugLog_" + date + ".txt");

            String fullMsg = timestamp + "    " + message + System.lineSeparator();

            Files.write(
                logFile,
                fullMsg.getBytes(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}