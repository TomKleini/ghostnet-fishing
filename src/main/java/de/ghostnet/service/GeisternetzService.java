package de.ghostnet.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.ghostnet.form.NetzMeldenForm;
import de.ghostnet.model.Geisternetz;
import de.ghostnet.model.NetzStatus;
import de.ghostnet.model.Person;
import de.ghostnet.repository.GeisternetzRepository;

@Service
public class GeisternetzService {

    private static final List<NetzStatus> OFFENE_STATUS =
            List.of(NetzStatus.GEMELDET, NetzStatus.BERGUNG_BEVORSTEHEND);

    private final GeisternetzRepository geisternetzRepository;
    private final PersonService personService;

    public GeisternetzService(GeisternetzRepository geisternetzRepository, PersonService personService) {
        this.geisternetzRepository = geisternetzRepository;
        this.personService = personService;
    }

    @Transactional
    public Geisternetz melden(NetzMeldenForm form) {
        Person meldendePerson = form.isAnonym()
                ? null
                : personService.findeOderErstelle(form.getName(), form.getTelefonnummer());
        Geisternetz netz = new Geisternetz(
                form.getBreitengrad(),
                form.getLaengengrad(),
                form.getGeschaetzteGroesse(),
                meldendePerson);
        return geisternetzRepository.save(netz);
    }

    public List<Geisternetz> findeOffeneNetze() {
        return geisternetzRepository.findByStatusInOrderByGemeldetAmDesc(OFFENE_STATUS);
    }

    public Geisternetz findeNetz(Long id) {
        return geisternetzRepository.findById(id)
                .orElseThrow(() -> new GeschaeftsregelException("Geisternetz " + id + " wurde nicht gefunden."));
    }

    @Transactional
    public void bergungUebernehmen(Long id, String name, String telefonnummer) {
        Geisternetz netz = findeNetz(id);
        if (netz.getStatus() != NetzStatus.GEMELDET) {
            throw new GeschaeftsregelException("Für dieses Netz hat bereits eine andere Person die Bergung übernommen.");
        }
        netz.setBergendePerson(personService.findeOderErstelle(name, telefonnummer));
        netz.setStatus(NetzStatus.BERGUNG_BEVORSTEHEND);
        geisternetzRepository.save(netz);
    }

    @Transactional
    public void alsGeborgenMelden(Long id, String telefonnummer) {
        Geisternetz netz = findeNetz(id);
        if (netz.getStatus() != NetzStatus.BERGUNG_BEVORSTEHEND) {
            throw new GeschaeftsregelException("Nur Netze mit angekündigter Bergung können als geborgen gemeldet werden.");
        }
        if (!netz.getBergendePerson().getTelefonnummer().equals(telefonnummer.strip())) {
            throw new GeschaeftsregelException("Die Telefonnummer passt nicht zur eingetragenen bergenden Person.");
        }
        netz.setStatus(NetzStatus.GEBORGEN);
        geisternetzRepository.save(netz);
    }

    @Transactional
    public void alsVerschollenMelden(Long id, String name, String telefonnummer) {
        Geisternetz netz = findeNetz(id);
        if (!OFFENE_STATUS.contains(netz.getStatus())) {
            throw new GeschaeftsregelException("Nur offene Netze können als verschollen gemeldet werden.");
        }
        netz.setVerschollenGemeldetVon(personService.findeOderErstelle(name, telefonnummer));
        netz.setStatus(NetzStatus.VERSCHOLLEN);
        geisternetzRepository.save(netz);
    }
}
