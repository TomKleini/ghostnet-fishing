package de.ghostnet.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import de.ghostnet.form.NetzMeldenForm;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.repository.GeisternetzRepository;
import de.ghostnet.service.GeisternetzService;

@Component
public class TestdatenLoader implements CommandLineRunner {

    private final GeisternetzRepository geisternetzRepository;
    private final GeisternetzService geisternetzService;

    public TestdatenLoader(GeisternetzRepository geisternetzRepository, GeisternetzService geisternetzService) {
        this.geisternetzRepository = geisternetzRepository;
        this.geisternetzService = geisternetzService;
    }

    @Override
    public void run(String... args) {
        if (geisternetzRepository.count() > 0) {
            return;
        }
        melde(54.1000, 8.2000, 80, "Jan Meyer", "0171 2223334");
        melde(53.9500, 8.1000, 120, null, null);
        Geisternetz netz = melde(54.5000, 10.6000, 35, "Lena Schulz", "0152 9998887");
        geisternetzService.bergungUebernehmen(netz.getId(), "Maria Weber", "0151 4445556");
        melde(55.0200, 7.8500, 300, null, null);
    }

    private Geisternetz melde(double breitengrad, double laengengrad, double groesse, String name, String telefonnummer) {
        NetzMeldenForm form = new NetzMeldenForm();
        form.setBreitengrad(breitengrad);
        form.setLaengengrad(laengengrad);
        form.setGeschaetzteGroesse(groesse);
        form.setAnonym(name == null);
        form.setName(name);
        form.setTelefonnummer(telefonnummer);
        return geisternetzService.melden(form);
    }
}
