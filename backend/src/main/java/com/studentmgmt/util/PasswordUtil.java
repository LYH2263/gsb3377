package com.studentmgmt.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
    }

    public static boolean isBCrypt(String password) {
        return password != null && (password.startsWith("$2a$") || password.startsWith("$2b$"));
    }

    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        if (isBCrypt(hashedPassword)) {
            try {
                return BCrypt.checkpw(plainPassword, hashedPassword);
            } catch (Exception e) {
                return false;
            }
        }
        // Fallback: plain text comparison (for seed data before BCrypt upgrade)
        return plainPassword.equals(hashedPassword);
    }
}
