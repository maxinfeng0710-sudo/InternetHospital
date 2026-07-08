package com.zeroy.huamei.hospital.rpc.shangHaiCA.util;


import cn.hutool.core.codec.Base64;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;

public class CASignature {

    /**
     * 使用私钥进行签名
     * @param privateKey 私钥
     * @param bData 参数数据
     * @return BASE64 编码格式签名值
     */
    public static String signature(String privateKey, byte[] bData) {
        String result = null;
        try {
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(
                    Base64.decode(privateKey));
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey priKey = keyFactory.generatePrivate(keySpec);
            Signature oSig = Signature.getInstance("SHA256WithRSA");
            oSig.initSign(priKey);
            oSig.update(bData);
            byte[] signature = oSig.sign();
            if (signature != null && signature.length > 0) {
                result = new String (Base64.encode(signature));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}