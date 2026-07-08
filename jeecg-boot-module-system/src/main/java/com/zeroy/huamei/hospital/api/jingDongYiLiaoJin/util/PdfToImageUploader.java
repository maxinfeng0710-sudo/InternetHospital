package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util;

import com.obs.services.ObsClient;
import com.obs.services.model.PutObjectResult;
import com.zeroy.huamei.common.ZosUtil;
import com.zeroy.huamei.common.huaweiyun.bos.properties.HuaweiyunBOSProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.joda.time.DateTime;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.net.ssl.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class PdfToImageUploader {

    private final HuaweiyunBOSProperties huaweiyunBOSProperties;

    public PdfToImageUploader(HuaweiyunBOSProperties huaweiyunBOSProperties) {
        this.huaweiyunBOSProperties = huaweiyunBOSProperties;
    }

    public static void main(String[] args) throws Exception {
        String uniqueString = UUID.randomUUID().toString();
        System.out.println(uniqueString);
    }

    public String shangChuan(String pdfUrl) throws IOException {
        List<BufferedImage> images = convertPdfToImagesZos(pdfUrl);
        BufferedImage mergedImage = mergeImages(images);
        String uploadUrl = saveImageZos(mergedImage);
        log.info("转换图片：{}",uploadUrl);
        return uploadUrl;
    }


    private static List<BufferedImage> convertPdfToImagesZos(String pdfUrl) throws IOException {
        List<BufferedImage> images = new ArrayList<>();
        HttpURLConnection connection = null;
        InputStream in = null;

        try {
            // 创建URL对象
            URL url = new URL(pdfUrl);

            // 处理HTTPS连接
            if ("https".equalsIgnoreCase(url.getProtocol())) {
                // 创建信任所有证书的SSL上下文
                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, new TrustManager[]{
                        new X509TrustManager() {
                            @Override
                            public X509Certificate[] getAcceptedIssuers() { return null; }
                            @Override
                            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                            @Override
                            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                        }
                }, new java.security.SecureRandom());

                // 设置HTTPS连接工厂
                HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());

                // 创建HostnameVerifier并设置为信任所有主机名
                HostnameVerifier allHostsValid = (hostname, session) -> true;
                HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

                // 打开HTTPS连接
                connection = (HttpsURLConnection) url.openConnection();
            } else {
                // 打开HTTP连接
                connection = (HttpURLConnection) url.openConnection();
            }

            // 设置连接超时和读取超时
            connection.setConnectTimeout(10000); // 10秒
            connection.setReadTimeout(30000);    // 30秒

            // 设置请求头
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            // 获取响应码
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP请求失败，响应码: " + responseCode);
            }

            // 获取输入流
            in = connection.getInputStream();

            // 加载并处理PDF文件
            try (PDDocument document = PDDocument.load(in)) {
                PDFRenderer pdfRenderer = new PDFRenderer(document);
                for (int i = 0; i < document.getNumberOfPages(); i++) {
                    BufferedImage image = pdfRenderer.renderImageWithDPI(i, 300, ImageType.RGB);
                    images.add(image);
                }
            }
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new IOException("SSL配置错误", e);
        } finally {
            // 关闭资源
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    // 忽略
                }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }

        return images;
    }
    private static List<BufferedImage> convertPdfToImages(String pdfUrl) throws IOException {
        List<BufferedImage> images = new ArrayList<>();
        try (InputStream in = new URL(pdfUrl).openStream(); PDDocument document = PDDocument.load(in)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            for (int i = 0; i < document.getNumberOfPages(); i++) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(i, 300, ImageType.RGB);
                images.add(image);
            }
        }
        return images;
    }

    private static BufferedImage mergeImages(List<BufferedImage> images) {
        int width = images.get(0).getWidth();
        int height = images.stream().mapToInt(BufferedImage::getHeight).sum();
        BufferedImage combined = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int y = 0;
        for (BufferedImage img : images) {
            combined.getGraphics().drawImage(img, 0, y, null);
            y += img.getHeight();
        }
        return combined;
    }

    private static String saveImageZos(BufferedImage image) throws IOException {
        // 目录结构：年/月/日
        String directory = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        // 生成随机文件名
        String randomFileName = UUID.randomUUID().toString().replace("-", "");

        // 完整文件路径：目录/随机文件名.jpg
        String imageFilename = directory + "/" + randomFileName + ".jpg";

        // 将BufferedImage转换为字节数组
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", baos);
        byte[] imageBytes = baos.toByteArray();

        // 创建MultipartFile对象
        InputStream inputStream = new ByteArrayInputStream(imageBytes);
        MultipartFile multipartFile = new MockMultipartFile(
                imageFilename,          // 文件名（带路径）
                randomFileName + ".jpg", // 原始文件名（不含路径）
                "image/jpeg",
                inputStream
        );

        // 调用upload方法上传到天翼云
        return ZosUtil.upload(multipartFile);
    }

    private static File saveImage(BufferedImage image, String pdfUrl,String upload) throws IOException {
        // 目标目录
        File file = new File(upload + File.separator + "pdfImage" + File.separator);
        if (!file.exists()) {
            file.mkdirs();// 创建文件根目录
        }
        String pdfFilename = pdfUrl.substring(pdfUrl.lastIndexOf("/") + 1, pdfUrl.lastIndexOf("."));
        String imageFilename =  pdfFilename + ".jpg";
        String savePath = file.getPath() + File.separator + imageFilename;
        File savefile = new File(savePath);
        ImageIO.write(image, "jpg", savefile);
        return savefile;
    }


    public String upload(InputStream inputStream, String originalFilename) {
        // 创建ObsClient实例
        ObsClient obsClient = new ObsClient(
                huaweiyunBOSProperties.getAccessKeyId(),
                huaweiyunBOSProperties.getSecretAccessKey(),
                huaweiyunBOSProperties.getEndpoint()
        );
        try {
            // 根据年月日创建一个文件夹，方便管理图片信息
            String pkgName = new DateTime().toString("yyyy/MM/dd") + "/";
            // 使用文件流的方式上传 -- 创建PutObject请求
            PutObjectResult result = obsClient.putObject(huaweiyunBOSProperties.getBucketName(), pkgName + originalFilename, inputStream);
            return result.getObjectUrl();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return "";
        } finally {
            try {
                obsClient.close(); // 关闭资源
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
