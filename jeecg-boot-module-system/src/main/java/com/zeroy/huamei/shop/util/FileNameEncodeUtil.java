package com.zeroy.huamei.shop.util;

import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 下载文件名编码工具（兼容所有浏览器）
 */
public class FileNameEncodeUtil {

    /**
     * 处理下载文件名的中文乱码问题
     * @param request HTTP请求（用于识别浏览器类型）
     * @param fileName 原始文件名（如：数维康PDF文件包）
     * @return 编码后的文件名（适配浏览器）
     */
    public static String encodeDownloadFileName(HttpServletRequest request, String fileName) {
        try {
            // 仅做一次URL编码，替换空格（核心：避免重复编码）
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8.name())
                    .replace("+", "%20");
        } catch (Exception e) {
            // 兜底：ISO-8859-1编码
            return new String(fileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1);
        }
    }
}
