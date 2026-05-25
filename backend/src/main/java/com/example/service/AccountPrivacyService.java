package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.dto.AccountPrivacy;
import com.example.entity.vo.request.PrivacySettingVO;

public interface AccountPrivacyService extends IService<AccountPrivacy> {
    void setPrivacy(int id, PrivacySettingVO privacySettingVO);

    AccountPrivacy getAccountPrivacy(int id);
}
