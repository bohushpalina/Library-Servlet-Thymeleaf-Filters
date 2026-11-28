package com.example.lab5_web.web;

/** Очистка данных, введённых пользователем, перед записью в журнал (защита от подделки записей). */
public final class LogUtil {
  private static final int MAX_LENGTH = 100;

  private LogUtil() {}

  public static String clean(String value) {
    if (value == null) {
      return "-";
    }
    String cleaned = value.replaceAll("[\\r\\n\\t]", "_");
    return cleaned.length() > MAX_LENGTH ? cleaned.substring(0, MAX_LENGTH) + "…" : cleaned;
  }
}
