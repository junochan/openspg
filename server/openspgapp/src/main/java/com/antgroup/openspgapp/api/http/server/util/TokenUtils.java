package com.antgroup.openspgapp.api.http.server.util;

public class TokenUtils {
  public static String splitToken(String accessToken) {
    String tokenToUse = accessToken;
    if (accessToken.contains("_")) {
      String[] split = accessToken.split("_");
      tokenToUse = split[1];
    }

    return tokenToUse;
  }

  public static String combineAliasWithToken(String alias, String token) {
    return alias != null && !alias.isEmpty() ? alias + "_" + token : token;
  }
}
