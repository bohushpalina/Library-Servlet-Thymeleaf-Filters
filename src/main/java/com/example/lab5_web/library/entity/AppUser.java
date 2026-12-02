package com.example.lab5_web.library.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
public class AppUser implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "username", nullable = false, unique = true, length = 50)
  private String username;

  @Column(name = "password_hash", nullable = false, length = 255)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false, length = 16)
  private UserRole role;

  @Column(name = "registered_at", nullable = false)
  private LocalDateTime registeredAt;

  @Column(name = "reader_id", unique = true)
  private Integer readerId;

  public AppUser() {}

  public AppUser(String username, String passwordHash, UserRole role, LocalDateTime registeredAt) {
    this.username = username;
    this.passwordHash = passwordHash;
    this.role = role;
    this.registeredAt = registeredAt;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }
  public String getPasswordHash() { return passwordHash; }
  public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
  public UserRole getRole() { return role; }
  public void setRole(UserRole role) { this.role = role; }
  public LocalDateTime getRegisteredAt() { return registeredAt; }
  public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
  public Integer getReaderId() { return readerId; }
  public void setReaderId(Integer readerId) { this.readerId = readerId; }
}
