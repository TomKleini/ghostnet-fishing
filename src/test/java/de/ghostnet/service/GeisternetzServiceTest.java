package de.ghostnet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import de.ghostnet.form.NetzMeldenForm;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.NetzStatus;

@SpringBootTest
@Transactional
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class GeisternetzServiceTest {

    @Autowired
    private GeisternetzService service;

    private NetzMeldenForm formular(boolean anonym, String name, String telefonnummer) {
        NetzMeldenForm form = new NetzMeldenForm();
        form.setBreitengrad(54.1);
        form.setLaengengrad(8.2);
        form.setGeschaetzteGroesse(80.0);
        form.setAnonym(anonym);
        form.setName(name);
        form.setTelefonnummer(telefonnummer);
        return form;
    }

    @Test
    void anonymeMeldungHatKeineMeldendePerson() {
        Geisternetz netz = service.melden(formular(true, null, null));

        assertThat(netz.getStatus()).isEqualTo(NetzStatus.GEMELDET);
        assertThat(netz.getMeldendePerson()).isNull();
    }

    @Test
    void personWirdUeberTelefonnummerWiederverwendet() {
        Geisternetz erstesNetz = service.melden(formular(false, "Jan Meyer", "0170 1234567"));
        Geisternetz zweitesNetz = service.melden(formular(false, "Jan Meyer", "0170 1234567"));

        assertThat(zweitesNetz.getMeldendePerson().getId())
                .isEqualTo(erstesNetz.getMeldendePerson().getId());
    }

    @Test
    void bergungUebernehmenSetztPersonUndStatus() {
        Geisternetz netz = service.melden(formular(true, null, null));

        service.bergungUebernehmen(netz.getId(), "Maria Weber", "0151 7654321");

        Geisternetz geaendert = service.findeNetz(netz.getId());
        assertThat(geaendert.getStatus()).isEqualTo(NetzStatus.BERGUNG_BEVORSTEHEND);
        assertThat(geaendert.getBergendePerson().getName()).isEqualTo("Maria Weber");
    }

    @Test
    void zweiteBergendePersonWirdAbgelehnt() {
        Geisternetz netz = service.melden(formular(true, null, null));
        service.bergungUebernehmen(netz.getId(), "Maria Weber", "0151 7654321");

        assertThatThrownBy(() -> service.bergungUebernehmen(netz.getId(), "Tom Klein", "0160 1111111"))
                .isInstanceOf(GeschaeftsregelException.class);
    }

    @Test
    void geborgenNurMitTelefonnummerDerBergendenPerson() {
        Geisternetz netz = service.melden(formular(true, null, null));
        service.bergungUebernehmen(netz.getId(), "Maria Weber", "0151 7654321");

        assertThatThrownBy(() -> service.alsGeborgenMelden(netz.getId(), "0160 1111111"))
                .isInstanceOf(GeschaeftsregelException.class);

        service.alsGeborgenMelden(netz.getId(), "0151 7654321");
        assertThat(service.findeNetz(netz.getId()).getStatus()).isEqualTo(NetzStatus.GEBORGEN);
    }

    @Test
    void verschollenesNetzIstNichtMehrOffen() {
        Geisternetz netz = service.melden(formular(true, null, null));

        service.alsVerschollenMelden(netz.getId(), "Jan Meyer", "0170 1234567");

        assertThat(service.findeNetz(netz.getId()).getStatus()).isEqualTo(NetzStatus.VERSCHOLLEN);
        assertThat(service.findeOffeneNetze()).doesNotContain(netz);
    }
}
