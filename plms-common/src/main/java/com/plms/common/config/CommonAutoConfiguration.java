package com.plms.common.config;

import com.plms.common.security.JwtAuthenticationFilter;
import com.plms.common.security.JwtService;
import com.plms.common.security.SecurityProperties;
import com.plms.common.web.CorrelationIdFilter;
import com.plms.common.web.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

/** Registers shared security machinery, correlation filter and error handling for every service. */
@AutoConfiguration
@EnableConfigurationProperties(SecurityProperties.class)
public class CommonAutoConfiguration {

    @Bean
    public JwtService jwtService(SecurityProperties props) {
        return new JwtService(props);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtService jwtService) {
        return new JwtAuthenticationFilter(jwtService);
    }

    /** Keep the JWT filter out of the plain servlet chain; the security chain adds it explicitly. */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }

    @Bean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
