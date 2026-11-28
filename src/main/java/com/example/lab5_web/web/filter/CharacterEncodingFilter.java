package com.example.lab5_web.web.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Первый фильтр цепочки: единая кодировка приложения (UTF-8).
 * Выполняется до чтения параметров запроса, поэтому остальные фильтры и контроллеры
 * получают корректно декодированные данные.
 */
public class CharacterEncodingFilter implements Filter {
  private String encoding = "UTF-8";

  @Override
  public void init(FilterConfig config) {
    String configured = config.getInitParameter("encoding");
    if (configured != null && !configured.isBlank()) {
      encoding = configured;
    }
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    request.setCharacterEncoding(encoding);
    response.setCharacterEncoding(encoding);
    chain.doFilter(request, response);
  }
}
