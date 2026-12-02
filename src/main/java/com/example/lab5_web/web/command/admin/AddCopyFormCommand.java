package com.example.lab5_web.web.command.admin;

import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;
import jakarta.servlet.http.HttpServletRequest;

public class AddCopyFormCommand implements Command {
  private final LookupDao lookupDao;

  public AddCopyFormCommand(LookupDao lookupDao) {
    this.lookupDao = lookupDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    return ViewResult.view("addcopy").with("books", lookupDao.books());
  }
}
