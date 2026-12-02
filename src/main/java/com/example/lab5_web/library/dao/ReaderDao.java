package com.example.lab5_web.library.dao;

import com.example.lab5_web.library.JpaUtil;
import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.entity.Loan;
import com.example.lab5_web.library.entity.Loan_;
import com.example.lab5_web.library.entity.Reader;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.library.exception.LibraryException.ErrorCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

public class ReaderDao {
  private static final Logger log = LoggerFactory.getLogger(ReaderDao.class);

  // Читатели-должники: есть невозвращённая книга, выданная больше месяца назад
  public List<Reader> findDebtors() throws LibraryException {
    log.info("БД: поиск должников");
    EntityManager em = null;
    try {
      em = JpaUtil.createEntityManager();
      CriteriaBuilder cb = em.getCriteriaBuilder();
      CriteriaQuery<Reader> cq = cb.createQuery(Reader.class);
      Root<Reader> reader = cq.from(Reader.class);

      LocalDate limitDate = LocalDate.now().minusMonths(1);

      // подзапрос: просроченная невозвращённая выдача этого читателя
      Subquery<Integer> overdue = cq.subquery(Integer.class);
      Root<Loan> loan = overdue.from(Loan.class);
      overdue.select(cb.literal(1)).where(
          cb.equal(loan.get(Loan_.reader), reader),
          cb.isNull(loan.get(Loan_.returnDate)),
          cb.lessThan(loan.get(Loan_.issueDate), limitDate));

      cq.select(reader).where(cb.exists(overdue));

      List<Reader> debtors = em.createQuery(cq).getResultList();
      log.info("БД: найдено должников: {}", debtors.size());
      return debtors;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при поиске должников", e);
      throw new LibraryException(ErrorCode.QUERY_ERROR, "Не удалось получить список должников", e);
    } finally {
      if (em != null) {
        em.close();
      }
    }
  }

  public Reader create(String fullName, String phone, String address) throws LibraryException {
    log.info("БД: добавление читателя '{}'", fullName);
    EntityManager em = null;
    EntityTransaction tx = null;
    try {
      em = JpaUtil.createEntityManager();
      tx = em.getTransaction();
      tx.begin();

      Reader reader = new Reader(fullName, phone, address);
      em.persist(reader);

      tx.commit();
      log.info("БД: читатель '{}' добавлен с ID {}", fullName, reader.getId());
      return reader;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при добавлении читателя '{}'", fullName, e);
      throw new LibraryException(ErrorCode.TRANSACTION_ERROR,
          "Не удалось добавить читателя", e);
    } finally {
      if (tx != null && tx.isActive()) {
        tx.rollback();
        log.warn("БД: транзакция добавления читателя '{}' откатана", fullName);
      }
      if (em != null) {
        em.close();
      }
    }
  }

  public Reader createForUser(Long userId, String fullName, String phone, String address)
      throws LibraryException {
    log.info("БД: создание читателя '{}' для пользователя {}", fullName, userId);
    EntityManager em = null;
    EntityTransaction tx = null;
    try {
      em = JpaUtil.createEntityManager();
      tx = em.getTransaction();
      tx.begin();

      AppUser user = em.find(AppUser.class, userId, LockModeType.PESSIMISTIC_WRITE);
      if (user == null) {
        log.warn("БД: пользователь {} не найден", userId);
        throw new LibraryException(ErrorCode.USER_NOT_FOUND, "Учётная запись не найдена");
      }
      if (user.getReaderId() != null) {
        log.warn("БД: у пользователя {} уже есть читатель {}", userId, user.getReaderId());
        throw new LibraryException(ErrorCode.READER_LIMIT_REACHED,
            "Пользователь может создать только одного читателя, и он у вас уже есть");
      }

      Reader reader = new Reader(fullName, phone, address);
      em.persist(reader);
      em.flush();
      user.setReaderId(reader.getId());

      tx.commit();
      log.info("БД: читатель {} создан для пользователя {}", reader.getId(), userId);
      return reader;
    } catch (PersistenceException e) {
      log.error("БД: ошибка при создании читателя для пользователя {}", userId, e);
      throw new LibraryException(ErrorCode.TRANSACTION_ERROR,
          "Не удалось создать читателя", e);
    } finally {
      if (tx != null && tx.isActive()) {
        tx.rollback();
        log.warn("БД: транзакция создания читателя для пользователя {} откатана", userId);
      }
      if (em != null) {
        em.close();
      }
    }
  }
}
