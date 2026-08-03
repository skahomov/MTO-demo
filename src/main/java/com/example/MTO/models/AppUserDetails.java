package com.example.MTO.models;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class AppUserDetails extends User {
    private final String display_name;

    public AppUserDetails(String display_name,
                          String email,
                          String password,
                          Collection<? extends GrantedAuthority> authorities) {
        super(email, password, authorities); // username = email!
        this.display_name = display_name;
    }

    public String getDisplay_name() {
        return display_name;
    }
}