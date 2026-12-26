package com.hmdp.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.mapper.UserMapper;
import com.hmdp.service.IUserService;
import com.hmdp.utils.RegexUtils;
import com.hmdp.utils.SystemConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.concurrent.TimeUnit;

import static com.hmdp.utils.RedisConstants.LOGIN_CODE_KEY;
import static com.hmdp.utils.RedisConstants.LOGIN_CODE_TTL;

/**
 * <p>
 * 服务实现类
 * 检验手机号正确好发送短信验证码
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @Override
    public Result sendCode(String phone) {
        //校验手机号格式
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机格式错误");
        }

        //使用hutool生成6位随机数字验证码
        String code = RandomUtil.randomNumbers(6);

        //验证码存到redis，时间2分钟
        stringRedisTemplate.opsForValue().set(
                LOGIN_CODE_KEY + phone,
                code,
                LOGIN_CODE_TTL,
                TimeUnit.MINUTES
        );

        //模拟发送短信
        log.debug("发送短信验证码成功，验证码：{}", code);

        //返回成功
        return Result.ok();
    }

    @Override
    public Result login(LoginFormDTO loginFormDTO, HttpSession session) {
        //检验手机号
        String phone=loginFormDTO.getPhone();
        if(RegexUtils.isPhoneInvalid(phone)){
            return Result.fail("格式错误");
        }

       String key=LOGIN_CODE_KEY + phone;String cachecode=stringRedisTemplate.opsForValue().get(key);

        //检验是否匹配
        if(cachecode == null || !cachecode.equals(loginFormDTO.getCode())){
            return Result.fail("验证码错误");
        }

        //根据手机号查用户
        User user=lambdaQuery().eq(User::getPhone,phone).one();

        //用户不存在，自动注册
        if(user==null){
            user = createUserWithPhone(phone);
        }

        //user转为dto，脱敏
        //因为userdto的对象属性和user不一样，自动过滤
        UserDTO userDTO= BeanUtil.copyProperties(user,UserDTO.class);

        //保留session登陆状态
        session.setAttribute("user",userDTO);

        stringRedisTemplate.delete(key);

        return Result.ok();


    }
//手机号注册
    private User createUserWithPhone(String phone) {
        User user=new User();
        user.setPhone(phone);
        // 生成随机昵称
        user.setNickName(SystemConstants.USER_NICK_NAME_PREFIX
                + RandomUtil.randomString(10));
        save(user);
        return user;
    }
}
