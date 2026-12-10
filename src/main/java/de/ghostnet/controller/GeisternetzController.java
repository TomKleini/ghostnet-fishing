package de.ghostnet.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import de.ghostnet.form.NetzMeldenForm;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.service.GeisternetzService;
import jakarta.validation.Valid;

@Controller
public class GeisternetzController {

    private final GeisternetzService geisternetzService;

    public GeisternetzController(GeisternetzService geisternetzService) {
        this.geisternetzService = geisternetzService;
    }

    @GetMapping("/")
    public String uebersicht(Model model) {
        model.addAttribute("netze", geisternetzService.findeOffeneNetze());
        return "uebersicht";
    }

    @GetMapping("/netze/neu")
    public String meldenFormular(Model model) {
        model.addAttribute("form", new NetzMeldenForm());
        return "melden";
    }

    @PostMapping("/netze/neu")
    public String melden(@Valid @ModelAttribute("form") NetzMeldenForm form, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "melden";
        }
        Geisternetz netz = geisternetzService.melden(form);
        redirectAttributes.addFlashAttribute("erfolg",
                "Danke! Das Geisternetz wurde unter Nr. " + netz.getId() + " gemeldet.");
        return "redirect:/";
    }
}
