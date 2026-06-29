package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.dto.EmailRecord;

import java.util.List;

public interface EmailService {
    void sendVerifyEmail(String type, String email, Integer code);
    Page<EmailRecord> listEmailRecords(int page, int size);
    boolean resendEmail(int id);
}
