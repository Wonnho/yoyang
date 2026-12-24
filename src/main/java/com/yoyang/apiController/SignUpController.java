package com.yoyang.apiController;

import com.yoyang.service.MemberService;
import com.yoyang.dto.SignupForm;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SignUpController {
    private final MemberService memberService;


    public SignUpController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/signup")
    public ModelAndView show() {
        return page(new SignupForm("", "", "", "", "", "", "","",""));
    }

    @PostMapping("/signup")
    public ModelAndView register(@ModelAttribute SignupForm form, RedirectAttributes redirect) {
        ModelAndView view = page(form);
        try {
            Map<String, String> errors = memberService.register(form);
            if (!errors.isEmpty()) {
                errors.forEach((field, message) -> view.addObject(field + "Error", message));
                view.addObject("firstError", errors.keySet().iterator().next());
                view.setStatus(HttpStatus.BAD_REQUEST);
                return view;
            }
        } catch (DataAccessException ex) {
            view.addObject("storageError", true);
            view.setStatus(HttpStatus.SERVICE_UNAVAILABLE);
            return view;
        }

        // 저장 후 GET으로 이동해 새로고침으로 가입 요청이 반복되는 것을 막는다.
        redirect.addFlashAttribute("registered", true);
        return new ModelAndView("redirect:/signup");
    }

    private ModelAndView page(SignupForm form) {
        ModelAndView view = new ModelAndView("signup", "form", form);
        // 검증에 실패해도 제출한 라디오 항목이 다시 선택되도록 표시 상태를 함께 전달한다.
        view.addObject("memberTypes", options(MemberService.memberTypes, form.memberType()));
        view.addObject("genders", options(MemberService.genders, form.gender()));
        view.addObject("needsAge", form.memberType().equals("요양보호사"));
        return view;
    }

    public record Option(String label, boolean selected) {}

    private List<Option> options(List<String> choices, String selected) {
        return choices.stream()
                .map(label -> new Option(label, label.equals(selected)))
                .toList();
    }
}
