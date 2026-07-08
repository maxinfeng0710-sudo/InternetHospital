package com.zeroy.huamei.hospital.yanXiaoYiSession.util;

import org.apache.commons.compress.utils.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;

public class ImgToPdfUtil {

    /**
     * 支持png jpg
     * @param base64Image
     * @return
     */
    public static String imgBase64ToPdfBase64(String base64Image) {
        PDDocument document = new PDDocument();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            // 解码Base64图片并保存为临时文件
            byte[] decodedBytes = Base64.getDecoder().decode(base64Image);
            ByteArrayInputStream bais = new ByteArrayInputStream(decodedBytes);

            // 使用 PDFBox 创建 PDF
            PDImageXObject pdImage = PDImageXObject.createFromByteArray(document, IOUtils.toByteArray(bais), "image");
            float imageWidth = pdImage.getWidth();
            float imageHeight = pdImage.getHeight();

            // 创建一个页面并将其大小设置为与图像大小一致
            PDPage page = new PDPage(new PDRectangle(imageWidth, imageHeight));
            document.addPage(page);

            // 开始一个内容流，将图像绘制到页面上
            PDPageContentStream contentStream = new PDPageContentStream(document, page);
            contentStream.drawImage(pdImage, 0, 0, imageWidth, imageHeight);
            contentStream.close();

            // 保存文档到 ByteArrayOutputStream
            document.save(baos);

            // 转换为 Base64 编码字符串
            byte[] pdfBytes = baos.toByteArray();
            return Base64.getEncoder().encodeToString(pdfBytes);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            try {
                document.close();
                baos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


}
