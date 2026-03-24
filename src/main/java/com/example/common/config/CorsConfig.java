package com.example.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        final CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("*");// *表示允许所有域名访问
        config.addAllowedHeader("*");//  *表示允许所有header
        config.addAllowedMethod("*");//  *表示允许所有方法
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
