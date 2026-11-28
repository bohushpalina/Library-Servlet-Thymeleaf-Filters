package com.example.lab5_web.web.command.guest;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;

import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Завершает пользовательский сеанс. */
public class LogoutCommand implements Command {
  private static final Logger log = LoggerFactory.getLogger(LogoutCommand.class);

  @Override
  public ViewResult execute(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session != null) {
      Object value = session.getAttribute(SessionUser.SESSION_ATTRIBUTE);
      if (value instanceof SessionUser user) {
        log.info("Завершение сеанса: пользователь '{}', IP {}", user.getUsername(), request.getRemoteAddr());
      }
      session.removeAttribute(SessionUser.SESSION_ATTRIBUTE);
      session.invalidate();
    }
    return ViewResult.redirect("/login");
  }
}
