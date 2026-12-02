package com.example.lab5_web.library.dao;

import com.example.lab5_web.library.JpaUtil;
import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.entity.UserRole;
import com.example.lab5_web.library.exception.LibraryException;
import com.example.lab5_web.library.exception.LibraryException.ErrorCode;
import com.example.lab5_web.library.security.PasswordHasher;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Locale;

/** DAO учётных записей: регистрация и поиск пользователя при входе. */
public class UserDao {
  private static final Logger log = LoggerFactory.getLogger(UserDao.class);

  public boolean register(String username, String password, UserRole role) throws LibraryException {
    if (role == null) {
      throw new IllegalArgumentException("Роль пользователя должна быть выбрана");
    }
    EntityManager em = null;
    EntityTransaction tx = null;
    try {
      em = JpaUtil.createEntityManager();
      tx = em.getTransaction();
      tx.begin();

      Long count = em.createQuery(
                      "SELECT COUNT(u) FROM AppUser u WHERE LOWER(u.username) = :username", Long.class)
              .setParameter("username", username.toLowerCase(Locale.ROOT))
              .getSingleResult();

      if (count > 0) {
        tx.rollback();
        log.info("Регистрация отклонена: логин '{}' уже существует", username);
        return false;
      }

      AppUser user = new AppUser(
              username,
              PasswordHasher.hash(password),
              role,
              LocalDateTime.now());
      em.persist(user);
      tx.commit();
      log.info("Зарегистрирован пользователь '{}' с ролью {}", username, user.getRole());
      return true;
    } catch (PersistenceException e) {
      rollback(tx);
      log.error("Ошибка БД при регистрации пользователя '{}'", username, e);
      throw new LibraryException(ErrorCode.TRANSACTION_ERROR,
              "Не удалось зарегистрировать пользователя. Убедитесь, что таблица app_user создана и база данных доступна.", e);
    } finally {
      if (em != null) {
        em.close();
      }
    }
  }

  public AppUser findByUsername(String username) throws LibraryException {
    EntityManager em = null;
    try {
      em = JpaUtil.createEntityManager();
      return em.createQuery(
                      "SELECT u FROM AppUser u WHERE LOWER(u.username) = :username", AppUser.class)
              .setParameter("username", username.toLowerCase(Locale.ROOT))
              .getResultStream()
              .findFirst()
              .orElse(null);
    } catch (PersistenceException e) {
      log.error("Ошибка БД при поиске пользователя '{}'", username, e);
      throw new LibraryException(ErrorCode.QUERY_ERROR,
              "Не удалось выполнить вход. Попробуйте позже.", e);
    } finally {
      if (em != null) {
        em.close();
      }
    }
  }

  public AppUser findById(Long id) throws LibraryException {
    EntityManager em = null;
    try {
      em = JpaUtil.createEntityManager();
      return em.find(AppUser.class, id);
    } catch (PersistenceException e) {
      log.error("Ошибка БД при поиске пользователя с id {}", id, e);
      throw new LibraryException(ErrorCode.QUERY_ERROR,
              "Не удалось получить данные пользователя. Попробуйте позже.", e);
    } finally {
      if (em != null) {
        em.close();
      }
    }
  }

  private void rollback(EntityTransaction tx) {
    if (tx != null && tx.isActive()) {
      try {
        tx.rollback();
      } catch (RuntimeException e) {
        log.warn("Не удалось отменить транзакцию регистрации: {}", e.getMessage());
      }
    }
  }
}
