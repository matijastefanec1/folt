package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Obracuni;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Partneri;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.ObracuniFacade;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.PartneriFacade;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("obracuniBean")
@ViewScoped
public class AdminObracuniBean implements Serializable {

  private static final long serialVersionUID = 1L;

  @Inject
  private PartneriFacade partneriFacade;
  @Inject
  private ObracuniFacade obracuniFacade;

  private int odabraniPartnerId;
  private LocalDate datumOd;
  private LocalDate datumDo;

  private List<Partneri> partneri;
  private List<Obracuni> listaObracuna;

  @PostConstruct
  private void init() {
    partneri = partneriFacade.findAllEntities();
    if (!partneri.isEmpty())
      odabraniPartnerId = partneri.getFirst().getId();

    datumOd = LocalDate.now().withDayOfYear(1);
    datumDo = LocalDate.now();
    pretrazi();
  }

  public String pretrazi() {
    listaObracuna = obracuniFacade.dohvatiObracune(odabraniPartnerId, datumOd, datumDo);
    return null;
  }

  public List<Partneri> getPartneri() {
    return partneri;
  }

  public int getOdabraniPartnerId() {
    return odabraniPartnerId;
  }

  public void setOdabraniPartnerId(int id) {
    this.odabraniPartnerId = id;
  }

  public LocalDate getDatumOd() {
    return datumOd;
  }

  public void setDatumOd(LocalDate d) {
    datumOd = d;
  }

  public LocalDate getDatumDo() {
    return datumDo;
  }

  public void setDatumDo(LocalDate d) {
    datumDo = d;
  }

  public List<Obracuni> getListaObracuna() {
    return listaObracuna;
  }
}
