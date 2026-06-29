package com.example.controller.admin;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.dto.AccountDetails;
import com.example.entity.dto.AccountPrivacy;
import com.example.entity.vo.response.AccountVO;
import com.example.service.AccountDetailsService;
import com.example.service.AccountPrivacyService;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/admin")
public class AccountAdminController {

    @Resource
    AccountService accountService;

    @Resource
    AccountPrivacyService accountPrivacyService;

    @Resource
    AccountDetailsService accountDetailsService;

    @GetMapping("/user-list")
    public RestBean<JSONObject> userList(@RequestParam int page,
                                         @RequestParam int size,
                                         @RequestParam(required = false) String keyWord) {
        JSONObject jsonObject = new JSONObject();
        Page<Account> accountPage = (Page<Account>) accountService.page(Page.of(page, size), Wrappers.<Account>query()
                .eq(keyWord != null, "id", keyWord)
                .or().like("username", "%" + keyWord + "%"));
        List<AccountVO> list = accountPage
                .getRecords()
                .stream()
                .map(a -> a.asViewObject(AccountVO.class))
                .toList();
        jsonObject.put("list", list);
        jsonObject.put("total", accountPage.getTotal());
        return RestBean.success(jsonObject);
    }

    @GetMapping("/detail")
    public RestBean<JSONObject> detail(int id) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("details", accountService.findUserDetailsByUserId(id));
        jsonObject.put("privacy", accountPrivacyService.getAccountPrivacy(id));
        return RestBean.success(jsonObject);
    }

    @PostMapping("/save-user")
    public RestBean<Void> saveUser(@RequestBody JSONObject vo,
                                   @RequestAttribute(Const.ATTR_USER_ID) int uid) {
        System.out.println("vo的值为: " + vo);
        int id = vo.getInteger("id");
        if (uid == id) {
            return RestBean.failure(400, "不能修改自己的信息");
        }
        // 保存账户基本信息
        Account account = accountService.findUserDetailsByUserId(id);
        Account save = vo.toJavaObject(Account.class);
        BeanUtils.copyProperties(save, account, "password", "registerDate");
        accountService.saveOrUpdate(account);

        // 保存账户详情（注意：应该保存 details 对象，而非 saveDetails）
        AccountDetails details = accountDetailsService.getById(id);
        AccountDetails saveDetails = vo.getJSONObject("details").toJavaObject(AccountDetails.class);
        BeanUtils.copyProperties(saveDetails, details);
        accountDetailsService.saveOrUpdate(details);  // 修复：保存 details 而非 saveDetails

        // 保存隐私设置（注意：应该保存 privacy 对象，而非 savePrivacy）
        AccountPrivacy privacy = accountPrivacyService.getAccountPrivacy(id);
        AccountPrivacy savePrivacy = vo.getJSONObject("privacy").toJavaObject(AccountPrivacy.class);
        BeanUtils.copyProperties(savePrivacy, privacy);
        accountPrivacyService.saveOrUpdate(privacy);  // 修复：保存 privacy 而非 savePrivacy

        return RestBean.success();
    }

    @PostMapping("/change-password")
    public RestBean<Void> changePassword(@RequestBody JSONObject vo) {
        System.out.println(vo.toJSONString());
        accountService.modifyPassword(vo.getInteger("id"), vo.getString("password"));
        return RestBean.success();
    }
}
