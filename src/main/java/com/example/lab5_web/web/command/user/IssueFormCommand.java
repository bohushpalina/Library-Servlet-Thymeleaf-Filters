package com.example.lab5_web.web.command.user;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;

import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.dao.UserDao;
import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.entity.Reader;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.security.AccessPolicy;
import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;

/** Операция 3 (ЛР3), шаг 1: форма выдачи книги со списками экземпляров, читателей и библиотекарей. */
public class IssueFormCommand implements Command {
  private final LookupDao lookupDao;
  private final UserDao userDao;

  public IssueFormCommand(LookupDao lookupDao, UserDao userDao) {
    this.lookupDao = lookupDao;
    this.userDao = userDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    ViewResult result = ViewResult.view("issue")
        .with("copies", lookupDao.freeCopies())
        .with("librarians", lookupDao.librarians());

    SessionUser user = AccessPolicy.currentUser(request);
    if (user != null && user.getRole() == UserRole.ADMIN) {
      return result.with("readers", lookupDao.readers());
    }

    AppUser account = user == null ? null : userDao.findById(user.getId());
    Integer readerId = account == null ? null : account.getReaderId();
    Reader ownReader = readerId == null ? null : lookupDao.find(Reader.class, readerId);
    return result.with("selfOnly", true).with("ownReader", ownReader);
  }
}
