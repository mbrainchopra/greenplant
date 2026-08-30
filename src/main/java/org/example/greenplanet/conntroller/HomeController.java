package org.example.greenplanet.conntroller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.greenplanet.entity.User;
import org.example.greenplanet.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    private final UserRepository userRepository;

    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null && user.getPassword().equals(password)) {

            session.setAttribute("user", user);

            Cookie cookie = new Cookie(
                    "userId",
                    String.valueOf(user.getId())
            );

            cookie.setMaxAge(60 * 60 * 24 * 30);
            cookie.setPath("/");

            response.addCookie(cookie);

            if ("ADMIN".equals(user.getRole())) {
                return "redirect:/admin/dashboard";
            }

            return "redirect:/user/dashboard";
        }

        redirectAttributes.addFlashAttribute(
                "error",
                "Invalid email or password"
        );

        return "redirect:/login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String mobile,
            RedirectAttributes redirectAttributes) {

        if (userRepository.findByEmail(email).isPresent()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Email already registered"
            );

            return "redirect:/register";
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setMobile(mobile);
        user.setRole("USER");

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success",
                "Registration successful. Please login."
        );

        return "redirect:/login";
    }
}