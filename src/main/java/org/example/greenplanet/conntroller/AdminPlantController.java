package org.example.greenplanet.conntroller;

import jakarta.servlet.http.HttpSession;
import org.example.greenplanet.entity.Plant;
import org.example.greenplanet.entity.User;
import org.example.greenplanet.repository.PlantRepository;
import org.example.greenplanet.service.FileUploadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/plants")
public class AdminPlantController {

    private final PlantRepository plantRepository;
    private final FileUploadService fileUploadService;

    public AdminPlantController(
            PlantRepository plantRepository,
            FileUploadService fileUploadService) {

        this.plantRepository = plantRepository;
        this.fileUploadService = fileUploadService;
    }

    private boolean isAdmin(HttpSession session) {

        User user = (User) session.getAttribute("user");

        return user != null &&
                "ADMIN".equals(user.getRole());
    }

    @GetMapping
    public String plants(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        List<Plant> plants =
                plantRepository.findAll();

        model.addAttribute(
                "plants",
                plants
        );

        return "admin-plants";
    }

    @GetMapping("/add")
    public String addPlant(
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Plant plant = new Plant();

        plant.setStatus("AVAILABLE");

        model.addAttribute(
                "plant",
                plant
        );

        return "admin-plant-form";
    }

    @GetMapping("/edit/{id}")
    public String editPlant(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        Plant plant =
                plantRepository
                        .findById(id)
                        .orElse(null);

        if (plant == null) {
            return "redirect:/admin/plants";
        }

        model.addAttribute(
                "plant",
                plant
        );

        return "admin-plant-form";
    }

    @PostMapping("/save")
    public String savePlant(
            @ModelAttribute Plant plant,
            @RequestParam(
                    name = "plantImage",
                    required = false
            ) MultipartFile plantImage,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            /*
             * If editing an existing plant,
             * keep the old image when no new image is selected.
             */
            if (plant.getId() != null) {

                Plant existingPlant =
                        plantRepository
                                .findById(plant.getId())
                                .orElse(null);

                if (existingPlant != null &&
                        (plantImage == null ||
                                plantImage.isEmpty())) {

                    plant.setImage(
                            existingPlant.getImage()
                    );
                }
            }

            /*
             * Upload new plant image.
             */
            if (plantImage != null &&
                    !plantImage.isEmpty()) {

                String imagePath =
                        fileUploadService.saveFile(
                                plantImage,
                                "plants"
                        );

                plant.setImage(imagePath);
            }

            /*
             * Default status.
             */
            if (plant.getStatus() == null ||
                    plant.getStatus().isBlank()) {

                plant.setStatus("AVAILABLE");
            }

            plantRepository.save(plant);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Plant saved successfully."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Plant save failed: " +
                            e.getMessage()
            );
        }

        return "redirect:/admin/plants";
    }

    @GetMapping("/delete/{id}")
    public String deletePlant(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        try {

            plantRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Plant deleted successfully."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to delete plant."
            );
        }

        return "redirect:/admin/plants";
    }
}