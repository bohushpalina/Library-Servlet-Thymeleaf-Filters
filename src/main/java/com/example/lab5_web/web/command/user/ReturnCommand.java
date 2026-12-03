package com.example.lab5_web.web.command.user;

import com.example.lab5_web.library.dao.LoanDao;
import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.entity.Loan;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.Flash;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.Params;
import com.example.lab5_web.web.command.ViewResult;
import jakarta.servlet.http.HttpServletRequest;

public class ReturnCommand implements Command {
  private final LoanDao loanDao;
  private final LookupDao lookupDao;

  public ReturnCommand(LoanDao loanDao, LookupDao lookupDao) {
    this.loanDao = loanDao;
    this.lookupDao = lookupDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    String filter = Params.text(request, "filterReaderId");
    String backPath = filter.matches("\\d+") ? "/return?readerId=" + filter : "/return";
    try {
      int loanId = Params.intParam(request, "loanId");
      Loan loan = lookupDao.find(Loan.class, loanId);

      loanDao.returnBook(loanId);

      String what = loan != null
          ? "«" + loan.getBookCopy().getBook().getTitle() + "» (инв. " + loan.getBookCopy().getInventoryNumber() + ")"
          : "выдача " + loanId;
      String from = loan != null ? " от читателя " + loan.getReader().getFullName() : "";
      Flash.ok(request.getSession(), "Возвращена книга " + what + from + ".");
    } catch (NumberFormatException e) {
      Flash.error(request.getSession(), "Выберите выдачу из списка.");
    } catch (LibraryException e) {
      if (e.getErrorCode() == LibraryException.ErrorCode.DB_UNAVAILABLE) {
        throw e;
      }
      Flash.error(request.getSession(), e.getUserMessage());
    }
    return ViewResult.redirect(backPath);
  }
}
