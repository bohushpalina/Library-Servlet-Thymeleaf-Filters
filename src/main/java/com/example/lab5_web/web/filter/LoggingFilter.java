package com.example.lab5_web.web.filter;

import com.example.lab5_web.web.LogUtil;
import com.example.lab5_web.web.security.AccessPolicy;
import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Второй фильтр цепочки: журнал обращений. Для каждого запроса записывает дату и время,
 * HTTP-метод, URI, IP-адрес клиента и имя авторизованного пользователя (если он есть).
 */
public class LoggingFilter implements Filter {
  private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);
  private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    SessionUser user = AccessPolicy.currentUser(httpRequest);

    log.info("Запрос: время={}, метод={}, URI={}, IP={}, пользователь={}",
        LocalDateTime.now().format(TIME),
        httpRequest.getMethod(),
        LogUtil.clean(httpRequest.getRequestURI()),
        httpRequest.getRemoteAddr(),
        user == null ? "-" : user.getUsername());

    chain.doFilter(request, response);
  }
}
