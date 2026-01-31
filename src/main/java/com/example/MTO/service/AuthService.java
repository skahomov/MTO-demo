package com.example.MTO.service;

import com.example.MTO.models.User;

public interface AuthService {
    User getUser(String email);
}
