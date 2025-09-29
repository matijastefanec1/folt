package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@Named("provjeraBean")
@RequestScoped
public class StatusBean {

  @Inject
  @RestClient
  ServisPartnerKlijent klijent;
  private boolean radi;
  private boolean ucitano = false;

  @PostConstruct
  public void init() {
    provjeri();
  }

  public String provjeri() {
    try {
      Response r = klijent.headPosluzitelj();
      radi = (r.getStatus() == 200);
    } catch (Exception e) {
      radi = false;
    }
    ucitano = true;
    return null;
  }

  public boolean isRadi() {
    return radi;
  }

  public boolean isUcitano() {
    return ucitano;
  }
}
