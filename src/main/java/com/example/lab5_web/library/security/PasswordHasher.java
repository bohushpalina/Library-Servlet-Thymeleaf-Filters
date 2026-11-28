package com.example.lab5_web.library.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Хеширование паролей с индивидуальной солью через PBKDF2-HMAC-SHA256.
public final class PasswordHasher {
  private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
  private static final int ITERATIONS = 210_000;
  private static final int SALT_LENGTH = 16;
  private static final int KEY_LENGTH = 256;
  private static final SecureRandom RANDOM = new SecureRandom();

  private PasswordHasher() {}

  public static String hash(String password) {
    byte[] salt = new byte[SALT_LENGTH];
    char[] passwordChars = password.toCharArray();
    RANDOM.nextBytes(salt); // новая случайная соль для каждого пароля
    try {
      byte[] result = derive(passwordChars, salt, ITERATIONS);
      // формат: алгоритм$итерации$соль$хеш
      return "pbkdf2-sha256$" + ITERATIONS + "$"
              + Base64.getEncoder().encodeToString(salt) + "$"
              + Base64.getEncoder().encodeToString(result);
    } finally {
      java.util.Arrays.fill(passwordChars, '\0'); // затираем пароль в памяти
    }
  }

  public static boolean verify(String password, String encodedHash) {
    if (password == null || encodedHash == null) {
      return false;
    }

    try {
      String[] parts = encodedHash.split("\\$", -1);
      if (parts.length != 4 || !"pbkdf2-sha256".equals(parts[0])) {
        return false;
      }

      int iterations = Integer.parseInt(parts[1]); // итерации берём из самой строки
      if (iterations < 1) {
        return false;
      }

      byte[] salt = Base64.getDecoder().decode(parts[2]);
      byte[] expected = Base64.getDecoder().decode(parts[3]);
      char[] passwordChars = password.toCharArray();
      try {
        //Внутренний метод, который непосредственно считает PBKDF2
        byte[] actual = derive(passwordChars, salt, iterations);
        return MessageDigest.isEqual(expected, actual); // сравнение за константное время
      } finally {
        java.util.Arrays.fill(passwordChars, '\0');
      }
    } catch (IllegalArgumentException e) {
      return false; // битый Base64 или не число
    }
  }

  private static byte[] derive(char[] password, byte[] salt, int iterations) {
    PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
    try {
      return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("Не удалось выполнить хеширование пароля", e);
    } finally {
      spec.clearPassword(); // очищаем пароль внутри spec
    }
  }
}