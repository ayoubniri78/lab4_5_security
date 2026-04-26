package org.example;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.util.Base64;

public class Lab5_HybridEncryption {

    public static SecretKey generateAESKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128);
        return keyGen.generateKey();
    }

    public static String encryptAES(String plaintext, SecretKey key, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        byte[] encrypted = cipher.doFinal(plaintext.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    public static String decryptAES(String ciphertext, SecretKey key, IvParameterSpec iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, iv);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(ciphertext));
        return new String(decrypted);
    }

    public static KeyPair generateRSAKeyPair() throws Exception {
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(2048);
        return keyPairGen.generateKeyPair();
    }

    public static byte[] encryptRSA(byte[] data, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(data);
    }

    public static byte[] decryptRSA(byte[] data, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return cipher.doFinal(data);
    }

    public static void main(String[] args) throws Exception {

        SecretKey aesKey = generateAESKey();
        System.out.println("AES Key (Base64) : " + Base64.getEncoder().encodeToString(aesKey.getEncoded()));

        byte[] ivBytes = new byte[16];
        new SecureRandom().nextBytes(ivBytes);
        IvParameterSpec iv = new IvParameterSpec(ivBytes);

        String message = "Message secret";
        System.out.println("\nMessage original : " + message);

        String encryptedMessage = encryptAES(message, aesKey, iv);
        System.out.println("Message chiffré  (AES) : " + encryptedMessage);

        String decryptedMessage = decryptAES(encryptedMessage, aesKey, iv);
        System.out.println("Message déchiffré (AES) : " + decryptedMessage);

        KeyPair rsaKeyPair  = generateRSAKeyPair();
        PublicKey  publicKey  = rsaKeyPair.getPublic();
        PrivateKey privateKey = rsaKeyPair.getPrivate();
        System.out.println("\nPublic Key (Base64) : " + Base64.getEncoder().encodeToString(publicKey.getEncoded()));

        byte[] encryptedAESKey = encryptRSA(aesKey.getEncoded(), publicKey);
        System.out.println("\nAES Key encrypted (RSA) : " + Base64.getEncoder().encodeToString(encryptedAESKey));

        byte[] decryptedAESKey = decryptRSA(encryptedAESKey, privateKey);
        SecretKey recoveredAESKey = new SecretKeySpec(decryptedAESKey, "AES");
        System.out.println("AES Key recovered (Base64) : " + Base64.getEncoder().encodeToString(recoveredAESKey.getEncoded()));

        if (Base64.getEncoder().encodeToString(aesKey.getEncoded())
                .equals(Base64.getEncoder().encodeToString(recoveredAESKey.getEncoded()))) {
            System.out.println("\nThe AES key has been successfully recovered!");
        } else {
            System.out.println("\nError retrieving AES key.");
        }

        String finalDecrypted = decryptAES(encryptedMessage, recoveredAESKey, iv);
        System.out.println("Final decrypted message : " + finalDecrypted);
        System.out.println("Success : " + message.equals(finalDecrypted));
    }
}