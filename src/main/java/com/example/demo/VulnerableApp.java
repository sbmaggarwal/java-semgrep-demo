package com.example.demo;

import java.sql.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Random;

public class VulnerableApp {
    
    // Hardcoded credentials (CWE-798)
    private static final String DB_USERNAME = "admin";
    private static final String DB_PASSWORD = "password123";
    private static final String SECRET_KEY = "MySecretKey12345";
    
    // Weak random number generator (CWE-338)
    private static Random random = new Random();
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Vulnerable Java Application Demo ===");
        System.out.println("1. Login (SQL Injection demo)");
        System.out.println("2. Execute command (Command Injection demo)");
        System.out.println("3. Read file (Path Traversal demo)");
        System.out.println("4. Generate token (Weak crypto demo)");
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
                    System.out.print("Enter command to execute: ");
                    String command = scanner.nextLine();
                    executeCommand(command);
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
    
    // SQL Injection vulnerability (CWE-89)
    public static void authenticateUser(String username, String password) {
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/testdb", DB_USERNAME, DB_PASSWORD);
            
            // Vulnerable: Direct string concatenation in SQL query
            String query = "SELECT * FROM users WHERE username = '" + username + 
                          "' AND password = '" + password + "'";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                System.out.println("Login successful for user: " + username);
            } else {
                System.out.println("Invalid credentials");
            }
            
            conn.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
    
    // Command Injection vulnerability (CWE-78)
    public static void executeCommand(String userInput) {
        try {
            // Vulnerable: Direct execution of user input
            String command = "echo " + userInput;
            Process process = Runtime.getRuntime().exec(command);
            
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            
            reader.close();
        } catch (IOException e) {
            System.out.println("Command execution error: " + e.getMessage());
        }
    }
    
    // Path Traversal vulnerability (CWE-22)
    public static void readFile(String filename) {
        try {
            // Vulnerable: No validation of file path
            File file = new File("data/" + filename);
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
    
    // Weak cryptography (CWE-327, CWE-330)
    public static void generateToken() {
        try {
            // Vulnerable: Using weak MD5 hash
            MessageDigest md = MessageDigest.getInstance("MD5");
            
            // Vulnerable: Predictable random value
            int randomValue = random.nextInt(10000);
            String input = "token_" + randomValue;
            
            byte[] hash = md.digest(input.getBytes());
            String token = Base64.getEncoder().encodeToString(hash);
            
            System.out.println("Generated token: " + token);
            
            // Vulnerable: Using weak encryption (DES)
            encryptData("sensitive data");
            
        } catch (Exception e) {
            System.out.println("Token generation error: " + e.getMessage());
        }
    }
    
    // Weak encryption algorithm (CWE-327)
    public static void encryptData(String data) {
        try {
            // Vulnerable: Using DES which is cryptographically weak
            SecretKeySpec key = new SecretKeySpec(SECRET_KEY.substring(0, 8).getBytes(), "DES");
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            
            byte[] encrypted = cipher.doFinal(data.getBytes());
            String encryptedData = Base64.getEncoder().encodeToString(encrypted);
            
            System.out.println("Encrypted data: " + encryptedData);
        } catch (Exception e) {
            System.out.println("Encryption error: " + e.getMessage());
        }
    }
}