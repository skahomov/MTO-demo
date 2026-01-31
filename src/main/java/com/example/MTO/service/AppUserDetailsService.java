package com.example.MTO.service;

import com.example.MTO.models.Roles;
import com.example.MTO.repositories.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("=== LOADING USER BY EMAIL: " + email + " ===");

        return userRepository.findByEmail(email)
                .map(dbUser -> {
                    System.out.println("User found in DB:");
                    System.out.println("- Email: " + dbUser.getEmail());
                    System.out.println("- Password hash: " + dbUser.getPassword());
//                    System.out.println("- Role: " + dbUser.getRole());

                    return new User(
                            dbUser.getUsername(),
                            dbUser.getPassword(),
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + Roles.editor))
                    );
                })
                .orElseThrow(() -> {
                    System.out.println("User NOT found: " + email);
                    return new UsernameNotFoundException(email + " was not found!");
                });
    }
}