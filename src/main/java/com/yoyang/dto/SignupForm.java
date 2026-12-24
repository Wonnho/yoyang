package com.yoyang.dto;
//
//public record SignupForm(String name, String memberType, String age, String gender,
//                         String email, String mobile, String address) {
//
//    public SignupForm {
//        name = clean(name);
//        memberType = clean(memberType);
//        age = clean(age);
//        gender = clean(gender);
//        email = clean(email);
//        mobile = clean(mobile);
//        address = clean(address);
//    }
//
//    private static String clean(String value) {
//        return value == null ? "" : value.strip();
//    }
//}

public record SignupForm(String username, String password, String name, String memberType,
                         String age, String gender, String email, String mobile, String address) {
    public SignupForm {
        username = clean(username);
        password = password == null ? "" : password;   // don't strip passwords
        name = clean(name);
        memberType = clean(memberType);
        age = clean(age);
        gender = clean(gender);
        email = clean(email);
        mobile = clean(mobile);
        address = clean(address);
    }
    private static String clean(String v) { return v == null ? "" : v.strip(); }
}