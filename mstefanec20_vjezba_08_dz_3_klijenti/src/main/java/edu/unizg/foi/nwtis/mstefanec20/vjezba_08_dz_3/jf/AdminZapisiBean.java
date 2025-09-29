package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Zapisi;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.ZapisiFacade;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("adminZapisiBean")
@ViewScoped
public class AdminZapisiBean implements Serializable {

  private static final long serialVersionUID = 1L;

  @Inject
  private ZapisiFacade facade;

  private String odabraniKorisnik;
  private LocalDate datumOd;
  private LocalDate datumDo;

  private List<String> sviKorisnici;

  private List<Zapisi> rezultat;

  @PostConstruct
  private void init() {
    sviKorisnici = facade.dohvatiSveKorisnike();

    if (!sviKorisnici.isEmpty()) {
      odabraniKorisnik = sviKorisnici.getFirst();
    }

    LocalDate danas = LocalDate.now();
    datumOd = danas.withDayOfMonth(1);
    datumDo = danas;

    pretrazi();
  }

  public String pretrazi() {

    if (odabraniKorisnik == null || datumOd == null || datumDo == null) {
      rezultat = List.of();
      return null;
    }

    Timestamp tsOd = Timestamp.valueOf(LocalDateTime.of(datumOd, LocalTime.MIN));
    Timestamp tsDo = Timestamp.valueOf(LocalDateTime.of(datumDo, LocalTime.MAX));

    rezultat = facade.dohvatiZapise(odabraniKorisnik, tsOd, tsDo);
    return null;
  }

  public List<String> getSviKorisnici() {
    return sviKorisnici;
  }

  public String getOdabraniKorisnik() {
    return odabraniKorisnik;
  }

  public void setOdabraniKorisnik(String s) {
    odabraniKorisnik = s;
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

  public List<Zapisi> getRezultat() {
    return rezultat;
  }
}
