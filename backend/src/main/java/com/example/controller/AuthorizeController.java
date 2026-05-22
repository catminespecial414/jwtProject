package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.vo.request.ConformResetVO;
import com.example.entity.vo.request.EmailRegisterVO;
import com.example.entity.vo.request.EmailResetVO;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.function.Function;
import java.util.function.Supplier;

@Validated  //添加校验
@RestController
@RequestMapping("/api/auth")
public class AuthorizeController {
    @Resource
    AccountService service;

    @GetMapping("ask-code")
    public RestBean<Void> askCode(@RequestParam("email") @Email String email,
                                  @RequestParam("type") @Pattern(regexp = "register|reset|modify") String type,
                                  HttpServletRequest request){
        return messageHandle(() ->
                service.registerEmailVerifyCode(type, email, request.getRemoteAddr()));
    }
    @PostMapping("register")
    public RestBean<Void> register(@RequestBody @Valid EmailRegisterVO vo){
        return messageHandle(vo, service::registerEmailAccount);
    }

    @PostMapping("reset-confirm")
    public RestBean<Void> resetConfirm(@RequestBody @Valid ConformResetVO vo){
        return  messageHandle(vo, service::resetConfirm);
    }
    //TODO:密码重置方式:
    @PostMapping("reset-password")
    public RestBean<Void> resetPassword(@RequestBody @Valid EmailResetVO vo){
        //先试验验证码方式
        return this.messageHandle(() -> service.resetEmailPassword(vo, "1"));
    }

    private <T> RestBean<Void> messageHandle(T vo, Function<T, String> function){
        return messageHandle(()-> function.apply(vo));
    }

    private RestBean<Void> messageHandle(Supplier<String> action){
        String message = action.get();
        return message == null ? RestBean.success() : RestBean.failure(400, message);
    }
}
