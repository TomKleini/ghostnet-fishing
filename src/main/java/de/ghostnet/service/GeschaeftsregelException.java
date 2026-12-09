package de.ghostnet.service;

public class GeschaeftsregelException extends RuntimeException {

    public GeschaeftsregelException(String meldung) {
        super(meldung);
    }
}
