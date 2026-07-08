package com.zeroy.huamei.hospital.rpc.jingDong.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Random;

public class JdlSignAndEncryptTool {

    public static class Encryptor {

        private static final Random RANDOM = new SecureRandom();

        private final SecretKeySpec aesKey;

        private final IvParameterSpec aesIv;

        private Encryptor(SecretKeySpec aesKey, IvParameterSpec aesIv) {
            this.aesKey = aesKey;
            this.aesIv = aesIv;
        }

        public static Encryptor newInstance() {
            return of(randomBytes());
        }

        public static Encryptor of(byte[] encodedAesKey) {
            return of(encodedAesKey, randomBytes());
        }

        public static Encryptor of(byte[] encodedAesKey, byte[] encodedAesIv) {
            return of(new SecretKeySpec(encodedAesKey, "AES"), new IvParameterSpec(encodedAesIv));
        }

        public static Encryptor of(SecretKeySpec aesKey, IvParameterSpec aesIv) {
            return new Encryptor(aesKey, aesIv);
        }

        public static Encryptor from(byte[] encodedRsaPrivateKey, byte[] encryptedPassword) throws GeneralSecurityException {
            return from(getRsaPrivateKey(encodedRsaPrivateKey), encryptedPassword);
        }

        public static Encryptor from(PrivateKey rsaPrivateKey, byte[] encryptedPassword) throws GeneralSecurityException {
            byte[] decryptedPassword = decryptPassword(rsaPrivateKey, encryptedPassword);
            byte[] aesKey = new byte[16];
            byte[] aesIv = new byte[16];
            System.arraycopy(decryptedPassword, 0, aesKey, 0, aesKey.length);
            System.arraycopy(decryptedPassword, aesKey.length, aesIv, 0, aesIv.length);
            return of(aesKey, aesIv);
        }

        public byte[] encode(byte[] content) throws GeneralSecurityException {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, aesIv);
            return cipher.doFinal(content);
        }

        public byte[] decode(byte[] content) throws GeneralSecurityException {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, aesKey, aesIv);
            return cipher.doFinal(content);
        }

        public byte[] encryptPassword(byte[] rsaPublicKey) throws GeneralSecurityException {
            return encryptPassword(getRsaPublicKey(rsaPublicKey));
        }

        public byte[] encryptPassword(PublicKey rsaPublicKey) throws GeneralSecurityException {
            byte[] password = new byte[aesKey.getEncoded().length + aesIv.getIV().length];
            System.arraycopy(aesKey.getEncoded(), 0, password, 0, aesKey.getEncoded().length);
            System.arraycopy(aesIv.getIV(), 0, password, aesKey.getEncoded().length, aesIv.getIV().length);
            return encryptPassword(rsaPublicKey, password);
        }

        private static PublicKey getRsaPublicKey(byte[] encodedKey) throws GeneralSecurityException {
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encodedKey);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePublic(keySpec);
        }

        private static PrivateKey getRsaPrivateKey(byte[] encodedKey) throws GeneralSecurityException {
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encodedKey);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePrivate(keySpec);
        }

        private static byte[] encryptPassword(PublicKey rsaPublicKey, byte[] password) throws GeneralSecurityException {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);
            cipher.update(password);
            return cipher.doFinal();
        }

        private static byte[] decryptPassword(PrivateKey rsaPrivateKey, byte[] encryptedPassword) throws GeneralSecurityException {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, rsaPrivateKey);
            cipher.update(encryptedPassword);
            return cipher.doFinal();
        }

        private static byte[] randomBytes() {
            byte[] bytes = new byte[16];
            RANDOM.nextBytes(bytes);
            return bytes;
        }
    }
}