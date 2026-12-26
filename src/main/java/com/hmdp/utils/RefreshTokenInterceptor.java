package com.hmdp.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.hmdp.dto.UserDTO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.hmdp.utils.RedisConstants.LOGIN_USER_KEY;
import static com.hmdp.utils.RedisConstants.LOGIN_USER_TTL;

public class RefreshTokenInterceptor implements HandlerInterceptor {
    private final StringRedisTemplate stringRedisTemplate;

    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //请求头获取token
        String token = request.getHeader("authorization");

        //没有token放行
        if(StrUtil.isBlank(token)){return true;}

        //拼接redis key
        String key=LOGIN_USER_KEY + token;

        //k获取hash中的全部字段
        Map<Object,Object>userMap=stringRedisTemplate.opsForHash().entries(key);

        //token不存在/过期。放行
        if(userMap.isEmpty()){return true;}

        //map转dto
        UserDTO userDTO= BeanUtil.fillBeanWithMap(userMap, new UserDTO(),false);

        //刷新token有效期
        Boolean refreshed=stringRedisTemplate.expire(
                key,LOGIN_USER_TTL, TimeUnit.MINUTES
        );

        if(Boolean.TRUE.equals(refreshed)){
            UserHolder.saveUser(userDTO);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //清理线程中的用户信息
        UserHolder.removeUser();
    }

}
