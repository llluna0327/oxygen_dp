package com.hmdp.config;

import com.hmdp.utils.LoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Override
    public  void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                //默认所有请求都要拦截查看
                .addPathPatterns("/**")
                //不用拦截的接口名单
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
                );
    }
}
