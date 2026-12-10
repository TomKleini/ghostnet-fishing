package de.ghostnet.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import de.ghostnet.form.NetzMeldenForm;
import de.ghostnet.form.PersonForm;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.service.GeisternetzService;
import de.ghostnet.service.GeschaeftsregelException;
import jakarta.servlet.http.HttpServletRequest;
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

    @GetMapping("/netze/{id}/bergen")
    public String bergenFormular(@PathVariable Long id, Model model) {
        model.addAttribute("form", new PersonForm());
        return aktionsseite("bergen", id, model);
    }

    @PostMapping("/netze/{id}/bergen")
    public String bergen(@PathVariable Long id, @Valid @ModelAttribute("form") PersonForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return aktionsseite("bergen", id, model);
        }
        try {
            geisternetzService.bergungUebernehmen(id, form.getName(), form.getTelefonnummer());
        } catch (GeschaeftsregelException e) {
            model.addAttribute("fehler", e.getMessage());
            return aktionsseite("bergen", id, model);
        }
        redirectAttributes.addFlashAttribute("erfolg",
                "Die Bergung von Netz Nr. " + id + " ist eingetragen. Danke für deinen Einsatz!");
        return "redirect:/";
    }

    @GetMapping("/netze/{id}/geborgen")
    public String geborgenFormular(@PathVariable Long id, Model model) {
        return aktionsseite("geborgen", id, model);
    }

    @PostMapping("/netze/{id}/geborgen")
    public String geborgen(@PathVariable Long id, @RequestParam String telefonnummer, Model model,
            RedirectAttributes redirectAttributes) {
        if (telefonnummer.isBlank()) {
            model.addAttribute("fehler", "Bitte die Telefonnummer angeben.");
            return aktionsseite("geborgen", id, model);
        }
        try {
            geisternetzService.alsGeborgenMelden(id, telefonnummer);
        } catch (GeschaeftsregelException e) {
            model.addAttribute("fehler", e.getMessage());
            return aktionsseite("geborgen", id, model);
        }
        redirectAttributes.addFlashAttribute("erfolg", "Netz Nr. " + id + " ist als geborgen gemeldet.");
        return "redirect:/";
    }

    @GetMapping("/netze/{id}/verschollen")
    public String verschollenFormular(@PathVariable Long id, Model model) {
        model.addAttribute("form", new PersonForm());
        return aktionsseite("verschollen", id, model);
    }

    @PostMapping("/netze/{id}/verschollen")
    public String verschollen(@PathVariable Long id, @Valid @ModelAttribute("form") PersonForm form,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return aktionsseite("verschollen", id, model);
        }
        try {
            geisternetzService.alsVerschollenMelden(id, form.getName(), form.getTelefonnummer());
        } catch (GeschaeftsregelException e) {
            model.addAttribute("fehler", e.getMessage());
            return aktionsseite("verschollen", id, model);
        }
        redirectAttributes.addFlashAttribute("erfolg", "Netz Nr. " + id + " ist als verschollen gemeldet.");
        return "redirect:/";
    }

    @ExceptionHandler(GeschaeftsregelException.class)
    public String regelverstoss(GeschaeftsregelException e, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("fehler", e.getMessage());
        return "redirect:/";
    }

    private String aktionsseite(String seite, Long id, Model model) {
        model.addAttribute("netz", geisternetzService.findeNetz(id));
        return seite;
    }
}
