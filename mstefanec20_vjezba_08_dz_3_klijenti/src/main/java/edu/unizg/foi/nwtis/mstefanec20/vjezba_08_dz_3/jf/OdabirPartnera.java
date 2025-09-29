package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.PartneriFacade;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@RequestScoped
@Named("odabirPartnera")
public class OdabirPartnera implements Serializable {
  @Inject
  PartneriFacade facade;
  @Inject
  PrijavaKorisnika prijava;

  private List<Partner> partneri;
  private Partner partner;
  private boolean blokirano;
  private String poruka;

  @PostConstruct
  public void init() {
    if (prijava.getPartnerOdabran()) {
      blokirano = true;
      poruka = "Najprije završite tekuću narudžbu.";
    } else {
      partneri = facade.toDomainList(facade.findAllEntities());
    }
  }

  public List<Partner> getPartneri() {
    return partneri;
  }

  public Partner getPartner() {
    return partner;
  }

  public void setPartner(Partner partner) {
    this.partner = partner;
  }

  public boolean isBlokirano() {
    return blokirano;
  }

  public String getPoruka() {
    return poruka;
  }

  public String odaberiPartnera() {
    if (blokirano || partner == null) {
      return null;
    }
    prijava.setOdabraniPartner(partner);
    prijava.setPartnerOdabran(true);
    return "/detaljiPartnera?faces-redirect=true&partnerId=" + partner.id();
  }
}
