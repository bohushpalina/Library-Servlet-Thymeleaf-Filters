package com.example.lab5_web.web.filter;

import com.example.lab5_web.library.entity.UserRole;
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
 * Четвёртый фильтр цепочки: авторизация. Определяет роль текущего пользователя,
 * сверяет её с ролью, которую требует ресурс, и запрещает недоступные операции (HTTP 403).
 */
public class AuthorizationFilter implements Filter {
  private static final Logger log = LoggerFactory.getLogger(AuthorizationFilter.class);

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;
    String path = AccessPolicy.path(httpRequest);

    SessionUser user = AccessPolicy.currentUser(httpRequest);
    UserRole actual = user == null ? UserRole.GUEST : user.getRole();
    UserRole required = AccessPolicy.requiredRole(path);

    if (!AccessPolicy.isAllowed(actual, required)) {
      log.warn("Доступ запрещён: {} {} (нужна роль {}), пользователь={}, роль={}, IP={}",
          httpRequest.getMethod(), LogUtil.clean(path), required,
          user == null ? "-" : user.getUsername(), actual, httpRequest.getRemoteAddr());
      // страница 403.html показывается через error-page из web.xml (метод запроса при этом не важен)
      httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }

    chain.doFilter(request, response);
  }
}
