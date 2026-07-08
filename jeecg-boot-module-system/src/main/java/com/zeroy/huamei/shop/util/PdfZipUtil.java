package com.zeroy.huamei.shop.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.zeroy.huamei.shop.dto.SwkDataDTO;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

public class PdfZipUtil {

    /**
     * 下载PDF链接列表并打包成ZIP压缩包
     * @param pdfUrlList PDF链接列表
     * @param zipFileName 压缩包名称（前端下载的文件名）
     * @return ResponseEntity<byte[]> 直接返回给前端的压缩包流
     * @throws IOException 下载/压缩异常
     */
    public static ResponseEntity<byte[]> downloadPdfAndZip(
            HttpServletRequest request,
            List<SwkDataDTO> pdfUrlList,
            String zipFileName) throws IOException {

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipArchiveOutputStream zipOut = new ZipArchiveOutputStream(baos)) {

            for (int i = 0; i < pdfUrlList.size(); i++) {
                SwkDataDTO dto = pdfUrlList.get(i);

                if (dto == null ||
                        dto.getCaPdfFilePath() == null ||
                        dto.getCaPdfFilePath().trim().isEmpty()) {
                    continue;
                }

                String pdfUrl = dto.getCaPdfFilePath();
                String consignee = dto.getConsignee();
                String medicalRecordTime = DateUtil.formatDateTime(dto.getMedicalRecordTime());

                String safeName = (consignee != null ? consignee.trim() : "未知姓名")
                        .replaceAll("[\\\\/:*?\"<>|]", "_");

                String time = "未知时间";
                if (StringUtils.isNotBlank(medicalRecordTime) &&
                        medicalRecordTime.length() >= 19) {
                    // 固定格式：2025-01-01 14:30:22 → 20250101_143022
                    time = medicalRecordTime.substring(0, 19)
                            .replace("-", "")
                            .replace(" ", "_")
                            .replace(":", "");
                }

                String pdfFileName = safeName + "_" + time + ".pdf";

                // 防止极端情况重名
                if (i > 0) {
                    pdfFileName = safeName + "_" + time + "_" + (i + 1) + ".pdf";
                }


                try (InputStream pdfInputStream = downloadPdfFromUrl(pdfUrl)) {
                    if (pdfInputStream == null) {
                        continue; // 下载失败跳过
                    }

                    ZipArchiveEntry entry = new ZipArchiveEntry(pdfFileName);
                    zipOut.putArchiveEntry(entry);
                    IOUtils.copy(pdfInputStream, zipOut);
                    zipOut.closeArchiveEntry();
                }
                // 注意：这里不需要手动 close pdfInputStream，因为上面用了 try-with-resources
            }

            zipOut.finish();
            HttpHeaders headers = new HttpHeaders();
            String encodedFileName = FileNameEncodeUtil.encodeDownloadFileName(request, zipFileName + ".zip");
            headers.add("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);
            headers.setContentType(MediaType.parseMediaType("application/zip"));
            headers.setContentLength(baos.size());

            return new ResponseEntity<>(baos.toByteArray(), headers, HttpStatus.OK);

        } catch (Exception e) {
            throw new IOException("PDF下载并打包压缩包失败：" + e.getMessage(), e);
        }
    }

    /**
     * 从URL下载PDF文件，返回输入流
     * @param pdfUrl PDF链接
     * @return InputStream PDF输入流（下载失败返回null）
     */
    private static InputStream downloadPdfFromUrl(String pdfUrl) {
        try {
            // 方式1：使用hutool的HTTP工具（支持各种协议，推荐）
            return HttpRequest.get(pdfUrl)
                    .timeout(10000) // 超时时间10秒
                    .execute()
                    .bodyStream();
        } catch (Exception e) {
            System.err.println("下载PDF失败，URL：" + pdfUrl + "，原因：" + e.getMessage());
            return null;
        }
    }
}
