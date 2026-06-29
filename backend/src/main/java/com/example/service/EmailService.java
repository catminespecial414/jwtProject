package com.example.service;

public interface EmailService {
    void sendVerifyEmail(String type, String email, Integer code);
}
