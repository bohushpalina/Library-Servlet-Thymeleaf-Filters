package com.example.lab5_web.web.command.user;

import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.dao.UserDao;
import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.entity.Reader;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.ViewResult;
import com.example.lab5_web.web.security.AccessPolicy;
import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;

public class AddReaderFormCommand implements Command {
  private final UserDao userDao;
  private final LookupDao lookupDao;

  public AddReaderFormCommand(UserDao userDao, LookupDao lookupDao) {
    this.userDao = userDao;
    this.lookupDao = lookupDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    ViewResult result = ViewResult.view("addreader");
    SessionUser user = AccessPolicy.currentUser(request);
    if (user == null || user.getRole() == UserRole.ADMIN) {
      return result;
    }

    AppUser account = userDao.findById(user.getId());
    Integer readerId = account == null ? null : account.getReaderId();
    if (readerId != null) {
      Reader reader = lookupDao.find(Reader.class, readerId);
      if (reader != null) {
        result.with("ownReader", reader);
      }
    }
    if (readerId != null && !readerId.equals(user.getReaderId())) {
      request.getSession().setAttribute(SessionUser.SESSION_ATTRIBUTE, user.withReaderId(readerId));
    }
    return result;
  }
}
