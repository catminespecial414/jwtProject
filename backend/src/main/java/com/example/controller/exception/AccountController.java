package com.example.controller.exception;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.dto.Account;
import com.example.entity.dto.AccountDetails;
import com.example.entity.dto.AccountPrivacy;
import com.example.entity.vo.request.*;
import com.example.entity.vo.response.AccountPrivacyVO;
import com.example.entity.vo.response.AccountVO;
import com.example.entity.vo.response.UserDetailsResponsesVO;
import com.example.service.AccountDetailsService;
import com.example.service.AccountPrivacyService;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.function.Supplier;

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

    @Resource
    AccountPrivacyService accountPrivacyService;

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

    //TODO:
    @PostMapping("/save-privacy")
    public RestBean<String> savePrivacy(@RequestAttribute(Const.ATTR_USER_ID) int id,
                                        @RequestBody @Valid PrivacySettingVO vo) {
        accountPrivacyService.setPrivacy(id, vo);
        return RestBean.success();
    }

    @GetMapping("privacy")
    public RestBean<AccountPrivacyVO> privacy(@RequestAttribute(Const.ATTR_USER_ID) int id){
        return RestBean.success(accountPrivacyService.getAccountPrivacy(id).asViewObject(AccountPrivacyVO.class));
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
        return this.messageHandle(() -> accountService.modifyEmail(id, emailModifyVO));
    }

    @PostMapping("/change-password")
    public RestBean<Void> changePassword(@RequestAttribute(Const.ATTR_USER_ID) int id,
                                         @RequestBody @Valid ChangePasswordVO changePasswordVO) {
        return messageHandle(() -> accountService.changePassword(id, changePasswordVO));
    }
    private RestBean<Void> messageHandle(Supplier<String> action){
        String message = action.get();
        return message == null ? RestBean.success() : RestBean.failure(400, message);
    }
}
