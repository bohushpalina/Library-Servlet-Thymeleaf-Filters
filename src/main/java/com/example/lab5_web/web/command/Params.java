package com.example.lab5_web.web.command;

import jakarta.servlet.http.HttpServletRequest;

public final class Params {
  private Params() {}

  public static String text(HttpServletRequest request, String name) {
    String value = request.getParameter(name);
    return value == null ? "" : value.trim();
  }

  /** Целочисленный параметр формы; NumberFormatException, если не задан или не число. */
  public static int intParam(HttpServletRequest request, String name) {
    String value = request.getParameter(name);
    if (value == null || value.isBlank()) {
      throw new NumberFormatException("Параметр '" + name + "' не задан");
    }
    return Integer.parseInt(value.trim());
  }
}
