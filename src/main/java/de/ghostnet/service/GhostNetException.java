package de.ghostnet.service;

public class GhostNetException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GhostNetException(String meldung) {
        super(meldung);
    }
}
