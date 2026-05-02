package com.lzwq.offers_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

/**
 * Spring Security配置类
 * 用于配置接口的安全访问规则
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 关闭所有安全保护
            .csrf().disable()
            .authorizeRequests()
                // 允许所有请求匿名访问
                .anyRequest().permitAll()
            .and()
            // 禁用表单登录和HTTP Basic认证
            .formLogin().disable()
            .httpBasic().disable();
    }
}