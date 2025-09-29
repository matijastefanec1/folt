package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Partneri;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.PartneriFacade;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@RequestScoped
@Named("detaljiPartneraBean")
public class DetaljiPartneraBean implements Serializable {
  @Inject
  PartneriFacade facade;
  private Integer partnerId;
  private Partneri odabrani;

  public Integer getPartnerId() {
    return partnerId;
  }

  public void setPartnerId(Integer partnerId) {
    this.partnerId = partnerId;
  }

  public Partneri getOdabrani() {
    return odabrani;
  }

  public void ucitajDetalje() {
    if (partnerId != null) {
      odabrani = facade.findEntity(partnerId);
    }
  }
}

