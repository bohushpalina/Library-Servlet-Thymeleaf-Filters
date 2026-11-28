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
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Третий фильтр цепочки: аутентификация. Пропускает общедоступные ресурсы,
 * для остальных проверяет наличие пользователя в сессии и отправляет неавторизованных на /login.
 */
public class AuthenticationFilter implements Filter {
  private static final Logger log = LoggerFactory.getLogger(AuthenticationFilter.class);

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;
    String path = AccessPolicy.path(httpRequest);
    SessionUser user = AccessPolicy.currentUser(httpRequest);

    if (AccessPolicy.isPublic(path)) {
      // вошедшему пользователю формы входа и регистрации не нужны
      if (user != null && ("/login".equals(path) || "/register".equals(path))) {
        httpResponse.sendRedirect(httpRequest.getContextPath() + "/");
        return;
      }
      chain.doFilter(request, response);
      return;
    }

    if (user == null) {
      log.warn("Доступ запрещён: неавторизованный запрос {} {} от {} перенаправлен на /login",
          httpRequest.getMethod(), LogUtil.clean(path), httpRequest.getRemoteAddr());
      httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
      return;
    }

    chain.doFilter(request, response);
  }
}
