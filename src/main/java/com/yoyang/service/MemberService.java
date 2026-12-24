package com.yoyang.service;

import com.yoyang.dto.SignupForm;
import com.yoyang.entity.Member;
import com.yoyang.repository.MemberRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class MemberService implements UserDetailsService {
    public static final List<String> memberTypes = List.of("직원", "요양보호사", "고객", "기관관계자");
    public static final List<String> genders = List.of("남자", "여자", "젠더", "밝히지 않음");

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, String> register(SignupForm form) {
        // 화면 순서대로 오류를 담아 첫 오류 항목으로 초점을 옮길 수 있게 한다.
        Map<String, String> errors = new LinkedHashMap<>();
        if (form.name().isEmpty() || form.name().length() > 255) {
            errors.put("name", "이름을 255자 이내로 입력해 주세요.");
        }
        if (!memberTypes.contains(form.memberType())) {
            errors.put("memberType", "회원구분을 선택해 주세요.");
        }

// add to register() validation
        if (form.username().length() < 4 || form.username().length() > 50) {
            errors.put("username", "아이디를 4~50자로 입력해 주세요.");
        }
//        else if (memberRepository.existsByUsername(form.username())) {
//            errors.put("username", "이미 사용 중인 아이디입니다.");
//        }
     else if (memberRepository.existsById(form.username())) {
        errors.put("username", "이미 사용 중인 아이디입니다.");
    }

        if (form.password().length() < 8) {
            errors.put("password", "비밀번호는 8자 이상이어야 합니다.");
        }

        // 요양보호사만 나이가 필수이며, 입력된 나이는 회원구분과 관계없이 검증한다.
        Integer age = null;
        if (!form.age().isEmpty()) {
            try {
                age = Integer.valueOf(form.age());
                if (age < 0) {
                    errors.put("age", "나이는 0 이상의 정수로 입력해 주세요.");
                }
            } catch (NumberFormatException ex) {
                errors.put("age", "나이는 0 이상의 정수로 입력해 주세요.");
            }
        } else if (form.memberType().equals("요양보호사")) {
            errors.put("age", "요양보호사로 가입하려면 나이를 입력해 주세요.");
        }

        if (!genders.contains(form.gender())) {
            errors.put("gender", "성별을 선택해 주세요.");
        }
        if (!form.email().isEmpty() && (form.email().length() > 255 ||
                !form.email().matches("[^\\s@]+@[^\\s@]+"))) {
            errors.put("email", "이메일 주소를 확인해 주세요.");
        }
        if (!form.mobile().matches("[+0-9() -]{3,32}") || !form.mobile().matches(".*[0-9].*")) {
            errors.put("mobile", "휴대전화 번호를 확인해 주세요.");
        }
        if (form.address().length() > 255) {
            errors.put("address", "주소는 255자 이내로 입력해 주세요.");
        }


        if (errors.isEmpty()) {
            memberRepository.save(new Member(
                    form.username(), passwordEncoder.encode(form.password()),
                    form.name(), form.memberType(), age, form.gender(),
                    form.email().isEmpty() ? null : form.email(),
                    form.mobile(),
                    form.address().isEmpty() ? null : form.address()));
        }

        return errors;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
     var member=memberRepository.findById(username)
             .orElseThrow(()-> new UsernameNotFoundException(
                     String.format("%s is not existed",username)
             ));

     return Member.of(member);
    }

//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        return memberRepository.findByUsername(username)
//                .orElseThrow(() -> new UsernameNotFoundException(username + " is not existed"));
//    }
}
