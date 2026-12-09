package de.ghostnet.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class NetzMeldenForm {

    @NotNull(message = "Bitte den Breitengrad angeben.")
    @DecimalMin(value = "-90", message = "Der Breitengrad liegt zwischen -90 und 90.")
    @DecimalMax(value = "90", message = "Der Breitengrad liegt zwischen -90 und 90.")
    private Double breitengrad;

    @NotNull(message = "Bitte den Längengrad angeben.")
    @DecimalMin(value = "-180", message = "Der Längengrad liegt zwischen -180 und 180.")
    @DecimalMax(value = "180", message = "Der Längengrad liegt zwischen -180 und 180.")
    private Double laengengrad;

    @NotNull(message = "Bitte die geschätzte Größe angeben.")
    @Positive(message = "Die Größe muss größer als 0 sein.")
    private Double geschaetzteGroesse;

    private boolean anonym;

    private String name;

    private String telefonnummer;

    @AssertTrue(message = "Ohne anonyme Meldung sind Name und Telefonnummer Pflicht.")
    public boolean isKontaktdatenVollstaendig() {
        return anonym || (istAusgefuellt(name) && istAusgefuellt(telefonnummer));
    }

    private static boolean istAusgefuellt(String wert) {
        return wert != null && !wert.isBlank();
    }

    public Double getBreitengrad() {
        return breitengrad;
    }

    public void setBreitengrad(Double breitengrad) {
        this.breitengrad = breitengrad;
    }

    public Double getLaengengrad() {
        return laengengrad;
    }

    public void setLaengengrad(Double laengengrad) {
        this.laengengrad = laengengrad;
    }

    public Double getGeschaetzteGroesse() {
        return geschaetzteGroesse;
    }

    public void setGeschaetzteGroesse(Double geschaetzteGroesse) {
        this.geschaetzteGroesse = geschaetzteGroesse;
    }

    public boolean isAnonym() {
        return anonym;
    }

    public void setAnonym(boolean anonym) {
        this.anonym = anonym;
    }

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
