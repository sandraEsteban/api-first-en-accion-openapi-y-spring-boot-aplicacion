package com.packt.modern.api.entity;

import java.util.UUID;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
@Entity
@Table(name = "user_token")
public class UserTokenEntity {

  @Id
  @GeneratedValue
  @Column(name = "ID", updatable = false, nullable = false)
  private UUID id;

  @NotNull(message = "Refresh token is required.")
  @Basic(optional = false)
  @Column(name = "refresh_token")
  private String refreshToken;

  @ManyToOne(fetch = FetchType.LAZY)
  private UserEntity user;

  public UUID getId() {
    return id;
  }

  public UserTokenEntity setId(UUID id, UserEntity user, String refreshToken) {
    this.id = id;
    this.refreshToken = refreshToken;
    this.user = user;
    return this;
  }

  public String getRefreshToken() {
    return refreshToken;
  }

  public UserTokenEntity setRefreshToken(String refreshToken) {
    this.refreshToken = refreshToken;
    return this;
  }

  public UserEntity getUser() {
    return user;
  }

  public UserTokenEntity setUser(UserEntity user) {
    this.user = user;
    return this;
  }
}
