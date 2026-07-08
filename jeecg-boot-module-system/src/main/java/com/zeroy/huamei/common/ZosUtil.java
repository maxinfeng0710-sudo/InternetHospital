package com.zeroy.huamei.common;

import cn.hutool.core.util.RandomUtil;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.jeecg.common.api.vo.Result;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author MXF
 * @date 2025/5/21
 */

@Slf4j
@Component
public class ZosUtil {


    private static String accessKey = "780c57a018679d309711";

    private static String secretKey = "434ed4078e2ae1a9bc8438c2afa37edf338ae7bc";

    private static String endpoint = "oos-cn.ctyunapi.cn";

    private static String bucketName = "internetceshi";


    @Value("${zos.config.access-key}")
    public void setAccessKey(String accessKey) {
        ZosUtil.accessKey = accessKey;
    }

    @Value("${zos.config.secret-key}")
    public void setSecretKey(String secretKey) {
        ZosUtil.secretKey = secretKey;
    }

    @Value("${zos.config.endpoint}")
    public void setEndpoint(String endpoint) {
        ZosUtil.endpoint = endpoint;
    }

    @Value("${zos.config.bucket}")
    public void setBucketName(String bucketName) {
        ZosUtil.bucketName = bucketName;
    }

    public static Result<?> upload(MultipartFile[] files) {
        // 参数校验
        if (files == null || files.length == 0) {
            return Result.error("上传文件不能为空");
        }

        // 初始化S3客户端（提取到循环外避免重复创建）
        BasicAWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        ClientConfiguration clientConfiguration = new ClientConfiguration();
        clientConfiguration.setConnectionTimeout(5000);
        clientConfiguration.setSocketTimeout(30000);

        AwsClientBuilder.EndpointConfiguration endpointConfiguration =
                new AwsClientBuilder.EndpointConfiguration(endpoint, "cn");

        AmazonS3 s3 = AmazonS3ClientBuilder.standard()
                .withClientConfiguration(clientConfiguration)
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withEndpointConfiguration(endpointConfiguration)
                .build();

        // 存储所有文件的上传结果
        List<Map<String, Object>> uploadResults = new ArrayList<>();
        boolean allSuccess = true;

        try {
            allSuccess = isAllSuccessArray(files, s3, uploadResults, allSuccess);

            // 返回最终结果
            Map<String, Object> data = new HashMap<>();
            data.put("results", uploadResults);

            return allSuccess ?
                    Result.OK("所有文件上传成功", data) :
                    Result.error("部分文件上传失败", data);

        } catch (Exception e) {
            log.error("上传过程发生未知异常: {}", e.getMessage(), e);
            return Result.error("上传失败: " + e.getMessage());
        } finally {
            // 关闭客户端释放资源
            if (s3 != null) {
                s3.shutdown();
            }
        }
    }

    public static MultipartFile convertUrlToMultipartFile(String fileUrl) {
        URL url = null;
        try {
            url = new URL(fileUrl);
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        String contentType = "application/pdf"; // 根据实际情况调整

        // 创建一个临时文件项
        FileItem fileItem = new DiskFileItemFactory().createItem(
                "file",
                contentType,
                false,
                fileName
        );

        // 将URL内容写入文件项
        try (InputStream inputStream = url.openStream();
             OutputStream outputStream = fileItem.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                try {
                    outputStream.write(buffer, 0, bytesRead);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 转换为MultipartFile
        return new CommonsMultipartFile(fileItem);
    }

    public static String upload(MultipartFile file) {
        // 参数校验
        if (file == null) {
            return "上传文件不可为空";
        }

        // 初始化S3客户端（提取到循环外避免重复创建）
        BasicAWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        ClientConfiguration clientConfiguration = new ClientConfiguration();
        clientConfiguration.setConnectionTimeout(5000);
        clientConfiguration.setSocketTimeout(30000);

        AwsClientBuilder.EndpointConfiguration endpointConfiguration =
                new AwsClientBuilder.EndpointConfiguration(endpoint, "cn");

        AmazonS3 s3 = AmazonS3ClientBuilder.standard()
                .withClientConfiguration(clientConfiguration)
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withEndpointConfiguration(endpointConfiguration)
                .build();

        // 存储所有文件的上传结果

        try {
            // 确保文件有内容
            if (file.isEmpty()) {
                return "上传的文件内容为空";
            }
            return isAllSuccess(file, s3);

        } catch (Exception e) {
            log.error("上传过程发生未知异常: {}", e.getMessage(), e);
            return "上传失败: " + e.getMessage();
        } finally {
            // 关闭客户端释放资源
            if (s3 != null) {
                s3.shutdown();
            }
        }
    }

    private static String isAllSuccess(MultipartFile file, AmazonS3 s3) {
        // 遍历处理每个文件

        String objectKey = file.getOriginalFilename();
        String resultKey = objectKey;
        if (StringUtil.isNotBlank(objectKey)) {
            int length = objectKey.length();
            // 当长度大于10时才截断
            if (length > 10) {
                int halfLength = length / 2;
                // 截取前半部分（若需要后半部分，改为 substring(halfLength)）
                resultKey = objectKey.substring(halfLength);
            }
        }
        log.info("objectKey:{}",objectKey);
        log.info("resultKey:{}",resultKey);

        try {
            // 使用临时文件处理MultipartFile
            File tempFile = File.createTempFile("upload-", file.getOriginalFilename());
            file.transferTo(tempFile);

            // 设置对象元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());

            String pkgName = new DateTime().toString("yyyy/MM/dd") + "/";
            String fileName = RandomUtil.randomString(10) + resultKey;
            // 构建上传请求
            PutObjectRequest putRequest = new PutObjectRequest(
                    bucketName,
                    pkgName + fileName,
                    tempFile
            ).withMetadata(metadata);

            // 执行上传并获取结果
            PutObjectResult result = s3.putObject(putRequest);

            // 上传完成后删除临时文件
            tempFile.deleteOnExit();

            // 记录单个文件的上传结果
            Map<String, String> fileData = new HashMap<>();
            fileData.put("fileName", objectKey);
            fileData.put("eTag", result.getETag());
            fileData.put("versionId", result.getVersionId());
            fileData.put("objectUrl", s3.getUrl(bucketName, pkgName + fileName).toString());
            return fileData.get("objectUrl");
        } catch (AmazonServiceException e) {
            log.error("S3服务异常, 文件: {}, 错误: {}", objectKey, e.getErrorMessage(), e);
            // 记录错误但继续处理其他文件
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("fileName", objectKey);
            errorData.put("error", "S3服务错误: " + e.getErrorMessage());
            return "S3服务错误:  + e.getErrorMessage()";
        } catch (Exception e) {
            log.error("上传过程发生异常, 文件: {}, 错误: {}", objectKey, e.getMessage(), e);
            // 记录错误但继续处理其他文件
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("fileName", objectKey);
            errorData.put("error", "上传失败: " + e.getMessage());
            return "上传失败: " + e.getMessage();
        }
    }

    private static boolean isAllSuccessArray(MultipartFile[] files, AmazonS3 s3, List<Map<String, Object>> uploadResults, boolean allSuccess) {
        // 遍历处理每个文件
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                allSuccess = false;
                continue; // 跳过空文件
            }

            String objectKey = file.getOriginalFilename();

            String resultKey = objectKey;
            if (StringUtil.isNotBlank(objectKey)) {
                int length = objectKey.length();
                // 当长度大于10时才截断
                if (length > 10) {
                    int halfLength = length / 2;
                    // 截取前半部分（若需要后半部分，改为 substring(halfLength)）
                    resultKey = objectKey.substring(halfLength);
                }
            }
            log.info("objectKey:{}",objectKey);
            log.info("resultKey:{}",resultKey);

            try {
                // 使用临时文件处理MultipartFile
                File tempFile = File.createTempFile("upload-", file.getOriginalFilename());
                file.transferTo(tempFile);

                // 设置对象元数据
                ObjectMetadata metadata = new ObjectMetadata();
                metadata.setContentType(file.getContentType());
                metadata.setContentLength(file.getSize());

                String pkgName = new DateTime().toString("yyyy/MM/dd") + "/";
                String fileName = RandomUtil.randomString(10) + resultKey;
                // 构建上传请求
                PutObjectRequest putRequest = new PutObjectRequest(
                        bucketName,
                        pkgName + fileName,
                        tempFile
                ).withMetadata(metadata);

                // 执行上传并获取结果
                PutObjectResult result = s3.putObject(putRequest);

                // 上传完成后删除临时文件
                tempFile.deleteOnExit();

                // 记录单个文件的上传结果
                Map<String, Object> fileData = new HashMap<>();
                fileData.put("fileName", objectKey);
                fileData.put("eTag", result.getETag());
                fileData.put("versionId", result.getVersionId());
                fileData.put("objectUrl", s3.getUrl(bucketName, pkgName + fileName).toString());
                uploadResults.add(fileData);

            } catch (AmazonServiceException e) {
                allSuccess = false;
                log.error("S3服务异常, 文件: {}, 错误: {}", objectKey, e.getErrorMessage(), e);
                // 记录错误但继续处理其他文件
                Map<String, Object> errorData = new HashMap<>();
                errorData.put("fileName", objectKey);
                errorData.put("error", "S3服务错误: " + e.getErrorMessage());
                uploadResults.add(errorData);
            } catch (Exception e) {
                allSuccess = false;
                log.error("上传过程发生异常, 文件: {}, 错误: {}", objectKey, e.getMessage(), e);
                // 记录错误但继续处理其他文件
                Map<String, Object> errorData = new HashMap<>();
                errorData.put("fileName", objectKey);
                errorData.put("error", "上传失败: " + e.getMessage());
                uploadResults.add(errorData);
            }
        }
        return allSuccess;
    }
}
