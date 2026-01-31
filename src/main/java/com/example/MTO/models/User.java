package com.example.MTO.models;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(schema = "public", name="nc_users_v2")
public class User implements Serializable {

    @Id
    @Column(unique = true, nullable = false)
    private String id;

    @Column(name = "display_name")
    private String username;

    @Column
    private String password;

    @Column
    private String email;

    @Enumerated(EnumType.STRING)
    @Column
    private Roles roles;

    public User() {
    }

    public User(String id, String email, String password, Roles role) {
        if (username == null) this.username = "null";
        else this.username = username;
        this.password = password;
        this.email = email;
        this.roles = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Roles getRole() {
        return roles;
    }
}
