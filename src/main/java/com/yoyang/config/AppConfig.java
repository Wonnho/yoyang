package com.yoyang.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

import javax.sql.DataSource;

@Configuration
public class AppConfig {

//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
//    }

//    @Bean
//    public UserDetailsService userDetailsService(){
//      var inMemoryUserDetailsManager = new InMemoryUserDetailsManager();
//
//      inMemoryUserDetailsManager.createUser(
//              //register a User
//              User.withDefaultPasswordEncoder()
//                      .username("dream")
//                      .password("yoyang")
//                      .roles("MANAGER")
//                      .build()
//      );
@Bean
        public UserDetailsService userDetailsService(
                PasswordEncoder passwordEncoder) {

            var inMemoryUserDetailsManager =
                    new InMemoryUserDetailsManager();

            inMemoryUserDetailsManager.createUser(
                    User.builder()
                            .username("dream")
                            .password(passwordEncoder.encode("yoyang"))
                            .roles("MANAGER")
                            .build()
            );
            return inMemoryUserDetailsManager;
    }

    @Bean
    public PersistentTokenRepository persistentTokenRepository(DataSource dataSource) {
       var jdbcTokenRepository= new JdbcTokenRepositoryImpl();
       jdbcTokenRepository.setDataSource(dataSource);
//       jdbcTokenRepository.setCreateTableOnStartup(true);
       return jdbcTokenRepository;
    }
}
