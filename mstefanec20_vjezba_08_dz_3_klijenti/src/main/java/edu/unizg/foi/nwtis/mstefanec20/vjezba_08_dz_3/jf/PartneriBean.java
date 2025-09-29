package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.GenericType;

@Named
@RequestScoped
public class PartneriBean {
  @Inject
  @RestClient
  ServisPartnerKlijent klijent;

  private List<Partner> sviPartneri;

  @PostConstruct
  public void ucitaj() {
    var resp = klijent.getPartneri();
    if (resp.getStatus() == 200) {
      sviPartneri = resp.readEntity(new GenericType<List<Partner>>() {});
    }
  }

  public List<Partner> getSviPartneri() {
    return sviPartneri;
  }
}
