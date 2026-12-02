package com.example.lab5_web.web.security;

import com.example.lab5_web.library.entity.UserRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Map;

/**
 * Единая таблица прав доступа: какая минимальная роль нужна для каждого маршрута.
 * Её используют AuthenticationFilter (общедоступные ресурсы) и AuthorizationFilter (проверка роли).
 * Контроллеры сгруппированы по тем же уровням: пакеты command.guest, command.user, command.admin.
 */
public final class AccessPolicy {
  private static final Map<String, UserRole> ROUTES = Map.ofEntries(
      // command.guest: доступно без входа в систему
      Map.entry("/", UserRole.GUEST),
      Map.entry("/books", UserRole.GUEST),
      Map.entry("/copies", UserRole.GUEST),
      Map.entry("/login", UserRole.GUEST),
      Map.entry("/register", UserRole.GUEST),
      Map.entry("/logout", UserRole.GUEST),
      Map.entry("/403", UserRole.GUEST),
      Map.entry("/error", UserRole.GUEST),
      // command.user: выдача, возврат, должники, читатель
      Map.entry("/issue", UserRole.USER),
      Map.entry("/return", UserRole.USER),
      Map.entry("/debtors", UserRole.USER),
      Map.entry("/addreader", UserRole.USER),
      // command.admin: списание, добавление книг и экземпляров
      Map.entry("/writeoff", UserRole.ADMIN),
      Map.entry("/addbook", UserRole.ADMIN),
      Map.entry("/addcopy", UserRole.ADMIN));

  private AccessPolicy() {}

  /** Минимальная роль для ресурса. Неизвестные маршруты закрыты по умолчанию (нужен вход как USER). */
  public static UserRole requiredRole(String path) {
    if (path.startsWith("/static/")) {
      return UserRole.GUEST;
    }
    return ROUTES.getOrDefault(path, UserRole.USER);
  }

  public static boolean isPublic(String path) {
    return requiredRole(path) == UserRole.GUEST;
  }

  public static boolean isKnownRoute(String path) {
    return ROUTES.containsKey(path);
  }

  /** Роли упорядочены по возрастанию прав: GUEST < USER < ADMIN. */
  public static boolean isAllowed(UserRole actual, UserRole required) {
    return actual.ordinal() >= required.ordinal();
  }

  /** Путь запроса без contextPath и без завершающего «/». */
  public static String path(HttpServletRequest request) {
    String path = request.getRequestURI().substring(request.getContextPath().length());
    if (path.isEmpty()) {
      path = "/";
    }
    if (path.length() > 1 && path.endsWith("/")) {
      path = path.substring(0, path.length() - 1);
    }
    return path;
  }

  /** Пользователь из сессии или null, если он не вошёл в систему. */
  public static SessionUser currentUser(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session == null) {
      return null;
    }
    Object value = session.getAttribute(SessionUser.SESSION_ATTRIBUTE);
    return value instanceof SessionUser user ? user : null;
  }
}
