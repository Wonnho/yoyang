package com.yoyang.apiController;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

 @ControllerAdvice  // 헤더의 로그인 상태 전달을 임시 중지한다.
public class HeaderModelAdvice {

    @ModelAttribute("loggedIn")
    public boolean loggedIn(HttpServletRequest request) {

        return request.getUserPrincipal() != null;
    }
}
