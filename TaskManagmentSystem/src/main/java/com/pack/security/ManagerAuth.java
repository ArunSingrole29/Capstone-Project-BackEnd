package com.pack.security;


import org.springframework.stereotype.Component;

@Component
public class ManagerAuth {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    public boolean authenticate(String username, String password) {
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }
}

