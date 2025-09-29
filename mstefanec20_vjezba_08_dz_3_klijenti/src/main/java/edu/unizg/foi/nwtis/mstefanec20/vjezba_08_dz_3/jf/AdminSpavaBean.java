package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.ZapisiFacade;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("adminSpavaBean")
public class AdminSpavaBean implements Serializable {

  private static final long serialVersionUID = 1L;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijent;

  @Inject
  private PrijavaKorisnika prijava;

  @Inject
  private ZapisiFacade zapisi;

  private Long vrijeme;
  private String poruka;

  public Long getVrijeme() {
    return vrijeme;
  }

  public void setVrijeme(Long v) {
    vrijeme = v;
  }

  public String getPoruka() {
    return poruka;
  }

  public String aktivirajSpavanje() {

    if (vrijeme == null || vrijeme <= 0) {
      poruka = "Upišite trajanje spavanja (>0 ms).";
      return null;
    }

    Response r;
    try {
      r = klijent.spava(prijava.getKorisnickoIme(), prijava.getLozinka(), vrijeme);
    } catch (Exception ex) {
      poruka = "Greška pri slanju zahtjeva: " + ex.getMessage();
      return null;
    }

    if (r.getStatus() == 200) {
      poruka = "Poslužitelj partnera spavat će " + vrijeme + " ms.";
      zapisi.dodaj(prijava.getKorisnickoIme(), "-", "-", "ADMIN SPAVA " + vrijeme);
    } else {
      poruka = "Poslužitelj vratio status: " + r.getStatus();
    }
    return null;
  }
}
