package com.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.Utils.Const;
import com.example.Utils.FlowUtils;
import com.example.entity.dto.Account;
import com.example.entity.dto.AccountDetails;
import com.example.entity.dto.AccountPrivacy;
import com.example.entity.vo.request.*;
import com.example.mapper.AccountDetailsMapper;
import com.example.mapper.AccountMapper;
import com.example.mapper.AccountPrivacyMapper;
import com.example.service.AccountService;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {
    @Resource
    FlowUtils flowUtils;
    @Resource
    AmqpTemplate amqpTemplate;
    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Resource
    PasswordEncoder passwordEncoder;

    @Resource
    AccountDetailsMapper accountDetailsMapper;

    @Resource
    AccountPrivacyMapper accountPrivacyMapper;

    public Account findAccountByUsernameOrEmail(String usernameOrEmail) {
        return this.query()
                .eq("username", usernameOrEmail).or()
                .eq("email", usernameOrEmail)
                .one();
    }

    @Override
    public String registerEmailVerifyCode(String type, String email, String ip) {
        synchronized (ip.intern()) {
            if (this.verifyLimit(ip)) {
                //先检验邮箱是否注册过
                if (!existsAccountByEmail(email) || type.equals("reset")) {
                    sendCodeToEmail(type, email, ip);
                } else {
                    return "the email has been registered";
                }
            } else {
                return "it's too busy to request!";
            }
            //为空正常
            return null;
        }
    }

    @Override
    public String registerEmailAccount(EmailRegisterVO vo) {
        String username = vo.getUsername();
        String email = vo.getEmail();
        if (this.existsAccountByEmail(email) || this.existsAccountByName(username)) return "此邮箱或用户名已被使用过!";
        String code = getCode(email);
        if (code == null) {
            return "请先获取验证码";
        } else if (!code.equals(vo.getCode())) {
            return "验证码错误";
        } else {
            String password = passwordEncoder.encode(vo.getPassword());
            Account account = Account.builder()
                    .email(email)
                    .password(password)
                    .username(username)
                    .role("USER")   //默认USER
                    .avatar(null)
                    .registerDate(new Date())
                    .build();
            if (this.save(account)) {
                stringRedisTemplate.delete(code);
                accountPrivacyMapper.insert(new AccountPrivacy(account.getId()));
                AccountDetails accountDetails = AccountDetails.builder()
                        .id(account.getId())
                        .build();
                accountDetailsMapper.insert(accountDetails);
                return null;        //注册成功
            } else {
                return "内部错误";
            }
        }
    }

    private String getCode(String email) {
        return stringRedisTemplate.opsForValue().get(Const.VERIFY_EMAIL_DATA + email);
    }

    //TODO: 原密码登录未完成
    @Override
    public String resetEmailPassword(EmailResetVO emailResetVO, String state) {
        //验证码模式:
        if (state.equals("1")) {
            String email = emailResetVO.getEmail();
            String verify = this.resetConfirm(new ConformResetVO(email, emailResetVO.getCode(), "", "1"));
            if (verify != null) return verify;
            String password = passwordEncoder.encode(emailResetVO.getPassword());
            boolean update = this.update().eq("email", email).set("password", password).update();
            if (update) {
                stringRedisTemplate.delete(Const.VERIFY_EMAIL_DATA + email);
            }
            return null;
        }
        //密码模式:
        else if (state.equals("0")) {
            return null;
        }
        return "内部错误";
    }

    //TODO: 原密码登录未完成
    @Override
    public String resetConfirm(ConformResetVO vo) {

        //接收验证码
        if (vo.getState().equals("1")) {
            String email = vo.getEmail();
            String code = getCode(email);
            if (code == null) {
                return "请先获取验证码";
            } else if (!code.equals(vo.getCode())) {
                return "验证码错误";
            }
            return null;
        } else if (vo.getState().equals("0")) {
            return null;
        }
        return "内部错误";
    }

    //TODO:
    @Override
    public Account findUserDetailsByUserId(int id) {
        return this.query().eq("id", id).one();
    }

    @Override
    public String modifyEmail(int id, EmailModifyVO emailModifyVO) {
        String email = emailModifyVO.getEmail();
        String code = getCode(email);
        if (code == null) {
            return "请先获取验证码";
        } else if (!code.equals(emailModifyVO.getCode())) {
            return "验证码错误";
        }
        //删除验证码

        Account account = this.findAccountByUsernameOrEmail(email);
        if (account != null && account.getId() != id) {
            return "该邮箱已存在!, 请更换其他邮箱";
        }
        this.update()
                .eq("id", id)
                .set("email", email)
                .update();
        return null;
    }

    @Override
    public String changePassword(int id, ChangePasswordVO vo) {
        System.out.println(vo);
        String password = this.query().eq("id", id).one().getPassword();
        String code = getCode(this.query().eq("id", id).one().getEmail());
        if (code == null) {
            return "请先获取验证码";
        } else if (!code.equals(vo.getCode())) {
            return "验证码错误";
        }
        if (!passwordEncoder.matches(vo.getPrepass(), password)) {
            return "密码出错或内部错误";
        }
        return
                this.update().eq("id", id).set("password", passwordEncoder.encode(vo.getPass())).update() ?
                        "" : "内部错误,操作失败";
    }

    @Override
    public String modifyPassword(int id, String password) {
        boolean update = this.update().eq("id", id).set("password", passwordEncoder.encode(password)).update();
        return update ? "" : "内部错误,操作失败";
    }


    private void sendCodeToEmail(String type, String email, String ip) {
        Random random = new Random();
        int code = random.nextInt(90000) + 10000;
        Map<String, Object> data = Map.of("type", type, "email", email, "code", code);
        amqpTemplate.convertAndSend("emailVerifyQueue", data);
        stringRedisTemplate.opsForValue().set(Const.VERIFY_EMAIL_DATA + email, String.valueOf(code), 1, TimeUnit.MINUTES);
    }

    private boolean existsAccountByName(String username) {
        return this.baseMapper.exists(Wrappers.<Account>query().eq("username", username));
    }

    private boolean existsAccountByEmail(String email) {
        return this.baseMapper.exists(Wrappers.<Account>query().eq("email", email));
    }

    //限制Redis发送时长
    private boolean verifyLimit(String ip) {
        String key = Const.VERIFY_EMAIL_LIMIT + ip;
        //限制1分钟
        return flowUtils.limitOnceLimit(key, 1);
    }

    @Deprecated
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = this.findAccountByUsernameOrEmail(username);
        if (account == null) {
            throw new UsernameNotFoundException(username + " not found");
        }
        return User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .roles(account.getRole())
                .build();
    }
}
