package com.example.controller.admin;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.dto.AccountDetails;
import com.example.entity.dto.AccountPrivacy;
import com.example.entity.vo.response.AccountPrivacyVO;
import com.example.entity.vo.response.AccountVO;
import com.example.service.AccountDetailsService;
import com.example.service.AccountPrivacyService;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("api/admin")
public class AccountAdminController {

    @Resource
    AccountService accountService;

    @Resource
    AccountPrivacyService accountPrivacyService;

    @Resource
    AccountDetailsService accountDetailsService;

    @Resource
    StringRedisTemplate template;

    @Value("${spring.security.jwt.expire}")
    private int expire;

    @GetMapping("/user-list")
    public RestBean<JSONObject> userList(int page, int size) {
        JSONObject jsonObject = new JSONObject();
        List<AccountVO> list = accountService.page(Page.of(page, size))
                .getRecords()
                .stream()
                .map(a -> a.asViewObject(AccountVO.class))
                .toList();
        jsonObject.put("list", list);
        jsonObject.put("total", accountService.count());
        return RestBean.success(jsonObject);
    }

    @GetMapping("/detail")
    public RestBean<JSONObject> detail(int id) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("details", accountDetailsService.findAccountDetailsById(id));
        jsonObject.put("privacy" , accountPrivacyService.getAccountPrivacy(id));
        return RestBean.success(jsonObject);
    }

    @PostMapping("/save-user")
    public RestBean<Void> saveUser(@RequestBody JSONObject vo) {
        System.out.println(vo);
        int id = vo.getInteger("id");
        Account account = accountService.findUserDetailsByUserId(id);
        Account save = vo.toJavaObject(Account.class);
        handleBanned(account, save);
        BeanUtils.copyProperties(save, account, "password", "registerDate");
        accountService.saveOrUpdate( account);
        AccountDetails saveDetails = accountDetailsService.getById(id);
        BeanUtils.copyProperties(vo.getJSONObject("details").toJavaObject(AccountDetails.class), saveDetails);
        accountDetailsService.saveOrUpdate(saveDetails);

        AccountPrivacy savePrivacy = accountPrivacyService.getAccountPrivacy(id);
        BeanUtils.copyProperties(vo.getJSONObject("privacy").toJavaObject(AccountPrivacy.class), savePrivacy);
        accountPrivacyService.saveOrUpdate(savePrivacy);
        return RestBean.success();
    }

    private void handleBanned(Account old, Account current){
        String key = Const.BANNED_BLOCK + old.getId();
        if (!old.getBanned() && current.getBanned()){
            template.opsForValue().set(key, "true", expire, TimeUnit.HOURS);
        }
        else if(old.getBanned() && !current.getBanned()){
            template.delete(key);
        }
    }
}
