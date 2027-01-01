package com.learn.catalog.user;

import com.learn.catalog.common.persistence.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

// Таблица называется users, а не user: USER — зарезервированное слово в PostgreSQL
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    private String username;
    private String password;

    // STRING: в базе хранится 'ADMIN', а не номер константы (ORDINAL — 0, 1...),
    // иначе перестановка констант в enum молча поменяла бы всем пользователям роли
    @Enumerated(EnumType.STRING)
    private Role role;

    protected User() {
    }

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }
}
