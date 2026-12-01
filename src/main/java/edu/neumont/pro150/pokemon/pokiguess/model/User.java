package edu.neumont.pro150.pokemon.pokiguess.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * User
 */
@Entity
@Table(name = "app_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @Column(nullable = false, length = 72)
    private String passwordHash;

    @Column(nullable = false, length = 20)
    private String role; // "USER" (register) or "ADMIN" (AdminSeeder)

    @Column(nullable = true)
    private Integer score;

    public User() {}

    public User(String username, String passwordHash, String role, Integer score) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.score = score;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public Integer getScore() {
        return score;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setScore(Integer score) {
        this.score = score;
    }
}
