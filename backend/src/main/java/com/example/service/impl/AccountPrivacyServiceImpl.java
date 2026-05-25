package com.example.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.dto.AccountPrivacy;
import com.example.entity.vo.request.PrivacySettingVO;
import com.example.mapper.AccountPrivacyMapper;
import com.example.service.AccountPrivacyService;
import org.springframework.stereotype.Service;

import java.util.Optional;
@Service
public class AccountPrivacyServiceImpl extends ServiceImpl<AccountPrivacyMapper, AccountPrivacy> implements AccountPrivacyService {
    @Override
    public void setPrivacy(int id, PrivacySettingVO vo) {
        AccountPrivacy privacy = Optional.ofNullable(this.getById(id)).orElse(new AccountPrivacy(id));
        int status = vo.getStatus();
        switch (vo.getType()){
            case "phone": privacy.setPhone(status);
            case "email": privacy.setEmail(status);
            case "wx": privacy.setWx(status);
            case "qq": privacy.setQq(status);
            case "sex": privacy.setSex(status);
        }
        this.saveOrUpdate(privacy);
    }

    @Override
    public AccountPrivacy getAccountPrivacy(int id) {
        return Optional.ofNullable(this.getById(id)).orElse(new AccountPrivacy(id));
    }
}
