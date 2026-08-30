package org.example.greenplanet.conntroller;

import jakarta.servlet.http.HttpSession;
import org.example.greenplanet.entity.Adoption;
import org.example.greenplanet.entity.Plant;
import org.example.greenplanet.entity.User;
import org.example.greenplanet.repository.AdoptionRepository;
import org.example.greenplanet.repository.PlantRepository;
import org.example.greenplanet.service.CertificateService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class PlantController {

    private final PlantRepository plantRepository;
    private final AdoptionRepository adoptionRepository;
    private final CertificateService certificateService;

    public PlantController(
            PlantRepository plantRepository,
            AdoptionRepository adoptionRepository,
            CertificateService certificateService) {

        this.plantRepository = plantRepository;
        this.adoptionRepository = adoptionRepository;
        this.certificateService = certificateService;
    }

    @GetMapping("/plants")
    public String plants(Model model) {

        List<Plant> plants = plantRepository.findAll();

        model.addAttribute("plants", plants);

        return "plants";
    }

    @GetMapping("/plants/{id}")
    public String plantDetails(
            @PathVariable Long id,
            Model model) {

        Plant plant = plantRepository.findById(id).orElse(null);

        if (plant == null) {
            return "redirect:/plants";
        }

        model.addAttribute("plant", plant);

        return "plant-details";
    }

    @GetMapping("/plants/{id}/adopt")
    public String adoptPlant(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        Plant plant = plantRepository.findById(id).orElse(null);

        if (plant == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Plant not found."
            );

            return "redirect:/plants";
        }

        if ("ADOPTED".equals(plant.getStatus())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "This plant has already been adopted."
            );

            return "redirect:/plants";
        }

        try {

            Adoption adoption = new Adoption();

            adoption.setUser(user);
            adoption.setPlant(plant);
            adoption.setAdoptionDate(LocalDate.now());
            adoption.setStatus("ACTIVE");
            adoption.setAmount(plant.getAdoptionAmount());
            adoption.setCertificateDate(LocalDate.now());

            /*
             * First save the adoption.
             * This generates the adoption ID.
             */
            adoptionRepository.save(adoption);

            /*
             * Generate certificate number
             * using the generated adoption ID.
             */
            String certificateNumber =
                    String.format(
                            "GP-%d-%05d",
                            LocalDate.now().getYear(),
                            adoption.getId()
                    );

            adoption.setCertificateNumber(
                    certificateNumber
            );

            /*
             * Save certificate number before
             * generating the PDF.
             */
            adoptionRepository.save(adoption);

            /*
             * Generate the digital PDF certificate.
             */
            String certificateFile =
                    certificateService.generateCertificate(
                            adoption
                    );

            /*
             * Store generated PDF path in database.
             */
            adoption.setCertificateFile(
                    certificateFile
            );

            adoptionRepository.save(adoption);

            /*
             * Mark the plant as adopted.
             */
            plant.setStatus("ADOPTED");

            plantRepository.save(plant);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Plant adopted successfully! Your digital certificate has been generated."
            );

            return "redirect:/user/my-plants";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Plant adoption failed. Please try again."
            );

            return "redirect:/plants";
        }
    }
}