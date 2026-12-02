package com.example.lab5_web.library.dao;

import com.example.lab5_web.library.JpaUtil;
import com.example.lab5_web.library.entity.Book;
import com.example.lab5_web.library.entity.BookCopy;
import com.example.lab5_web.library.entity.BookCopy_;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.library.exception.LibraryException.ErrorCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.criteria.Root;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class BookCopyDao {
  private static final Logger log = LoggerFactory.getLogger(BookCopyDao.class);

  // Списывает экземпляр по id; если его нет, выбрасывает COPY_NOT_FOUND
  public void writeOff(int copyId) throws LibraryException {
    log.info("БД: списание экземпляра {}", copyId);
    EntityManager em = null;
    EntityTransaction tx = null;
    try {
      em = JpaUtil.createEntityManager();
      tx = em.getTransaction();
      tx.begin();

      CriteriaBuilder cb = em.getCriteriaBuilder();
      CriteriaUpdate<BookCopy> update = cb.createCriteriaUpdate(BookCopy.class);
      Root<BookCopy> copy = update.from(BookCopy.class);
      update.set(copy.get(BookCopy_.writtenOff), true)
            .where(cb.equal(copy.get(BookCopy_.id), copyId));

      int updated = em.createQuery(update).executeUpdate();

      if (updated == 0) {
        log.warn("БД: экземпляр книги с ID {} не найден для списания", copyId);
        throw new LibraryException(ErrorCode.COPY_NOT_FOUND,
            "Экземпляр книги с ID " + copyId + " не найден");
      }
      tx.commit();
      log.info("БД: экземпляр книги с ID {} успешно списан", copyId);
    } catch (PersistenceException e) {
      log.error("БД: ошибка при списании экземпляра книги {}", copyId, e);
      throw new LibraryException(ErrorCode.QUERY_ERROR,
          "Не удалось списать экземпляр книги " + copyId, e);
    } finally {
      if (tx != null && tx.isActive()) {
        tx.rollback();
        log.warn("БД: транзакция списания экземпляра {} откатана", copyId);
      }
      if (em != null) {
        em.close();
      }
    }
  }

  public BookCopy addCopy(int bookId, String inventoryNumber) throws LibraryException {
    log.info("БД: добавление экземпляра '{}' книги {}", inventoryNumber, bookId);
    EntityManager em = null;
    EntityTransaction tx = null;
    try {
      em = JpaUtil.createEntityManager();
      tx = em.getTransaction();
      tx.begin();

      Book book = em.find(Book.class, bookId);
      if (book == null) {
        log.warn("БД: книга с ID {} не найдена для добавления экземпляра", bookId);
        throw new LibraryException(ErrorCode.BOOK_NOT_FOUND,
            "Книга с ID " + bookId + " не найдена");
      }

      CriteriaBuilder cb = em.getCriteriaBuilder();
      CriteriaQuery<Long> cq = cb.createQuery(Long.class);
      Root<BookCopy> existing = cq.from(BookCopy.class);
      cq.select(cb.count(existing)).where(
          cb.equal(cb.lower(existing.get(BookCopy_.inventoryNumber)),
                   inventoryNumber.toLowerCase(Locale.ROOT)));
      if (em.createQuery(cq).getSingleResult() > 0) {
        log.warn("БД: инвентарный номер '{}' уже используется", inventoryNumber);
        throw new LibraryException(ErrorCode.INVENTORY_EXISTS,
            "Экземпляр с инвентарным номером '" + inventoryNumber + "' уже существует");
      }

      BookCopy copy = new BookCopy(book, inventoryNumber);
      em.persist(copy);

      tx.commit();
      log.info("БД: экземпляр '{}' книги {} добавлен с ID {}", inventoryNumber, bookId, copy.getId());
      return copy;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при добавлении экземпляра '{}' книги {}", inventoryNumber, bookId, e);
      throw new LibraryException(ErrorCode.TRANSACTION_ERROR,
          "Не удалось добавить экземпляр книги", e);
    } finally {
      if (tx != null && tx.isActive()) {
        tx.rollback();
        log.warn("БД: транзакция добавления экземпляра '{}' откатана", inventoryNumber);
      }
      if (em != null) {
        em.close();
      }
    }
  }
}
