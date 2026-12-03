package com.example.lab5_web.web.command.user;

import com.example.lab5_web.library.dao.LookupDao;
import com.example.lab5_web.library.entity.Loan;
import com.example.lab5_web.library.entity.Reader;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.web.command.Command;
import com.example.lab5_web.web.command.Params;
import com.example.lab5_web.web.command.ViewResult;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ReturnFormCommand implements Command {
  private final LookupDao lookupDao;

  public ReturnFormCommand(LookupDao lookupDao) {
    this.lookupDao = lookupDao;
  }

  @Override
  public ViewResult execute(HttpServletRequest request) throws LibraryException {
    List<Loan> allLoans = lookupDao.openLoans();

    Map<Integer, Reader> readersWithLoans = new LinkedHashMap<>();
    for (Loan loan : allLoans) {
      readersWithLoans.putIfAbsent(loan.getReader().getId(), loan.getReader());
    }
    List<Reader> loanReaders = new ArrayList<>(readersWithLoans.values());
    loanReaders.sort(Comparator.comparing(Reader::getFullName, String.CASE_INSENSITIVE_ORDER));

    Integer selectedReaderId = null;
    String rawReaderId = Params.text(request, "readerId");
    if (!rawReaderId.isEmpty()) {
      try {
        selectedReaderId = Integer.valueOf(rawReaderId);
      } catch (NumberFormatException ignored) {
        selectedReaderId = null;
      }
    }

    List<Loan> shownLoans = allLoans;
    if (selectedReaderId != null) {
      Integer filterId = selectedReaderId;
      shownLoans = allLoans.stream()
          .filter(loan -> Objects.equals(loan.getReader().getId(), filterId))
          .toList();
    }

    return ViewResult.view("return")
        .with("loans", shownLoans)
        .with("totalLoans", allLoans.size())
        .with("loanReaders", loanReaders)
        .with("selectedReaderId", selectedReaderId)
        .with("overdueBefore", LocalDate.now().minusMonths(1));
  }
}
