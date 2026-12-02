package com.example.lab5_web.web.command.user;

import com.example.lab5_web.library.dao.ReaderDao;
import com.example.lab5_web.library.entity.Reader;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.Params;
import com.example.lab5_web.web.command.ViewResult;
import com.example.lab5_web.web.security.AccessPolicy;
import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;

public class AddReaderCommand implements Command {
  private static final int MAX_TEXT = 255;
  private static final String PHONE_PATTERN = "[+0-9()\\-\\s]{5,20}";
  private final ReaderDao readerDao;

  public AddReaderCommand(ReaderDao readerDao) {
    this.readerDao = readerDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    SessionUser user = AccessPolicy.currentUser(request);
    if (user == null) {
      return ViewResult.redirect("/login");
    }

    String fullName = Params.text(request, "fullName");
    String phone = Params.text(request, "phone");
    String address = Params.text(request, "address");

    String error = validate(fullName, phone, address);
    if (error != null) {
      Flash.error(request.getSession(), error);
      return ViewResult.redirect("/addreader");
    }

    try {
      if (user.getRole() == UserRole.ADMIN) {
        Reader reader = readerDao.create(fullName, phone, address);
        Flash.ok(request.getSession(), "Читатель «" + reader.getFullName() + "» добавлен (ID " + reader.getId() + ").");
      } else {
        Reader reader = readerDao.createForUser(user.getId(), fullName, phone, address);
        request.getSession().setAttribute(SessionUser.SESSION_ATTRIBUTE, user.withReaderId(reader.getId()));
        Flash.ok(request.getSession(), "Ваши данные читателя сохранены (ID " + reader.getId() + ").");
      }
    } catch (LibraryException e) {
      if (e.getErrorCode() == LibraryException.ErrorCode.DB_UNAVAILABLE) {
        throw e;
      }
      Flash.error(request.getSession(), e.getUserMessage());
    }
    return ViewResult.redirect("/addreader");
  }

  private String validate(String fullName, String phone, String address) {
    if (fullName.length() < 2 || fullName.length() > MAX_TEXT) {
      return "ФИО должно содержать от 2 до 255 символов.";
    }
    if (!phone.matches(PHONE_PATTERN)) {
      return "Телефон должен содержать от 5 до 20 символов: цифры, «+», пробелы, скобки и дефисы.";
    }
    if (address.isEmpty() || address.length() > MAX_TEXT) {
      return "Адрес обязателен и не должен быть длиннее 255 символов.";
    }
    return null;
  }
}
