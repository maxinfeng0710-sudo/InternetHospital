package com.zeroy.huamei.common;

import java.io.*;

public class LogSplitter {
    private static final long SPLIT_SIZE = 200 * 1024 * 1024; // 200MB
    private static final int BUFFER_SIZE = 8192; // 8KB缓冲区

    //日志分割 大日志
    public static void main(String[] args) {
        // 直接指定文件路径，无需命令行参数
        String sourceFilePath = "E:/桌面/日志文件/jeecgBoot.log";
        File sourceFile = new File(sourceFilePath);

        try {
            splitLogFile(sourceFile);
            System.out.println("日志分割完成!");
        } catch (IOException e) {
            System.err.println("分割过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void splitLogFile(File sourceFile) throws IOException {
        if (!sourceFile.exists()) {
            throw new FileNotFoundException("源文件不存在: " + sourceFile.getAbsolutePath());
        }

        if (!sourceFile.isFile()) {
            throw new IOException("指定路径不是文件: " + sourceFile.getAbsolutePath());
        }

        String baseName = getBaseFileName(sourceFile.getName());
        String extension = getFileExtension(sourceFile.getName());
        File parentDir = sourceFile.getParentFile();

        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;

        try {
            bis = new BufferedInputStream(new FileInputStream(sourceFile));
            byte[] buffer = new byte[BUFFER_SIZE];
            long bytesWritten = 0;
            int partNumber = 1;
            int bytesRead;

            while ((bytesRead = bis.read(buffer)) != -1) {
                if (bos == null || bytesWritten + bytesRead > SPLIT_SIZE) {
                    if (bos != null) {
                        bos.close();
                    }

                    String partFileName = String.format("%s_%03d%s",
                            baseName, partNumber++, extension);
                    File partFile = new File(parentDir, partFileName);
                    bos = new BufferedOutputStream(new FileOutputStream(partFile));
                    bytesWritten = 0;
                    System.out.println("创建分割文件: " + partFile.getName());
                }

                bos.write(buffer, 0, bytesRead);
                bytesWritten += bytesRead;
            }
        } finally {
            if (bos != null) try { bos.close(); } catch (IOException ignored) {}
            if (bis != null) try { bis.close(); } catch (IOException ignored) {}
        }
    }

    private static String getBaseFileName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
    }

    private static String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? "" : fileName.substring(dotIndex);
    }
}
