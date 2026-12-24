package com.yoyang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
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
                                                   PersistentTokenRepository tokenRepository) throws Exception {

         http.rememberMe(
             configurer->configurer.tokenRepository(tokenRepository));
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
                                .requestMatchers(toH2Console()).permitAll()
                                .requestMatchers("/manager/**").hasRole("MANAGER")
                                .anyRequest().authenticated());

//         http.httpBasic(
//             //    Customizer.withDefaults()
//                 //change to realm information
//                 configuerer->configuerer.realmName("Human Resource Department")
//         );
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
//                http.rememberMe(
//                        Customizer.withDefaults()
//                );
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
