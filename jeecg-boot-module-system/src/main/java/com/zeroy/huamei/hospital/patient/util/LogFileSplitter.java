package com.zeroy.huamei.hospital.patient.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class LogFileSplitter {
    // 50MB in bytes (50 * 1024 * 1024)
    private static final long CHUNK_SIZE = 50 * 1024 * 1024;

    public static void main(String[] args) {
        String sourceFilePath = "C:\\Users\\齐英伟\\Downloads\\jeecgBoot (56).log";
        File sourceFile = new File(sourceFilePath);

        // 检查文件是否存在
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.out.println("文件不存在或不是一个有效的文件: " + sourceFilePath);
            return;
        }

        try {
            splitLogFile(sourceFile);
            System.out.println("文件拆分完成!");
        } catch (IOException e) {
            System.err.println("拆分文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 将日志文件按指定大小拆分
     */
    private static void splitLogFile(File sourceFile) throws IOException {
        String sourceFileName = sourceFile.getName();
        String parentDir = sourceFile.getParent();

        // 如果没有父目录，使用当前工作目录
        if (parentDir == null) {
            parentDir = System.getProperty("user.dir");
        }

        try (BufferedInputStream bis = new BufferedInputStream(Files.newInputStream(Paths.get(sourceFile.getPath())))) {
            byte[] buffer = new byte[8192]; // 8KB缓冲区
            int bytesRead;
            long totalBytesRead = 0;
            int chunkNumber = 1;

            // 创建第一个输出文件
            BufferedOutputStream bos = createOutputFile(parentDir, sourceFileName, chunkNumber);

            while ((bytesRead = bis.read(buffer)) != -1) {
                // 检查是否达到拆分大小
                if (totalBytesRead + bytesRead > CHUNK_SIZE) {
                    // 计算当前文件还能写入多少字节
                    int bytesToWrite = (int) (CHUNK_SIZE - totalBytesRead);

                    // 写入剩余部分到当前文件
                    bos.write(buffer, 0, bytesToWrite);
                    bos.close();

                    // 准备下一个文件
                    chunkNumber++;
                    bos = createOutputFile(parentDir, sourceFileName, chunkNumber);

                    // 写入剩余数据到新文件
                    bos.write(buffer, bytesToWrite, bytesRead - bytesToWrite);

                    // 更新总字节数
                    totalBytesRead = bytesRead - bytesToWrite;
                } else {
                    // 直接写入当前文件
                    bos.write(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;
                }
            }

            // 关闭最后一个输出流
            bos.close();
        }
    }

    /**
     * 创建输出文件并返回对应的输出流
     */
    private static BufferedOutputStream createOutputFile(String parentDir, String sourceFileName, int chunkNumber) throws IOException {
        // 构建输出文件名，如 "app.log" 会变成 "app.log.part1", "app.log.part2" 等
        String outputFileName = String.format("%s.part%d", sourceFileName, chunkNumber);
        File outputFile = new File(parentDir, outputFileName);

        System.out.println("创建拆分文件: " + outputFile.getAbsolutePath());
        return new BufferedOutputStream(Files.newOutputStream(Paths.get(outputFile.getPath())));
    }
}
