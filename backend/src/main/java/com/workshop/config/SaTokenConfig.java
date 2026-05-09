package com.workshop.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置类
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 指定拦截路由
            SaRouter.match("/**")
                    // 排除公开路径
                    .notMatch("/api/auth/**")
                    .notMatch("/api/public/**")
                    .notMatch("/api/dashboard/**")  // 允许大屏数据公开访问
                    .notMatch("/error")
                    // 校验登录
                    .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**").excludePathPatterns("/api/auth/**", "/api/public/**", "/api/dashboard/**", "/error");
    }
}
