package com.zeroy.huamei.hospital.rpc.jiuzt.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.codec.Base64;

import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.spec.X509EncodedKeySpec;

/**
 * 调用九州通接口，RSA加密工具类
 *
 * @author lty
 */
@Slf4j
public class RSAUtil {

    private static final String ALGORITHM_TYPE = "RSA";
    private static final Integer MAX_ENCRYPT_BLOCK = 117;
    /**
     * <p>
     * 公钥加密:
     * 采用X509EncodedKeySpec方式
     * </p>
     *
     * @param originalText 源数据
     * @param publicKey    公钥(BASE64编码)
     * @return
     * @throws Exception
     */
    public static String encryptByPublicKey(String originalText, String publicKey)
            throws Exception {

        byte[] data = originalText.getBytes("utf-8");
        byte[] keyBytes = decodeFormat(publicKey);
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM_TYPE);
        Key publicK = keyFactory.generatePublic(x509KeySpec);
        // 对数据加密
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.ENCRYPT_MODE, publicK);
        int inputLen = data.length;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        //分段处理数据
        decodeByte(MAX_ENCRYPT_BLOCK, cipher, data, inputLen, baos);

        byte[] encryptedData = baos.toByteArray();
        baos.close();

        return encodeFormat(encryptedData).replace("+", "_").replace("/", "-");
    }

    /**
     * 分段处理数据
     *
     * @param maxSize  : 最大处理能力
     * @param cipher   : Cipher对象
     * @param data     : 要处理的byte数组
     * @param inputLen : 总数据长度
     * @param baos     : 输出流
     * @throws Exception
     */
    private static void decodeByte(int maxSize, Cipher cipher, byte[] data, int inputLen, ByteArrayOutputStream baos) throws Exception {
        // 偏移量
        int offset = 0;
        // 缓冲区
        byte[] cache;

        int i = 0;
        while (inputLen - offset > 0) {

            // 如果剩余的数据 >= 最大处理能力, 就按照最大处理能力来加密数据
            if (inputLen - offset > maxSize) {
                // 加密数据
                cache = cipher.doFinal(data, offset, maxSize);
            } else {
                // 如果剩余的数据 < 最大处理能力, 就按照剩余的个数来加密数据
                cache = cipher.doFinal(data, offset, inputLen - offset);
            }
            // 向输出流写入数据
            baos.write(cache, 0, cache.length);
            i++;
            offset = i * maxSize;
        }
    }

    private static byte[] decodeFormat(String str) {
        return Base64.decode(str.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 二进制数据编码为BASE64字符串
     */
    private static String encodeFormat(byte[] bytes) throws Exception {
        return new String(Base64.encode(bytes), "utf-8");
    }

    public static void main(String[] args) throws Exception {

        String url = "https://esignoss.esign.cn/1111564182/81ffb9a2-3c79-45d8-a1a2-c52f8538a573/%E7%94%B5%E5%AD%90%E5%A4%84%E6%96%B9%E7%AC%BA.pdf?Expires=1663815620&OSSAccessKeyId=LTAI4G23YViiKnxTC28ygQzF&Signature=0aEZFwOHA1tP3rDjjOCYO%2BhtXf8%3D";
        String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCJrKHE+utZJ44d/481mJ4bzW87sMd6alzVaoBRxKyG1r371hH8R0ONJ28/oSNtImU1RPbK1KcmQJ+DeCtHRePpk66SPKM0osSfymsaisfL4qR6KwZAfr86aHizYqtfCdqDa0tDR+n8Q6VJUSDIIAQLy7uBed99/Q6szFHh2o6PQQIDAQAB";

        System.out.println(encryptByPublicKey(url, publicKey));
    }
}
