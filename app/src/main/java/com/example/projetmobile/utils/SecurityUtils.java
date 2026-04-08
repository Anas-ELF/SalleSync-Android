package com.example.projetmobile.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SecurityUtils {

    /**
     * Hache un mot de passe en utilisant l'algorithme SHA-256.
     * En cybersécurité, on ne stocke jamais de mots de passe en clair.
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // En cas d'erreur rare, on retourne une version simple (pas idéal mais évite le crash)
            return String.valueOf(password.hashCode());
        }
    }

    /**
     * Valide le format d'un email.
     */
    public static boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
