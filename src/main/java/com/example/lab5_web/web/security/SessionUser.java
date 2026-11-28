package com.example.lab5_web.web.security;

import com.example.lab5_web.library.entity.AppUser;
import com.example.lab5_web.library.entity.UserRole;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Минимальные сведения о пользователе, сохраняемые в HttpSession. */
public class SessionUser implements Serializable {
  private static final long serialVersionUID = 1L;
  public static final String SESSION_ATTRIBUTE = "authUser";

  private final Long id;
  private final String username;
  private final UserRole role;
  private final LocalDateTime registeredAt;

  public SessionUser(Long id, String username, UserRole role, LocalDateTime registeredAt) {
    this.id = id;
    this.username = username;
    this.role = role;
    this.registeredAt = registeredAt;
  }

  public static SessionUser from(AppUser user) {
    return new SessionUser(user.getId(), user.getUsername(), user.getRole(), user.getRegisteredAt());
  }

  public Long getId() { return id; }
  public String getUsername() { return username; }
  public UserRole getRole() { return role; }
  public LocalDateTime getRegisteredAt() { return registeredAt; }
}
