package com.example.controller.exception;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.dto.AccountDetails;
import com.example.entity.vo.request.AccountVO;
import com.example.entity.vo.request.EmailModifyVO;
import com.example.entity.vo.request.UserDetailsOperateVO;
import com.example.entity.vo.response.UserDetailsResponsesVO;
import com.example.service.AccountDetailsService;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * 用来给界面提供用户的个人信息
 */
@RestController
@RequestMapping("api/user")
public class AccountController {
    @Resource
    AccountService accountService;

    @Resource
    AccountDetailsService accountDetailsService;

    @GetMapping("/info")
    public RestBean<AccountVO> info(@RequestAttribute(Const.ATTR_USER_ID) int id) {
        Account userDetails = accountService.findUserDetailsByUserId(id);
        return RestBean.success(userDetails.asViewObject(AccountVO.class));
    }

    @GetMapping("/get-details")
    public RestBean<UserDetailsResponsesVO> getDetails(@RequestAttribute(Const.ATTR_USER_ID) int id) {
        AccountDetails details = Optional.ofNullable(accountDetailsService.findAccountDetailsById(id)).orElse(new AccountDetails());
        return RestBean.success(details.asViewObject(UserDetailsResponsesVO.class));
    }

    @PostMapping("/save-details")
    public RestBean<String> saveDetails(@RequestAttribute(Const.ATTR_USER_ID) int id,
                                        @RequestBody @Valid UserDetailsOperateVO userDetailsOperateVO) {
        return accountDetailsService.saveAccountDetails(id, userDetailsOperateVO) ?
                RestBean.success("保存成功") : RestBean.failure(400, "保存失败,请检查用户名是否被占用!");
    }

    @PostMapping("/modify-email")
    public RestBean<Void> modifyEmail(@RequestAttribute(Const.ATTR_USER_ID) int id,
                                      @RequestBody @Valid EmailModifyVO emailModifyVO) {
        String result = accountService.modifyEmail(id, emailModifyVO);
        return result == null ?
                RestBean.success() : RestBean.failure(400, "保存失败" + result);
    }
}
