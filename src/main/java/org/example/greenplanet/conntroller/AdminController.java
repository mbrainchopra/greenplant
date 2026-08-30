package org.example.greenplanet.conntroller;

import jakarta.servlet.http.HttpSession;
import org.example.greenplanet.entity.Adoption;
import org.example.greenplanet.entity.Plant;
import org.example.greenplanet.entity.User;
import org.example.greenplanet.repository.AdoptionRepository;
import org.example.greenplanet.repository.PlantRepository;
import org.example.greenplanet.repository.UserRepository;
import org.example.greenplanet.service.CertificateService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class AdminController {

    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final AdoptionRepository adoptionRepository;
    private final CertificateService certificateService;

    public AdminController(
            PlantRepository plantRepository,
            UserRepository userRepository,
            AdoptionRepository adoptionRepository,
            CertificateService certificateService) {

        this.plantRepository = plantRepository;
        this.userRepository = userRepository;
        this.adoptionRepository = adoptionRepository;
        this.certificateService = certificateService;
    }

    private boolean isAdmin(HttpSession session) {

        User user = (User) session.getAttribute("user");

        return user != null && "ADMIN".equals(user.getRole());
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<Plant> plants =
                plantRepository.findAll();

        List<User> users =
                userRepository.findAll();

        List<Adoption> adoptions =
                adoptionRepository.findAll();

        long totalPlants =
                plants.size();

        long availablePlants =
                plants.stream()
                        .filter(plant ->
                                "AVAILABLE".equals(
                                        plant.getStatus()))
                        .count();

        long adoptedPlants =
                plants.stream()
                        .filter(plant ->
                                "ADOPTED".equals(
                                        plant.getStatus()))
                        .count();

        long totalUsers =
                users.stream()
                        .filter(user ->
                                "USER".equals(
                                        user.getRole()))
                        .count();

        model.addAttribute(
                "admin",
                session.getAttribute("user"));

        model.addAttribute(
                "totalPlants",
                totalPlants);

        model.addAttribute(
                "availablePlants",
                availablePlants);

        model.addAttribute(
                "adoptedPlants",
                adoptedPlants);

        model.addAttribute(
                "totalUsers",
                totalUsers);

        model.addAttribute(
                "adoptions",
                adoptions);

        return "admin-dashboard";
    }

    @GetMapping("/admin/adoptions")
    public String adoptions(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<Adoption> adoptions =
                adoptionRepository.findAll();

        model.addAttribute(
                "adoptions",
                adoptions);

        return "admin-adoptions";
    }

    @GetMapping("/admin/users")
    public String users(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<User> users =
                userRepository.findAll();

        model.addAttribute(
                "users",
                users);

        return "admin-users";
    }

    @GetMapping("/admin/certificates")
    public String certificates(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<Adoption> adoptions =
                adoptionRepository.findAll();

        model.addAttribute(
                "adoptions",
                adoptions);

        return "admin-certificates";
    }

    @GetMapping("/admin/certificates/generate/{id}")
    public String generateCertificate(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Adoption adoption =
                adoptionRepository
                        .findById(id)
                        .orElse(null);

        if (adoption == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Adoption record not found.");

            return "redirect:/admin/certificates";
        }

        try {

            if (adoption.getCertificateNumber() == null ||
                    adoption.getCertificateNumber().isBlank()) {

                String certificateNumber =
                        String.format(
                                "GP-%d-%05d",
                                LocalDate.now().getYear(),
                                adoption.getId()
                        );

                adoption.setCertificateNumber(
                        certificateNumber);
            }

            if (adoption.getCertificateDate() == null) {

                adoption.setCertificateDate(
                        adoption.getAdoptionDate() != null
                                ? adoption.getAdoptionDate()
                                : LocalDate.now()
                );
            }

            adoptionRepository.save(adoption);

            String certificateFile =
                    certificateService.generateCertificate(
                            adoption);

            adoption.setCertificateFile(
                    certificateFile);

            adoptionRepository.save(adoption);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Certificate generated successfully."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Certificate generation failed: "
                            + e.getMessage()
            );
        }

        return "redirect:/admin/certificates";
    }
}