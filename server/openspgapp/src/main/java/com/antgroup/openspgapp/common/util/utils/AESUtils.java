package com.antgroup.openspgapp.common.util.utils;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.lang3.StringUtils;

public final class AESUtils {
  private static final String ALGORITHM = "AES";
  private static final String CTR_NO_PADDING = "AES/CTR/NoPadding";
  private static final byte[] IV =
      new byte[] {-100, -13, 3, -75, -61, 80, -45, 65, -56, 28, 51, 62, 16, -9, 109, -2};

  private AESUtils() {
    throw new IllegalStateException("Utility class");
  }

  public static String encryptWithCTR(String content, String secretKey) {
    if (StringUtils.isBlank(content)) {
      return content;
    } else {
      try {
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
        IvParameterSpec ivSpec = new IvParameterSpec(IV);
        cipher.init(1, getSecretKey(secretKey), ivSpec);
        byte[] byteContent = content.getBytes(StandardCharsets.UTF_8);
        byte[] result = cipher.doFinal(byteContent);
        return Base64.getEncoder().encodeToString(result);
      } catch (Exception var6) {
        throw new RuntimeException("ctr encrypt error", var6);
      }
    }
  }

  public static String decryptWithCTR(String content, String secretKey) {
    if (StringUtils.isBlank(content)) {
      return content;
    } else {
      try {
        Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
        IvParameterSpec ivSpec = new IvParameterSpec(IV);
        cipher.init(2, getSecretKey(secretKey), ivSpec);
        byte[] decode = Base64.getDecoder().decode(content);
        byte[] result = cipher.doFinal(decode);
        return new String(result, StandardCharsets.UTF_8);
      } catch (Exception var6) {
        throw new RuntimeException("ctr decrypt error", var6);
      }
    }
  }

  public static SecretKeySpec getSecretKey(final String password) {
    if (StringUtils.isBlank(password)) {
      return null;
    } else {
      try {
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        random.setSeed(password.getBytes());
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(128, random);
        SecretKey secretKey = kg.generateKey();
        return new SecretKeySpec(secretKey.getEncoded(), "AES");
      } catch (NoSuchAlgorithmException var4) {
        throw new RuntimeException("ecb getSecretKey error password:" + password, var4);
      }
    }
  }
}
