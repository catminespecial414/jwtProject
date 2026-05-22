package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.Account;
import com.example.entity.vo.request.ConformResetVO;
import com.example.entity.vo.request.EmailModifyVO;
import com.example.entity.vo.request.EmailRegisterVO;
import com.example.entity.vo.request.EmailResetVO;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface AccountService extends IService<Account>, UserDetailsService {
    Account findAccountByUsernameOrEmail(String usernameOrEmail);
    String registerEmailVerifyCode(String type, String email, String ip);
    String registerEmailAccount(EmailRegisterVO emailRegisterVO);
    String resetEmailPassword(EmailResetVO emailResetVO,String state);
    String resetConfirm(ConformResetVO conformResetVO);

    Account findUserDetailsByUserId(int id);

    String modifyEmail(int id, EmailModifyVO emailModifyVO);
}
