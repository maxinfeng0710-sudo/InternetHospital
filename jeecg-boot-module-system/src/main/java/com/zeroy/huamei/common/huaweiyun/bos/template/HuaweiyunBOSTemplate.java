package com.zeroy.huamei.common.huaweiyun.bos.template;


import cn.hutool.core.util.RandomUtil;
import com.obs.services.ObsClient;
import com.obs.services.model.PutObjectResult;
import com.zeroy.huamei.common.huaweiyun.bos.properties.HuaweiyunBOSProperties;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/19
 */
@Slf4j
public class HuaweiyunBOSTemplate {

    private final HuaweiyunBOSProperties huaweiyunBOSProperties;

    public HuaweiyunBOSTemplate(HuaweiyunBOSProperties huaweiyunBOSProperties) {
        this.huaweiyunBOSProperties = huaweiyunBOSProperties;
    }

    public String huaweixunbos(MultipartFile file) {
        // 创建ObsClient实例
        try {
            InputStream inputStream = file.getInputStream();
            String originalFilename = file.getOriginalFilename();
            return this.upload(inputStream, originalFilename);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return "";
        }
    }

    public String upload(File file) {
        try {
            String originalFilename = file.getName();
            InputStream inputStream = new FileInputStream(file);
            return this.upload(inputStream, originalFilename);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return "";
        }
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
            String fileName = RandomUtil.randomString(16) + originalFilename;
            // 使用文件流的方式上传 -- 创建PutObject请求
            PutObjectResult result = obsClient.putObject(huaweiyunBOSProperties.getBucketName(), pkgName + fileName, inputStream);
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
