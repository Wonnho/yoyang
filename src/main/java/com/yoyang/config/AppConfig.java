package com.yoyang.config;

import com.yoyang.service.MemberService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.authentication.rememberme.InMemoryTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

import javax.sql.DataSource;

@Configuration
public class AppConfig {

//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
//    }

    @Bean
    public UserDetailsService userDetailsService(MemberService memberService, PasswordEncoder passwordEncoder){
      var inMemoryUserDetailsManager = new InMemoryUserDetailsManager();

      inMemoryUserDetailsManager.createUser(
              //register a User
              User.withUsername("dream")
                      .password(passwordEncoder.encode("yoyang2026"))
                      .roles("MANAGER")
                      .build()
      );

      // dream logs in from here; every other username is looked up in the member table
      return username -> inMemoryUserDetailsManager.userExists(username)
              ? inMemoryUserDetailsManager.loadUserByUsername(username)
              : memberService.loadUserByUsername(username);
    }

    @Bean
    public PersistentTokenRepository persistentTokenRepository() {

        return new InMemoryTokenRepositoryImpl();
    }
}
