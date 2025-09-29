package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("jelovnikBean")
@RequestScoped
public class JelovnikBean implements Serializable {

  private List<Jelovnik> jelovnik;

  @Inject
  PrijavaKorisnika prijava;

  @Inject
  @RestClient
  ServisPartnerKlijent partnerKlijent;

  public List<Jelovnik> getJelovnik() {
    return jelovnik;
  }

  @PostConstruct
  public void init() {
    if (!prijava.getPartnerOdabran()) {
      FacesContext.getCurrentInstance().addMessage(null,
          new FacesMessage(FacesMessage.SEVERITY_WARN, "Prvo odaberite partnera/restoran!", null));
      jelovnik = Collections.emptyList();
      return;
    }
    try {
      this.jelovnik = partnerKlijent.getJelovnik(prijava.getKorisnickoIme(), prijava.getLozinka());
    } catch (Exception ex) {
      FacesContext.getCurrentInstance().addMessage(null,
          new FacesMessage(FacesMessage.SEVERITY_ERROR,
              "Greška pri dohvaćanju jelovnika: " + ex.getMessage(), null));
      jelovnik = Collections.emptyList();
    }
  }
}
