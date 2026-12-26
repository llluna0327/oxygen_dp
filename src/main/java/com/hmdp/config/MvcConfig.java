package com.hmdp.config;

import com.hmdp.utils.LoginInterceptor;
import com.hmdp.utils.RefreshTokenInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class MvcConfig implements WebMvcConfigurer {
    private final StringRedisTemplate stringRedisTemplate;

    public MvcConfig(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public  void addInterceptors(InterceptorRegistry registry) {
            //拦截所有请求，刷新token
            registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate)).addPathPatterns("/**").order(0);

            //校验登录状态
            registry.addInterceptor(new LoginInterceptor())
                    .addPathPatterns("/**")
                    .excludePathPatterns(
                        "/user/login",
                        "/user/code",
                        "/shop/{id:[0-9]+}",
                        "/shop/of/type",
                        "/shop/of/name",
                        "/shop-type/list",
                        "/voucher/list/*",
                        "/blog/hot",
                        "/error"
        )
                .order(1);
    }
}
