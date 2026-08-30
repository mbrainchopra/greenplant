package org.example.greenplanet.conntroller;

import jakarta.servlet.http.HttpSession;
import org.example.greenplanet.entity.Adoption;
import org.example.greenplanet.entity.GrowthUpdate;
import org.example.greenplanet.entity.User;
import org.example.greenplanet.repository.AdoptionRepository;
import org.example.greenplanet.repository.GrowthUpdateRepository;
import org.example.greenplanet.service.FileUploadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class AdminGrowthController {

    private final AdoptionRepository adoptionRepository;
    private final GrowthUpdateRepository growthUpdateRepository;
    private final FileUploadService fileUploadService;

    public AdminGrowthController(
            AdoptionRepository adoptionRepository,
            GrowthUpdateRepository growthUpdateRepository,
            FileUploadService fileUploadService) {

        this.adoptionRepository = adoptionRepository;
        this.growthUpdateRepository = growthUpdateRepository;
        this.fileUploadService = fileUploadService;
    }

    private boolean isAdmin(HttpSession session) {

        User user = (User) session.getAttribute("user");

        return user != null && "ADMIN".equals(user.getRole());
    }

    @GetMapping("/admin/growth")
    public String growthUpdates(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<Adoption> adoptions =
                adoptionRepository.findAll();

        model.addAttribute(
                "adoptions",
                adoptions
        );

        return "admin-growth";
    }

    @GetMapping("/admin/growth/add/{id}")
    public String addGrowth(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Adoption adoption =
                adoptionRepository
                        .findById(id)
                        .orElse(null);

        if (adoption == null) {
            return "redirect:/admin/growth";
        }

        GrowthUpdate growthUpdate =
                new GrowthUpdate();

        growthUpdate.setAdoption(adoption);
        growthUpdate.setUpdateDate(
                LocalDate.now()
        );

        model.addAttribute(
                "adoption",
                adoption
        );

        model.addAttribute(
                "growthUpdate",
                growthUpdate
        );

        return "admin-growth-form";
    }

    @PostMapping("/admin/growth/save")
    public String saveGrowth(
            @ModelAttribute GrowthUpdate growthUpdate,
            @RequestParam Long adoptionId,
            @RequestParam(
                    name = "growthPhoto",
                    required = false
            ) MultipartFile growthPhoto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Adoption adoption =
                adoptionRepository
                        .findById(adoptionId)
                        .orElse(null);

        if (adoption == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Adoption record not found."
            );

            return "redirect:/admin/growth";
        }

        try {

            growthUpdate.setAdoption(adoption);

            if (growthUpdate.getUpdateDate() == null) {

                growthUpdate.setUpdateDate(
                        LocalDate.now()
                );
            }

            /*
             * Upload growth photo.
             */
            if (growthPhoto != null &&
                    !growthPhoto.isEmpty()) {

                String photoPath =
                        fileUploadService.saveFile(
                                growthPhoto,
                                "growth"
                        );

                growthUpdate.setPhoto(
                        photoPath
                );
            }

            /*
             * Save growth update.
             */
            growthUpdateRepository.save(
                    growthUpdate
            );

            /*
             * Update current plant height.
             */
            if (growthUpdate.getHeight() != null) {

                adoption.getPlant().setHeight(
                        growthUpdate.getHeight()
                );

                adoptionRepository.save(
                        adoption
                );
            }

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Growth update added successfully."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Growth update failed: "
                            + e.getMessage()
            );
        }

        return "redirect:/admin/growth";
    }
}