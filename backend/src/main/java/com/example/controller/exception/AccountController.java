package com.example.controller.exception;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.vo.request.AccountVO;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用来给界面提供用户的个人信息
 */
@RestController
@RequestMapping("api/user")
public class AccountController {
    @Resource
    AccountService accountService;

    @GetMapping("/info")
    public RestBean<AccountVO> info(@RequestAttribute(Const.ATTR_USER_ID) int id) {
        Account userDetails = accountService.findUserDetailsByUserId(id);
        System.out.println("userDetails = " + userDetails.asViewObject(AccountVO.class));
        return RestBean.success(userDetails.asViewObject(AccountVO.class));
    }
}
