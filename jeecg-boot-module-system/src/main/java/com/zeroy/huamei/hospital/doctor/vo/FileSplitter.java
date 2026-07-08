package com.zeroy.huamei.hospital.doctor.vo;

import java.io.*;

public class FileSplitter {

    public static void splitFile(String sourceFilePath, String targetDirPath, int chunkSizeMB) throws IOException {
        File sourceFile = new File(sourceFilePath);
        FileInputStream fis = new FileInputStream(sourceFile);

        // 每个分段的字节大小（200MB）
        int chunkSize = chunkSizeMB * 1024 * 1024;
        byte[] buffer = new byte[1024 * 1024]; // 1MB 缓冲区

        int bytesRead;
        int partNumber = 1;
        long bytesWritten = 0;
        FileOutputStream fos = null;

        while ((bytesRead = fis.read(buffer)) != -1) {
            // 如果还没有写文件或超过分段大小，就创建新文件
            if (fos == null || bytesWritten >= chunkSize) {
                if (fos != null) {
                    fos.close();
                }

                String partFileName = String.format("%s/part_%03d", targetDirPath, partNumber++);
                fos = new FileOutputStream(partFileName);
                bytesWritten = 0;
            }

            fos.write(buffer, 0, bytesRead);
            bytesWritten += bytesRead;
        }

        if (fos != null) {
            fos.close();
        }

        fis.close();
        System.out.println("分割完成。共生成 " + (partNumber - 1) + " 个文件。");
    }

    public static void main(String[] args) {
        try {
            String sourceFile = "E:\\桌面\\域名\\jeecgBoot.log";    // 原始大文件路径
            String outputDir = "E:\\桌面\\域名\\shuju";             // 存放小文件的目录
            int chunkSizeMB = 200;                                // 每段 200MB

            // 创建输出目录（如果不存在）
            new File(outputDir).mkdirs();

            splitFile(sourceFile, outputDir, chunkSizeMB);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

