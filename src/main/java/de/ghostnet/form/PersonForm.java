package de.ghostnet.form;

import jakarta.validation.constraints.NotBlank;

public class PersonForm {

    @NotBlank(message = "Bitte den Namen angeben.")
    private String name;

    @NotBlank(message = "Bitte die Telefonnummer angeben.")
    private String telefonnummer;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTelefonnummer() {
        return telefonnummer;
    }

    public void setTelefonnummer(String telefonnummer) {
        this.telefonnummer = telefonnummer;
    }
}
