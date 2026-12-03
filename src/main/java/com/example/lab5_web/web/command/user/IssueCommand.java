package com.example.lab5_web.web.command.user;

import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.Params;
import com.example.lab5_web.web.command.ViewResult;

import com.example.lab5_web.library.dao.LoanDao;
import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.dao.UserDao;
import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.entity.BookCopy;
import com.example.lab5_web.library.entity.Librarian;
import com.example.lab5_web.library.entity.Reader;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.security.AccessPolicy;
import com.example.lab5_web.web.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;

/** Операция 3 (ЛР3), шаг 2: оформить выдачу экземпляра читателю (POST). */
public class IssueCommand implements Command {
  private final LoanDao loanDao;
  private final LookupDao lookupDao;
  private final UserDao userDao;

  public IssueCommand(LoanDao loanDao, LookupDao lookupDao, UserDao userDao) {
    this.loanDao = loanDao;
    this.lookupDao = lookupDao;
    this.userDao = userDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    try {
      int copyId = Params.intParam(request, "copyId");
      int readerId;
      SessionUser user = AccessPolicy.currentUser(request);
      if (user != null && user.getRole() == UserRole.ADMIN) {
        readerId = Params.intParam(request, "readerId");
      } else {
        AppUser account = user == null ? null : userDao.findById(user.getId());
        if (account == null || account.getReaderId() == null) {
          Flash.error(request.getSession(),
              "Сначала создайте своего читателя в разделе «Мой читатель»: книги выдаются только вам.");
          return ViewResult.redirect("/issue");
        }
        readerId = account.getReaderId();
      }
      int librarianId = Params.intParam(request, "librarianId");

      BookCopy copy = lookupDao.find(BookCopy.class, copyId);
      Reader reader = lookupDao.find(Reader.class, readerId);
      Librarian librarian = lookupDao.find(Librarian.class, librarianId);

      loanDao.issueBook(copyId, readerId, librarianId);

      String title = copy != null ? copy.getBook().getTitle() : "экземпляр " + copyId;
      String readerName = reader != null ? reader.getFullName() : "читатель " + readerId;
      String librarianName = librarian != null ? librarian.getFullName() : "библиотекарь " + librarianId;
      Flash.ok(request.getSession(), "Книга «" + title + "» выдана читателю " + readerName
          + " (оформил: " + librarianName + ").");
    } catch (NumberFormatException e) {
      Flash.error(request.getSession(), "Выберите экземпляр, читателя и библиотекаря из списков.");
    } catch (LibraryException e) {
      if (e.getErrorCode() == LibraryException.ErrorCode.DB_UNAVAILABLE) {
        throw e;                                   // критическая ошибка: страница error.html
      }
      Flash.error(request.getSession(), e.getUserMessage());
    }
    return ViewResult.redirect("/issue");          // Post/Redirect/Get
  }
}
