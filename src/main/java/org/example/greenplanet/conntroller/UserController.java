package org.example.greenplanet.conntroller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.greenplanet.entity.Adoption;
import org.example.greenplanet.entity.GrowthUpdate;
import org.example.greenplanet.entity.User;
import org.example.greenplanet.repository.AdoptionRepository;
import org.example.greenplanet.repository.GrowthUpdateRepository;
import org.example.greenplanet.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class UserController {

    private final AdoptionRepository adoptionRepository;
    private final GrowthUpdateRepository growthUpdateRepository;
    private final UserRepository userRepository;

    public UserController(AdoptionRepository adoptionRepository,
                          GrowthUpdateRepository growthUpdateRepository,
                          UserRepository userRepository) {
        this.adoptionRepository = adoptionRepository;
        this.growthUpdateRepository = growthUpdateRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/dashboard")
    public String dashboard(HttpSession session,
                            HttpServletRequest request,
                            Model model) {

        User user = getLoggedInUser(session, request);

        if (user == null) {
            return "redirect:/login";
        }

        List<Adoption> adoptions = adoptionRepository.findByUser(user);

        long adoptionCount = adoptions.size();

        long growthCount = 0;

        for (Adoption adoption : adoptions) {
            growthCount += growthUpdateRepository.findByAdoptionOrderByUpdateDateDesc(adoption).size();
        }

        model.addAttribute("user", user);
        model.addAttribute("adoptions", adoptions);
        model.addAttribute("adoptionCount", adoptionCount);
        model.addAttribute("growthCount", growthCount);

        return "user-dashboard";
    }

    @GetMapping("/user/my-plants")
    public String myPlants(HttpSession session,
                           HttpServletRequest request,
                           Model model) {

        User user = getLoggedInUser(session, request);

        if (user == null) {
            return "redirect:/login";
        }

        List<Adoption> adoptions = adoptionRepository.findByUser(user);

        model.addAttribute("user", user);
        model.addAttribute("adoptions", adoptions);

        return "my-plants";
    }

    @GetMapping("/user/growth/{id}")
    public String growth(@PathVariable Long id,
                         HttpSession session,
                         HttpServletRequest request,
                         Model model) {

        User user = getLoggedInUser(session, request);

        if (user == null) {
            return "redirect:/login";
        }

        Adoption adoption = adoptionRepository.findById(id).orElse(null);

        if (adoption == null ||
                !adoption.getUser().getId().equals(user.getId())) {
            return "redirect:/user/my-plants";
        }

        List<GrowthUpdate> growthUpdates =
                growthUpdateRepository.findByAdoptionOrderByUpdateDateDesc(adoption);

        model.addAttribute("user", user);
        model.addAttribute("adoption", adoption);
        model.addAttribute("growthUpdates", growthUpdates);

        return "growth";
    }
    @GetMapping("/user/certificate/{id}")
    public String certificate(@PathVariable Long id,
                              HttpSession session,
                              HttpServletRequest request,
                              Model model) {

        User user = getLoggedInUser(session, request);

        if (user == null) {
            return "redirect:/login";
        }

        Adoption adoption = adoptionRepository.findById(id).orElse(null);

        if (adoption == null ||
                !adoption.getUser().getId().equals(user.getId())) {
            return "redirect:/user/my-plants";
        }

        model.addAttribute("user", user);
        model.addAttribute("adoption", adoption);

        return "certificate";
    }
    @GetMapping("/logout")
    public String logout(HttpSession session,
                         HttpServletResponse response) {

        session.invalidate();

        Cookie cookie = new Cookie("userId", null);
        cookie.setMaxAge(0);
        cookie.setPath("/");

        response.addCookie(cookie);

        return "redirect:/";
    }

    private User getLoggedInUser(HttpSession session,
                                 HttpServletRequest request) {

        User user = (User) session.getAttribute("user");

        if (user != null) {
            return user;
        }

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {

            for (Cookie cookie : cookies) {

                if ("userId".equals(cookie.getName())) {

                    try {

                        Long userId = Long.parseLong(cookie.getValue());

                        user = userRepository.findById(userId).orElse(null);

                        if (user != null) {
                            session.setAttribute("user", user);
                            return user;
                        }

                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        return null;
    }
}