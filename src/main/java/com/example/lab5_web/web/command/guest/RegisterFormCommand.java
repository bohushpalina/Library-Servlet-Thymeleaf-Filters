package com.example.lab5_web.web.command.guest;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;

import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;

/** Отображает форму регистрации. */
public class RegisterFormCommand implements Command {
  @Override
  public ViewResult execute(HttpServletRequest request) {
    Object user = request.getSession().getAttribute(SessionUser.SESSION_ATTRIBUTE);
    return user == null ? ViewResult.view("register") : ViewResult.redirect("/");
  }
}
