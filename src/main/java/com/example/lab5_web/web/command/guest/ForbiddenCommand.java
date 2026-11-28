package com.example.lab5_web.web.command.guest;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;

import jakarta.servlet.http.HttpServletRequest;

public class ForbiddenCommand implements Command {
  @Override
  public ViewResult execute(HttpServletRequest request) {
    return ViewResult.view("403");
  }
}
