package com.example.lab5_web.library.dao;

import com.example.lab5_web.library.JpaUtil;
import com.example.lab5_web.library.entity.*;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.library.exception.LibraryException.ErrorCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BookDao {
  private static final Logger log = LoggerFactory.getLogger(BookDao.class);

  // Свободные экземпляры книги по названию: не списанные и не выданные на руки
  public List<BookCopy> findFreeCopies(String title) throws LibraryException {
    log.info("БД: поиск свободных экземпляров книги '{}'", title);
    EntityManager em = null;
    try {
      em = JpaUtil.createEntityManager();
      CriteriaBuilder cb = em.getCriteriaBuilder();
      CriteriaQuery<BookCopy> cq = cb.createQuery(BookCopy.class);
      Root<BookCopy> copy = cq.from(BookCopy.class);
      Join<BookCopy, Book> book = copy.join(BookCopy_.book);

      // подзапрос: открытая выдача (return_date IS NULL) этого экземпляра
      Subquery<Integer> openLoan = cq.subquery(Integer.class);
      Root<Loan> loan = openLoan.from(Loan.class);
      openLoan.select(cb.literal(1))
          .where(cb.equal(loan.get(Loan_.bookCopy), copy),
                 cb.isNull(loan.get(Loan_.returnDate)));

      List<Predicate> conditions = new ArrayList<>();
      if (title != null && !title.isBlank()) {
        conditions.add(cb.equal(book.get(Book_.title), title));
      }
      conditions.add(cb.or(cb.isNull(copy.get(BookCopy_.writtenOff)),
                           cb.isFalse(copy.get(BookCopy_.writtenOff))));
      conditions.add(cb.not(cb.exists(openLoan)));

      cq.select(copy)
          .where(conditions.toArray(new Predicate[0]))
          .orderBy(cb.asc(book.get(Book_.title)), cb.asc(copy.get(BookCopy_.id)));

      List<BookCopy> copies = em.createQuery(cq).getResultList();
      log.info("БД: найдено {} свободных экземпляров для книги '{}'", copies.size(), title);
      return copies;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при поиске свободных экземпляров книги '{}'", title, e);
      throw new LibraryException(ErrorCode.QUERY_ERROR,
          "Не удалось найти свободные экземпляры книги '" + title + "'", e);
    } finally {
      if (em != null) {
        em.close();
      }
    }
  }

  // Книги автора с указанным ФИО. Условие добавляется динамически:
  // если ФИО пустое, возвращаются все книги
  public List<Book> findByAuthor(String authorName) throws LibraryException {
    log.info("БД: поиск книг автора '{}'", authorName);
    EntityManager em = null;
    try {
      em = JpaUtil.createEntityManager();
      CriteriaBuilder cb = em.getCriteriaBuilder();
      CriteriaQuery<Book> cq = cb.createQuery(Book.class);
      Root<Book> book = cq.from(Book.class);

      List<Predicate> conditions = new ArrayList<>();
      if (authorName != null && !authorName.isBlank()) {
        Join<Book, Author> author = book.join(Book_.authors);
        conditions.add(cb.equal(author.get(Author_.fullName), authorName));
      }

      cq.select(book).distinct(true)
          .where(conditions.toArray(new Predicate[0]))
          .orderBy(cb.asc(book.get(Book_.title)));

      List<Book> books = em.createQuery(cq).getResultList();
      log.info("БД: найдено {} книг для автора '{}'", books.size(), authorName);
      return books;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при поиске книг автора '{}'", authorName, e);
      throw new LibraryException(ErrorCode.QUERY_ERROR,
          "Не удалось найти книги автора '" + authorName + "'", e);
    } finally {
      if (em != null) {
        em.close();
      }
    }
  }

  public Book addBook(String title, String publisher, String publishYear,
                      List<Integer> authorIds, List<String> newAuthorNames) throws LibraryException {
    log.info("БД: добавление книги '{}'", title);
    EntityManager em = null;
    EntityTransaction tx = null;
    try {
      em = JpaUtil.createEntityManager();
      tx = em.getTransaction();
      tx.begin();

      CriteriaBuilder cb = em.getCriteriaBuilder();

      CriteriaQuery<Long> duplicateQuery = cb.createQuery(Long.class);
      Root<Book> existing = duplicateQuery.from(Book.class);
      duplicateQuery.select(cb.count(existing)).where(
          cb.equal(cb.lower(existing.get(Book_.title)), title.toLowerCase(Locale.ROOT)),
          cb.equal(cb.lower(existing.get(Book_.publisher)), publisher.toLowerCase(Locale.ROOT)),
          cb.equal(existing.get(Book_.publishYear), publishYear));
      if (em.createQuery(duplicateQuery).getSingleResult() > 0) {
        log.warn("БД: книга '{}' ({}, {}) уже существует", title, publisher, publishYear);
        throw new LibraryException(ErrorCode.BOOK_EXISTS,
            "Такая книга уже есть в библиотеке. Добавьте новый экземпляр существующей книги");
      }

      Set<Author> authors = new LinkedHashSet<>();
      for (Integer authorId : authorIds) {
        Author author = em.find(Author.class, authorId);
        if (author == null) {
          throw new LibraryException(ErrorCode.QUERY_ERROR,
              "Автор с ID " + authorId + " не найден");
        }
        authors.add(author);
      }
      for (String name : newAuthorNames) {
        CriteriaQuery<Author> authorQuery = cb.createQuery(Author.class);
        Root<Author> root = authorQuery.from(Author.class);
        authorQuery.select(root).where(
            cb.equal(cb.lower(root.get(Author_.fullName)), name.toLowerCase(Locale.ROOT)));
        Author author = em.createQuery(authorQuery).getResultStream().findFirst().orElse(null);
        if (author == null) {
          author = new Author(name);
          em.persist(author);
        }
        authors.add(author);
      }

      Book book = new Book(title, publisher, publishYear);
      book.getAuthors().addAll(authors);
      em.persist(book);

      tx.commit();
      log.info("БД: книга '{}' добавлена с ID {}", title, book.getId());
      return book;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при добавлении книги '{}'", title, e);
      throw new LibraryException(ErrorCode.TRANSACTION_ERROR,
          "Не удалось добавить книгу '" + title + "'", e);
    } finally {
      if (tx != null && tx.isActive()) {
        tx.rollback();
        log.warn("БД: транзакция добавления книги '{}' откатана", title);
      }
      if (em != null) {
        em.close();
      }
    }
  }
}
