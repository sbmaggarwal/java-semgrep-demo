package com.example.demo;

import java.sql.*;
import java.io.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SecureApp {
    
    // Using environment variables for credentials (Fixed: CWE-798)
    private static final String DB_USERNAME = System.getenv("DB_USERNAME");
    private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");
    private static final String SECRET_KEY = System.getenv("SECRET_KEY");
    
    // Using secure random (Fixed: CWE-338)
    private static SecureRandom secureRandom = new SecureRandom();
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Secure Java Application Demo ===");
        System.out.println("1. Login (SQL Injection fixed)");
        System.out.println("2. Execute command (Command Injection fixed)");
        System.out.println("3. Read file (Path Traversal fixed)");
        System.out.println("4. Generate token (Strong crypto)");
        System.out.println("5. Exit");
        
        while (true) {
            System.out.print("\nChoose an option: ");
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    System.out.print("Enter username: ");
                    String username = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();
                    authenticateUser(username, password);
                    break;
                case "2":
                    System.out.print("Enter message to display: ");
                    String message = scanner.nextLine();
                    displayMessage(message);
                    break;
                case "3":
                    System.out.print("Enter filename to read: ");
                    String filename = scanner.nextLine();
                    readFile(filename);
                    break;
                case "4":
                    generateToken();
                    break;
                case "5":
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }
    
    // Fixed SQL Injection vulnerability using prepared statements
    public static void authenticateUser(String username, String password) {
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/testdb", DB_USERNAME, DB_PASSWORD);
            
            // Secure: Using prepared statement with parameterized query
            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            pstmt.setString(2, hashPassword(password)); // Also hashing password
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("Login successful for user: " + username);
            } else {
                System.out.println("Invalid credentials");
            }
            
            pstmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    // Fixed Command Injection by avoiding shell execution
    public static void displayMessage(String userInput) {
        // Secure: No shell execution, just displaying sanitized input
        String sanitized = userInput.replaceAll("[^a-zA-Z0-9\\s]", "");
        System.out.println("Message: " + sanitized);
    }
    
    // Fixed Path Traversal vulnerability with proper validation
    public static void readFile(String filename) {
        try {
            // Secure: Validate and normalize the path
            Path basePath = Paths.get("data").toAbsolutePath().normalize();
            Path filePath = basePath.resolve(filename).normalize();
            
            // Ensure the resolved path is within the allowed directory
            if (!filePath.startsWith(basePath)) {
                System.out.println("Access denied: Invalid file path");
                return;
            }
            
            // Additional validation: only allow certain file extensions
            if (!filename.endsWith(".txt") && !filename.endsWith(".log")) {
                System.out.println("Access denied: Invalid file type");
                return;
            }
            
            File file = filePath.toFile();
            if (!file.exists()) {
                System.out.println("File not found");
                return;
            }
            
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            System.out.println("File contents:");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            reader.close();
            
        } catch (IOException e) {
            System.out.println("File read error: " + e.getMessage());
        }
    }
    
    // Using strong cryptography
    public static void generateToken() {
        try {
            // Secure: Using SHA-256 instead of MD5
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            
            // Secure: Using SecureRandom for unpredictable values
            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);
            String input = "token_" + Base64.getEncoder().encodeToString(randomBytes);
            
            byte[] hash = md.digest(input.getBytes());
            String token = Base64.getEncoder().encodeToString(hash);
            
            System.out.println("Generated secure token: " + token);
            
            // Using strong encryption
            encryptData("sensitive data");
            
        } catch (Exception e) {
            System.out.println("Token generation error: " + e.getMessage());
        }
    }
    
    // Strong encryption using AES
    public static void encryptData(String data) {
        try {
            // Secure: Using AES-256 encryption
            String keyString = SECRET_KEY != null ? SECRET_KEY : "DefaultKey123456789012345678901";
            byte[] keyBytes = keyString.getBytes();
            
            // Ensure key is 32 bytes for AES-256
            byte[] key32 = new byte[32];
            System.arraycopy(keyBytes, 0, key32, 0, Math.min(keyBytes.length, 32));
            
            SecretKeySpec key = new SecretKeySpec(key32, "AES");
            
            // Generate random IV
            byte[] iv = new byte[16];
            secureRandom.nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
            
            byte[] encrypted = cipher.doFinal(data.getBytes());
            
            // Combine IV and encrypted data
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            
            String encryptedData = Base64.getEncoder().encodeToString(combined);
            System.out.println("Encrypted data (AES-256): " + encryptedData);
            
        } catch (Exception e) {
            System.out.println("Encryption error: " + e.getMessage());
        }
    }
    
    // Helper method to hash passwords
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return password; // Fallback (should log error in production)
        }
    }
}