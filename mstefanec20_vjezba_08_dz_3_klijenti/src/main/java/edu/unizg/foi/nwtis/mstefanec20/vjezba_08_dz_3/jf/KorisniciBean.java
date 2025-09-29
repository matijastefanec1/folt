package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.KorisniciFacade;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("korisniciBean")
@ViewScoped
public class KorisniciBean implements Serializable {
  private static final long serialVersionUID = 1L;

  @Inject
  private KorisniciFacade facade;

  private String prezimeFilter = "";
  private String imeFilter = "";

  private List<Korisnik> rezultat;

  @PostConstruct
  private void init() {
    rezultat = facade.pretvori(facade.findAll("%", "%"));
  }

  public String pretrazi() {

    String prezimeLike = prezimeFilter.isBlank() ? "%" : prezimeFilter + "%";
    String imeLike = imeFilter.isBlank() ? "%" : imeFilter + "%";

    rezultat = facade.pretvori(facade.findAll(prezimeLike, imeLike));
    return null;
  }

  public String getPrezimeFilter() {
    return prezimeFilter;
  }

  public void setPrezimeFilter(String s) {
    prezimeFilter = s;
  }

  public String getImeFilter() {
    return imeFilter;
  }

  public void setImeFilter(String s) {
    imeFilter = s;
  }

  public List<Korisnik> getRezultat() {
    return rezultat;
  }
}
