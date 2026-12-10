package de.ghostnet.controller;

import de.ghostnet.model.BergendePerson;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import java.io.Serializable;

@Named("anmeldung")
@SessionScoped
public class Anmeldung implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long bergendeId;
    private String anzeigeName;

    public void anmelden(BergendePerson person) {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.getSession(true);
        ((HttpServletRequest) ec.getRequest()).changeSessionId();
        this.bergendeId = person.getId();
        this.anzeigeName = person.getName();
    }

    public String abmelden() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/index?faces-redirect=true";
    }

    public boolean isAngemeldet() {
        return bergendeId != null;
    }

    public Long getBergendeId() { return bergendeId; }
    public String getAnzeigeName() { return anzeigeName; }
}
