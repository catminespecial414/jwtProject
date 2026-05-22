package com.example.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.dto.Account;
import com.example.entity.dto.AccountDetails;
import com.example.entity.vo.request.UserDetailsOperateVO;
import com.example.mapper.AccountDetailsMapper;
import com.example.service.AccountDetailsService;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AccountDetailsServiceImpl extends ServiceImpl<AccountDetailsMapper, AccountDetails> implements AccountDetailsService {
    @Resource
    AccountService accountService;

    @Override
    public AccountDetails findAccountDetailsById(int id) {
        return this.getById(id);
    }

    @Override
    @Transactional
    public synchronized boolean saveAccountDetails(int id, UserDetailsOperateVO vo) {
        Account account = accountService.findAccountByUsernameOrEmail(vo.getName());
        if (account == null || account.getUsername().equals(vo.getName())) {
            accountService.update()
                    .eq("id", id)
                    .set("username", vo.getName())
                    .update();
            this.saveOrUpdate(AccountDetails.builder()
                    .id(id)
                    .wx(vo.getWx())
                    .qq(vo.getQq())
                    .sex(vo.getSex())
                    .description(vo.getDescription())
                    .build());
            return true;
        }
        return false;
    }
}
