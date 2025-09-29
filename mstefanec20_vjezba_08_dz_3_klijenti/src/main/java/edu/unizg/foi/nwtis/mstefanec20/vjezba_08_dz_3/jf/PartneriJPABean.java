package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Partneri;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.PartneriFacade;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("partneriJPABean")
@RequestScoped
public class PartneriJPABean implements Serializable {
  private static final long serialVersionUID = 1L;

  @Inject
  private PartneriFacade facade;

  private List<Partneri> partneri;

  @PostConstruct
  public void ucitajSve() {
    partneri = facade.findAllEntities();
  }

  public List<Partneri> getPartneri() {
    return partneri;
  }
}
