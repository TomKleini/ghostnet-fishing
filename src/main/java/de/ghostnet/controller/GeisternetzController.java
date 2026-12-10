package de.ghostnet.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import de.ghostnet.service.GeisternetzService;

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
}
