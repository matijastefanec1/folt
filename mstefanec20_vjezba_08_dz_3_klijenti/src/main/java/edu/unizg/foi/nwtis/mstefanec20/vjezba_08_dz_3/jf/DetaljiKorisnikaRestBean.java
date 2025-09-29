package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("detaljiKorisnikaRestBean")
@RequestScoped
public class DetaljiKorisnikaRestBean implements Serializable {
  private static final long serialVersionUID = 1L;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijent;

  private Korisnik korisnik;

  @PostConstruct
  private void init() {
    String id =
        FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("id");
    if (id != null) {
      try {
        korisnik = klijent.getKorisnik(id);
      } catch (Exception ex) {
        korisnik = null;
      }
    }
  }

  public Korisnik getKorisnik() {
    return korisnik;
  }
}
