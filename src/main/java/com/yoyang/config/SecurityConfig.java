package com.yoyang.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

import static org.springframework.boot.security.autoconfigure.web.servlet.PathRequest.toH2Console;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   PersistentTokenRepository tokenRepository,
                                                   @Qualifier("userDetailsService") UserDetailsService loginUsers
                                                 ) throws Exception {

         // login with username and password
         http.userDetailsService(loginUsers);

         // automatic login with the remember-me cookie
         http.rememberMe(
             configurer->configurer
                     .userDetailsService(loginUsers)
                     .tokenRepository(tokenRepository));



         http.authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers("/login",
                                        "/login/processing",
                                        "/signup",
                                        "/vendor/**",
                                        "/favicon.ico",
                                        "/", "/about", "/caregivers", "/services", "/long-term-care", "/directions",
                                        "/images/**", "/css/**"
                                         ).permitAll()
//                                .requestMatchers(toH2Console()).permitAll()
                                .requestMatchers("/manager/**").hasRole("MANAGER")
                                .anyRequest().authenticated());


        http.httpBasic(AbstractHttpConfigurer::disable);

        // 이전 요청 주소와 관계없이 로그인 성공 시 홈으로 이동한다.
                http.formLogin(
                        f -> f
                                .loginPage("/login")
                                .loginProcessingUrl("/login/processing")   // matches your mustache form action
                                .defaultSuccessUrl("/api/greetings", true)     //Home      // true = ignore the saved request
                                .failureUrl("/login?error")
                                .permitAll()
                )
                                .logout(logout -> logout
                                        .logoutSuccessUrl("/login")
                              );
//
        http.csrf(
                        AbstractHttpConfigurer::disable
                );

        return  http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
