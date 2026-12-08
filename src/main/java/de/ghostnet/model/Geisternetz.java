package de.ghostnet.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Geisternetz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double breitengrad;

    @Column(nullable = false)
    private double laengengrad;

    @Column(nullable = false)
    private double geschaetzteGroesse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NetzStatus status;

    @Column(nullable = false)
    private LocalDateTime gemeldetAm;

    @ManyToOne
    @JoinColumn(name = "meldende_person_id")
    private Person meldendePerson;

    @ManyToOne
    @JoinColumn(name = "bergende_person_id")
    private Person bergendePerson;

    @ManyToOne
    @JoinColumn(name = "verschollen_gemeldet_von_id")
    private Person verschollenGemeldetVon;

    protected Geisternetz() {
    }

    public Geisternetz(double breitengrad, double laengengrad, double geschaetzteGroesse, Person meldendePerson) {
        this.breitengrad = breitengrad;
        this.laengengrad = laengengrad;
        this.geschaetzteGroesse = geschaetzteGroesse;
        this.meldendePerson = meldendePerson;
        this.status = NetzStatus.GEMELDET;
        this.gemeldetAm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public double getBreitengrad() {
        return breitengrad;
    }

    public double getLaengengrad() {
        return laengengrad;
    }

    public double getGeschaetzteGroesse() {
        return geschaetzteGroesse;
    }

    public NetzStatus getStatus() {
        return status;
    }

    public void setStatus(NetzStatus status) {
        this.status = status;
    }

    public LocalDateTime getGemeldetAm() {
        return gemeldetAm;
    }

    public Person getMeldendePerson() {
        return meldendePerson;
    }

    public Person getBergendePerson() {
        return bergendePerson;
    }

    public void setBergendePerson(Person bergendePerson) {
        this.bergendePerson = bergendePerson;
    }

    public Person getVerschollenGemeldetVon() {
        return verschollenGemeldetVon;
    }

    public void setVerschollenGemeldetVon(Person verschollenGemeldetVon) {
        this.verschollenGemeldetVon = verschollenGemeldetVon;
    }
}
