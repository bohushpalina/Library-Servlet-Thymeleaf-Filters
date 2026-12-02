package com.example.lab5_web.web.command.admin;

import com.example.lab5_web.library.dao.BookCopyDao;
import com.example.lab5_web.library.entity.BookCopy;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.Params;
import com.example.lab5_web.web.command.ViewResult;
import jakarta.servlet.http.HttpServletRequest;

public class AddCopyCommand implements Command {
  private static final int MAX_INVENTORY = 50;
  private final BookCopyDao bookCopyDao;

  public AddCopyCommand(BookCopyDao bookCopyDao) {
    this.bookCopyDao = bookCopyDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    try {
      int bookId = Params.intParam(request, "bookId");
      String inventoryNumber = Params.text(request, "inventoryNumber");

      if (inventoryNumber.isEmpty() || inventoryNumber.length() > MAX_INVENTORY) {
        Flash.error(request.getSession(),
            "Инвентарный номер обязателен и не должен быть длиннее 50 символов.");
        return ViewResult.redirect("/addcopy");
      }

      BookCopy copy = bookCopyDao.addCopy(bookId, inventoryNumber);
      Flash.ok(request.getSession(), "Экземпляр (инв. " + copy.getInventoryNumber() + ") книги «"
          + copy.getBook().getTitle() + "» добавлен, ID " + copy.getId() + ".");
    } catch (NumberFormatException e) {
      Flash.error(request.getSession(), "Выберите книгу из списка.");
    } catch (LibraryException e) {
      if (e.getErrorCode() == LibraryException.ErrorCode.DB_UNAVAILABLE) {
        throw e;
      }
      Flash.error(request.getSession(), e.getUserMessage());
    }
    return ViewResult.redirect("/addcopy");
  }
}
