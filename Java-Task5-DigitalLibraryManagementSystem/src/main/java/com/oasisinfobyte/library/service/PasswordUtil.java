package com.oasisinfobyte.library.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Very simple SHA-256 based password hashing.
 * NOTE: For a real production system use BCrypt (Spring Security) instead.
 * SHA-256 is used here to keep the project dependency-light for demo purposes,
 * while still avoiding plain-text password storage.
 */
public class PasswordUtil {

    public static String hash(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawPassword.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public static boolean matches(String rawPassword, String hashedPassword) {
        return hash(rawPassword).equals(hashedPassword);
    }
}
