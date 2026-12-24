package com.yoyang.apiController;

import java.util.Optional;

import com.yoyang.repository.CarerRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

@RestController
@RequestMapping("/api")
public class yoController {

    private final Optional<CarerRepository> carerRepository;

    public yoController(Optional<CarerRepository> carerRepository) {
        this.carerRepository = carerRepository;
    }

    @GetMapping("/greetings")
    public ModelAndView getGreeting(@AuthenticationPrincipal UserDetails user) {
        return new ModelAndView("greetings","username", user.getUsername());
    }

    @GetMapping("/createCarer")
    public ModelAndView showCarerForm() {
        return new ModelAndView("registerCarer");
    }

}
