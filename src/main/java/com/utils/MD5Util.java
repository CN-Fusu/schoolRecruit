package com.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5加密工具类
 */
public class MD5Util {
    
    /**
     * MD5加密
     * @param str 待加密字符串
     * @return 加密后的字符串
     */
    public static String encrypt(String str) {
        if (str == null || str.length() == 0) {
            return null;
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(str.getBytes());
            byte[] digest = md.digest();
            
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * MD5加密（带盐值）
     * @param str 待加密字符串
     * @param salt 盐值
     * @return 加密后的字符串
     */
    public static String encrypt(String str, String salt) {
        if (str == null || str.length() == 0) {
            return null;
        }
        
        if (salt == null) {
            salt = "";
        }
        
        return encrypt(str + salt);
    }
    
    /**
     * 验证密码
     * @param inputPassword 输入的密码
     * @param storedPassword 存储的密码
     * @return 是否匹配
     */
    public static boolean verify(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }
        
        String encryptedInput = encrypt(inputPassword);
        return storedPassword.equals(encryptedInput);
    }
    
    /**
     * 验证密码（带盐值）
     * @param inputPassword 输入的密码
     * @param storedPassword 存储的密码
     * @param salt 盐值
     * @return 是否匹配
     */
    public static boolean verify(String inputPassword, String storedPassword, String salt) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }
        
        String encryptedInput = encrypt(inputPassword, salt);
        return storedPassword.equals(encryptedInput);
    }
}


