package com.example.lab5_web.web.command.user;

import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;

public class ReturnFormCommand implements Command {
  private final LookupDao lookupDao;

  public ReturnFormCommand(LookupDao lookupDao) {
    this.lookupDao = lookupDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    return ViewResult.view("return")
        .with("loans", lookupDao.openLoans())
        .with("overdueBefore", LocalDate.now().minusMonths(1));
  }
}
