package com.yoyang.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "signup_members")
public class Member {

    // Database Primary Key
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    // Login information
//    @Column(nullable = false, unique = true)
//    private String username;

    @Id
    @Column(length = 50)
    private String username; // login ID = primary key (no Long id, no @GeneratedValue)

    @Column(nullable = false)
    private String password;

    // Member information
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String memberType;

    private Integer age;

    @Column(nullable = false)
    private String gender;

    private String email;

    @Column(nullable = false)
    private String mobile;

    private String address;

    // Authority
    @Column(nullable = false)
    private String role = "ROLE_USER";

    // Account status
    @Column(nullable = false)
    private boolean accountExpired = false;

    @Column(nullable = false)
    private boolean accountLocked = false;

    @Column(nullable = false)
    private boolean credentialExpired = false;

    @Column(nullable = false)
    private boolean enabled = true;

    protected Member() {
    }

    public Member(
            String username,
            String password,
            String name,
            String memberType,
            Integer age,
            String gender,
            String email,
            String mobile,
            String address
    )

    {
        this.username = username;
        this.password = password;
        this.name = name;
        this.memberType = memberType;
        this.age = age;
        this.gender = gender;
        this.email = email;
        this.mobile = mobile;
        this.address = address;
    }

//    public Long getId() {
//        return id;
//    }

    public String getUsername() {
        return username;
    }



    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean isAccountExpired() {
        return accountExpired;
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }

    public boolean isCredentialExpired() {
        return credentialExpired;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public static UserDetails of(Member m) {
        return org.springframework.security.core.userdetails.User
                .withUsername(m.getUsername())
                .password(m.getPassword())
                .authorities(m.getRole())
                .accountExpired(m.isAccountExpired())
                .accountLocked(m.isAccountLocked())
                .credentialsExpired(m.isCredentialExpired())
                .disabled(!m.isEnabled())
                .build();
    }
}