package com.example.lab5_web.web.command.guest;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;

import com.example.lab5_web.library.dao.UserDao;
import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.security.PasswordHasher;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import com.example.lab5_web.web.LogUtil;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Проверяет логин и пароль и создаёт новую пользовательскую сессию. */
public class LoginCommand implements Command {
  private static final Logger log = LoggerFactory.getLogger(LoginCommand.class);
  private final UserDao userDao;

  public LoginCommand(UserDao userDao) {
    this.userDao = userDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws Exception {
    String username = request.getParameter("username");
    String password = request.getParameter("password");

    username = username == null ? "" : username.trim();
    AppUser user = username.isBlank() ? null : userDao.findByUsername(username);
    if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
      log.warn("Неудачная аутентификация: логин '{}', IP {}, причина: {}",
          LogUtil.clean(username), request.getRemoteAddr(),
          user == null ? "пользователь не найден" : "неверный пароль");
      Flash.error(request.getSession(), "Неверный логин или пароль.");
      return ViewResult.redirect("/login");
    }

    // При входе старый сеанс уничтожается: его идентификатор нельзя использовать повторно.
    HttpSession oldSession = request.getSession(false);
    if (oldSession != null) {
      oldSession.invalidate();
    }

    HttpSession session = request.getSession(true);
    session.setAttribute(SessionUser.SESSION_ATTRIBUTE, SessionUser.from(user));
    log.info("Успешная аутентификация: пользователь '{}', роль {}, IP {}",
        user.getUsername(), user.getRole(), request.getRemoteAddr());
    Flash.ok(session, "Вы вошли в систему.");
    return ViewResult.redirect("/");
  }
}
