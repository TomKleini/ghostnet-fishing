package de.ghostnet.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.ghostnet.model.Person;
import de.ghostnet.repository.PersonRepository;

@Service
public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional
    public Person findeOderErstelle(String name, String telefonnummer) {
        String nummer = telefonnummer.strip();
        return personRepository.findByTelefonnummer(nummer)
                .orElseGet(() -> personRepository.save(new Person(name.strip(), nummer)));
    }
}
