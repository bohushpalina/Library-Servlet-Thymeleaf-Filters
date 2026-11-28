package com.example.lab5_web.web.command.guest;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;

import com.example.lab5_web.library.dao.UserDao;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.LogUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Создаёт учётную запись с выбранной пользователем ролью. */
public class RegisterCommand implements Command {
  private static final Logger log = LoggerFactory.getLogger(RegisterCommand.class);
  private final UserDao userDao;

  public RegisterCommand(UserDao userDao) {
    this.userDao = userDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws Exception {
    String username = request.getParameter("username");
    String password = request.getParameter("password");
    String confirmPassword = request.getParameter("confirmPassword");
    String roleValue = request.getParameter("role");

    username = username == null ? "" : username.trim();
    if (username.length() < 3 || username.length() > 50 || username.chars().anyMatch(Character::isWhitespace)) {
      Flash.error(request.getSession(), "Логин должен содержать от 3 до 50 символов без пробелов.");
      return ViewResult.redirect("/register");
    }
    if (password == null || password.length() < 8 || password.length() > 100) {
      Flash.error(request.getSession(), "Пароль должен содержать от 8 до 100 символов.");
      return ViewResult.redirect("/register");
    }
    if (!password.equals(confirmPassword)) {
      Flash.error(request.getSession(), "Введённые пароли не совпадают.");
      return ViewResult.redirect("/register");
    }

    UserRole role;
    try {
      role = UserRole.valueOf(roleValue == null ? "" : roleValue.trim());
    } catch (IllegalArgumentException e) {
      Flash.error(request.getSession(), "Выберите одну из доступных ролей: GUEST, USER или ADMIN.");
      return ViewResult.redirect("/register");
    }

    if (!userDao.register(username, password, role)) {
      log.warn("Регистрация отклонена: логин '{}' уже занят, IP {}",
          LogUtil.clean(username), request.getRemoteAddr());
      Flash.error(request.getSession(), "Пользователь с таким логином уже существует.");
      return ViewResult.redirect("/register");
    }

    log.info("Регистрация пользователя: логин '{}', роль {}, IP {}",
        username, role, request.getRemoteAddr());
    Flash.ok(request.getSession(), "Регистрация завершена. Выбранная роль: " + role + ". Теперь войдите в систему.");
    return ViewResult.redirect("/login");
  }
}
