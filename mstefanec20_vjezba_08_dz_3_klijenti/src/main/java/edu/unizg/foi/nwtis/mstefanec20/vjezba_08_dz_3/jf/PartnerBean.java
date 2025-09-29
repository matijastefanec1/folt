package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@Named
@RequestScoped
public class PartnerBean {
  @Inject
  @RestClient
  ServisPartnerKlijent klijent;

  private int id;
  private Partner partner;

  public void ucitaj() {
    Response r = klijent.getPartner(id);
    if (r.getStatus() == 200) {
      partner = r.readEntity(Partner.class);
    }
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getId() {
    return id;
  }

  public Partner getPartner() {
    return partner;
  }
}
