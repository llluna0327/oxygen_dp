package com.hmdp.utils;

import com.hmdp.dto.UserDTO;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler)throws Exception{
        //获取已有session，不存在时创建
        HttpSession session=request.getSession(false);

        //获取登录用户
        UserDTO user=session == null ? null:(UserDTO)session.getAttribute("user");

        //没登陆返回401，拦截请求
        if(user==null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        //保存用户到threadlocal
        UserHolder.saveUser(user);

        return true;

    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex)throws Exception{
        UserHolder.removeUser();
    }
}
