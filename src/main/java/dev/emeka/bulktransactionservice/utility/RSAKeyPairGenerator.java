package dev.emeka.bulktransactionservice.utility;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Utility class for RSA key pair generation and management
 */
public class RSAKeyPairGenerator {
    
    private static final int KEY_SIZE = 2048;
    
    /**
     * Generate RSA key pair
     */
    public static KeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(KEY_SIZE);
        return keyGen.generateKeyPair();
    }
    
    /**
     * Save private key to PEM file (PKCS#8 format)
     */
    public static void savePrivateKey(PrivateKey privateKey, String filename) throws IOException {
        String pemKey = formatPrivateKey(privateKey);
        Path path = Paths.get(filename);
        
        // Create parent directories if they don't exist
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        
        Files.write(path, pemKey.getBytes());
    }
    
    /**
     * Save public key to PEM file (X.509 format)
     */
    public static void savePublicKey(PublicKey publicKey, String filename) throws IOException {
        String pemKey = formatPublicKey(publicKey);
        Path path = Paths.get(filename);
        
        // Create parent directories if they don't exist
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        
        Files.write(path, pemKey.getBytes());
    }
    
    /**
     * Load private key from PEM file
     */
    public static PrivateKey loadPrivateKey(String filename) throws Exception {
        String key = new String(Files.readAllBytes(Paths.get(filename)));
        String privateKeyPEM = key
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replaceAll("\\s", "");
        
        byte[] encoded = Base64.getDecoder().decode(privateKeyPEM);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
        return keyFactory.generatePrivate(keySpec);
    }
    
    /**
     * Load private key from Resource
     */
    public static PrivateKey loadPrivateKeyFromResource(byte[] keyBytes) throws Exception {
        String key = new String(keyBytes);
        String privateKeyPEM = key
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replaceAll("\\s", "");
        
        byte[] encoded = Base64.getDecoder().decode(privateKeyPEM);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
        return keyFactory.generatePrivate(keySpec);
    }
    
    /**
     * Load public key from PEM file
     */
    public static PublicKey loadPublicKey(String filename) throws Exception {
        String key = new String(Files.readAllBytes(Paths.get(filename)));
        String publicKeyPEM = key
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replaceAll("\\s", "");
        
        byte[] encoded = Base64.getDecoder().decode(publicKeyPEM);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encoded);
        return keyFactory.generatePublic(keySpec);
    }
    
    /**
     * Load public key from Resource
     */
    public static PublicKey loadPublicKeyFromResource(byte[] keyBytes) throws Exception {
        String key = new String(keyBytes);
        String publicKeyPEM = key
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replaceAll("\\s", "");
        
        byte[] encoded = Base64.getDecoder().decode(publicKeyPEM);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encoded);
        return keyFactory.generatePublic(keySpec);
    }
    
    /**
     * Format private key as PEM string
     */
    private static String formatPrivateKey(PrivateKey privateKey) {
        byte[] encoded = privateKey.getEncoded();
        String base64 = Base64.getEncoder().encodeToString(encoded);
        return "-----BEGIN PRIVATE KEY-----\n" + 
               splitIntoLines(base64, 64) + 
               "\n-----END PRIVATE KEY-----\n";
    }
    
    /**
     * Format public key as PEM string
     */
    private static String formatPublicKey(PublicKey publicKey) {
        byte[] encoded = publicKey.getEncoded();
        String base64 = Base64.getEncoder().encodeToString(encoded);
        return "-----BEGIN PUBLIC KEY-----\n" + 
               splitIntoLines(base64, 64) + 
               "\n-----END PUBLIC KEY-----\n";
    }
    
    /**
     * Split Base64 string into lines
     */
    private static String splitIntoLines(String str, int lineLength) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < str.length(); i += lineLength) {
            int end = Math.min(i + lineLength, str.length());
            result.append(str, i, end).append("\n");
        }
        return result.toString().trim();
    }
    
    /**
     * Check if key files exist
     */
    public static boolean keysExist(String privateKeyPath, String publicKeyPath) {
        return Files.exists(Paths.get(privateKeyPath)) && 
               Files.exists(Paths.get(publicKeyPath));
    }
}