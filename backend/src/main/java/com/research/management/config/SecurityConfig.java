package com.research.management.config;

import com.research.management.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeHttpRequests(auth -> auth
                .antMatchers("/api/auth/login").permitAll()
                .antMatchers("/api/approvals/pending").hasAnyRole("COLLEGE_ADMIN", "SCHOOL_ADMIN")
                .antMatchers("/api/approvals/history").authenticated()
                .antMatchers("/api/approvals/batch").hasAnyRole("COLLEGE_ADMIN", "SCHOOL_ADMIN")
                .antMatchers(HttpMethod.POST, "/api/approvals").hasAnyRole("COLLEGE_ADMIN", "SCHOOL_ADMIN")
                .antMatchers("/api/expenses/pending-college").hasRole("COLLEGE_ADMIN")
                .antMatchers("/api/expenses/*/college-audit").hasRole("COLLEGE_ADMIN")
                .antMatchers("/api/expenses/pending-finance").hasRole("FINANCE")
                .antMatchers("/api/expenses/*/finance-audit").hasRole("FINANCE")
                .antMatchers("/api/expenses/*/withdraw").hasRole("RESEARCHER")
                .antMatchers("/api/expenses/*/pay").hasRole("FINANCE")
                .antMatchers("/api/settlements/**").hasRole("FINANCE")
                .antMatchers("/api/files/upload").authenticated()
                .antMatchers("/uploads/**").permitAll()
                .antMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
