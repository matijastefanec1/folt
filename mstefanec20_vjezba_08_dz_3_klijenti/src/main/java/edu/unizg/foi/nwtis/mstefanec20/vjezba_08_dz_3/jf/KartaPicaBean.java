package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("kartaPicaBean")
@RequestScoped
public class KartaPicaBean implements Serializable {
  private static final long serialVersionUID = 1L;

  @Inject
  PrijavaKorisnika prijava;
  @Inject
  @RestClient
  ServisPartnerKlijent klijent;

  private List<KartaPica> pica;
  private String greska;

  @PostConstruct
  public void init() {
    if (!prijava.getPartnerOdabran()) {
      greska = "Najprije odaberite restoran/partner.";
      return;
    }
    try {
      pica = klijent.getKartaPica(prijava.getKorisnickoIme(), prijava.getLozinka());
    } catch (Exception e) {
      greska = "Greška pri dohvaćanju karte pića.";
    }
  }

  public List<KartaPica> getPica() {
    return pica;
  }

  public boolean isImaGresku() {
    return greska != null;
  }

  public String getGreska() {
    return greska;
  }
}
