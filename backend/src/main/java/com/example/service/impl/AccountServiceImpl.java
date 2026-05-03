package com.example.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.Utils.Const;
import com.example.Utils.FlowUtils;
import com.example.entity.dto.Account;
import com.example.entity.vo.request.EmailRegisterVO;
import com.example.mapper.AccountMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.service.AccountService;

import java.sql.Wrapper;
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
    public Account findAccountByUsernameOrEmail(String usernameOrEmail){
        return this.query()
                .eq("username", usernameOrEmail).or()
                .eq("email", usernameOrEmail)
                .one();
    }
    @Override
    public String registerEmailVerifyCode(String type, String email, String ip) {
        synchronized (ip.intern()){
            if (this.verifyLimit(ip)) {
                //先检验邮箱是否注册过
                if (!existsAccountByEmail(email)) {
                    Random random = new Random();
                    int code = random.nextInt(90000) + 10000;
                    Map<String, Object> data = Map.of("type", type, "email", email, "code", code);
                    System.out.println(data);
                    amqpTemplate.convertAndSend("emailVerifyQueue", data);
                    stringRedisTemplate.opsForValue().set(Const.VERIFY_EMAIL_DATA + email, String.valueOf(code), 1, TimeUnit.MINUTES);
                }
                else {
                    System.out.println("the email has been registered");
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
        String code = stringRedisTemplate.opsForValue().get(Const.VERIFY_EMAIL_DATA + email);
        if (code == null) {
            return "请先获取验证码";
        }
        else if (!code.equals(vo.getCode())) {
            return "验证码错误";
        }else {
            String password = passwordEncoder.encode(vo.getPassword());
            Account account = Account.builder()
                    .email(email)
                    .password(password)
                    .username(username)
                    .role("USER")   //默认USER
                    .registerDate(new Date())
                    .build();
            if (this.save(account)) {
                stringRedisTemplate.delete(code);
                return null;        //注册成功
            }
            else {
                return "内部错误";
            }
        }
    }

    private boolean existsAccountByName(String username) {
        return this.baseMapper.exists(Wrappers.<Account>query().eq("username", username));
    }

    private boolean existsAccountByEmail(String email) {
        return this.baseMapper.exists(Wrappers.<Account>query().eq("email", email));
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = this.findAccountByUsernameOrEmail(username);
        if (account == null) {
            throw new UsernameNotFoundException(username +  " not found");
        }
        System.out.println(account);
        return User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .roles(account.getRole())
                .build();
    }

    private boolean verifyLimit(String ip){
        String key = Const.VERIFY_EMAIL_LIMIT + ip;
        //限制1分钟
        return flowUtils.limitOnceLimit(key, 1);
    }
}
