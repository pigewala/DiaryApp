package com.example.diaryapp;

import android.util.Base64;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESUtil {

    // 由口令派生32字节密钥（AES-256）
    public static byte[] deriveKey(String passphrase) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return digest.digest(passphrase.getBytes("UTF-8"));
    }

    public static String encrypt(String plaintext, String passphrase) {
        try {
            byte[] key = deriveKey(passphrase);
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new IvParameterSpec(iv));
            byte[] enc = cipher.doFinal(plaintext.getBytes("UTF-8"));

            String ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP);
            String ctB64 = Base64.encodeToString(enc, Base64.NO_WRAP);
            return ivB64 + ":" + ctB64; // 简单拼接存储
        } catch (Exception e) {
            return null;
        }
    }

    public static String decrypt(String ivAndCipher, String passphrase) {
        try {
            String[] parts = ivAndCipher.split(":");
            if (parts.length != 2) return null;
            byte[] iv = Base64.decode(parts[0], Base64.NO_WRAP);
            byte[] cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP);

            byte[] key = deriveKey(passphrase);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new IvParameterSpec(iv));
            byte[] dec = cipher.doFinal(cipherBytes);
            return new String(dec, "UTF-8");
        } catch (Exception e) {
            return null;
        }
    }
}
