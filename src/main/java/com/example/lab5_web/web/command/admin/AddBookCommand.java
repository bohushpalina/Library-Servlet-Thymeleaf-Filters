package com.example.lab5_web.web.command.admin;

import com.example.lab5_web.library.dao.BookDao;
import com.example.lab5_web.library.entity.Book;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.Params;
import com.example.lab5_web.web.command.ViewResult;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddBookCommand implements Command {
  private static final int MAX_TEXT = 255;
  private final BookDao bookDao;

  public AddBookCommand(BookDao bookDao) {
    this.bookDao = bookDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    try {
      String title = Params.text(request, "title");
      String publisher = Params.text(request, "publisher");
      String publishYear = Params.text(request, "publishYear");
      List<Integer> authorIds = parseAuthorIds(request.getParameterValues("authorIds"));
      List<String> newAuthors = parseNewAuthors(Params.text(request, "newAuthors"));

      String error = validate(title, publisher, publishYear, authorIds, newAuthors);
      if (error != null) {
        Flash.error(request.getSession(), error);
        return ViewResult.redirect("/addbook");
      }

      Book book = bookDao.addBook(title, publisher, publishYear, authorIds, newAuthors);
      Flash.ok(request.getSession(), "Книга «" + book.getTitle() + "» добавлена (ID " + book.getId()
          + "). Теперь можно добавить её экземпляры.");
    } catch (NumberFormatException e) {
      Flash.error(request.getSession(), "Выберите авторов из списка.");
    } catch (LibraryException e) {
      if (e.getErrorCode() == LibraryException.ErrorCode.DB_UNAVAILABLE) {
        throw e;
      }
      Flash.error(request.getSession(), e.getUserMessage());
    }
    return ViewResult.redirect("/addbook");
  }

  private String validate(String title, String publisher, String publishYear,
                          List<Integer> authorIds, List<String> newAuthors) {
    if (title.isEmpty() || title.length() > MAX_TEXT) {
      return "Название книги обязательно и не должно быть длиннее 255 символов.";
    }
    if (publisher.isEmpty() || publisher.length() > MAX_TEXT) {
      return "Издательство обязательно и не должно быть длиннее 255 символов.";
    }
    if (!publishYear.matches("\\d{4}")) {
      return "Год издания должен состоять из четырёх цифр.";
    }
    int year = Integer.parseInt(publishYear);
    if (year < 1000 || year > LocalDate.now().getYear()) {
      return "Год издания должен быть в диапазоне от 1000 до " + LocalDate.now().getYear() + ".";
    }
    if (authorIds.isEmpty() && newAuthors.isEmpty()) {
      return "Выберите хотя бы одного автора или введите нового.";
    }
    for (String name : newAuthors) {
      if (name.length() > MAX_TEXT) {
        return "Имя автора не должно быть длиннее 255 символов.";
      }
    }
    return null;
  }

  private List<Integer> parseAuthorIds(String[] values) {
    List<Integer> ids = new ArrayList<>();
    if (values != null) {
      for (String value : values) {
        Integer id = Integer.valueOf(value.trim());
        if (!ids.contains(id)) {
          ids.add(id);
        }
      }
    }
    return ids;
  }

  private List<String> parseNewAuthors(String raw) {
    Map<String, String> unique = new LinkedHashMap<>();
    for (String part : raw.split(";")) {
      String name = part.trim();
      if (!name.isEmpty()) {
        unique.putIfAbsent(name.toLowerCase(Locale.ROOT), name);
      }
    }
    return new ArrayList<>(unique.values());
  }
}
