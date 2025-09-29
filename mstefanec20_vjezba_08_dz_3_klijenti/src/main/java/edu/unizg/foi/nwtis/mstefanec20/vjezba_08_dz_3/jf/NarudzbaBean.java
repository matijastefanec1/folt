package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.ZapisiFacade;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Narudzba;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@SessionScoped
@Named("narudzbaBean")
public class NarudzbaBean implements Serializable {

  private static final long serialVersionUID = 1L;

  @RestClient
  @Inject
  private ServisPartnerKlijent klijent;

  @Inject
  private PrijavaKorisnika prijava;

  @Inject
  private ZapisiFacade zapisiFacade;
  @Inject
  private JelovnikBean jelovnikBean;
  @Inject
  private KartaPicaBean kartaPicaBean;

  private boolean aktivna;
  private Map<Jelovnik, Integer> jela = new LinkedHashMap<>();
  private Map<KartaPica, Integer> pica = new LinkedHashMap<>();

  private String poruka;

  @PostConstruct
  private void init() {

    jela = new LinkedHashMap<>();
    pica = new LinkedHashMap<>();
    poruka = null;

    aktivna = prijava.isNarudzbaAktivna();
    if (aktivna) {
      ucitajAktivnuNarudzbu();
    } else {
      prijava.setNarudzbaAktivna(false);
    }
  }



  private String odabranoJeloId;
  private int kolicinaJelo = 1;

  private String odabranoPiceId;
  private int kolicinaPice = 1;

  public boolean isAktivna() {
    return aktivna;
  }

  public String getPoruka() {
    return poruka;
  }

  public Map<Jelovnik, Integer> getJela() {
    return jela;
  }

  public Map<KartaPica, Integer> getPica() {
    return pica;
  }

  public float getUkupnoJela() {
    return jela.entrySet().stream().map(e -> e.getKey().cijena() * e.getValue()).reduce(0f,
        Float::sum);
  }

  public float getUkupnoPica() {
    return pica.entrySet().stream().map(e -> e.getKey().cijena() * e.getValue()).reduce(0f,
        Float::sum);
  }

  public float getUkupno() {
    return getUkupnoJela() + getUkupnoPica();
  }

  public String getOdabranoJeloId() {
    return odabranoJeloId;
  }

  public void setOdabranoJeloId(String id) {
    this.odabranoJeloId = id;
  }

  public int getKolicinaJelo() {
    return kolicinaJelo;
  }

  public void setKolicinaJelo(int k) {
    this.kolicinaJelo = k;
  }

  public String getOdabranoPiceId() {
    return odabranoPiceId;
  }

  public void setOdabranoPiceId(String id) {
    this.odabranoPiceId = id;
  }

  public int getKolicinaPice() {
    return kolicinaPice;
  }

  public void setKolicinaPice(int k) {
    this.kolicinaPice = k;
  }


  public String novaNarudzba() {

    if (aktivna) {
      poruka = "Narudžba je već aktivna – možete je platiti.";
      return null;
    }

    Response r = null;
    try {
      r = klijent.postNarudzba(prijava.getKorisnickoIme(), prijava.getLozinka());

    } catch (jakarta.ws.rs.WebApplicationException ex) {
      if (ex.getResponse() != null && ex.getResponse().getStatus() == 409) {
        r = ex.getResponse();
      } else {
        poruka = "Greška: " + ex.getMessage();
        return null;
      }
    }

    switch (r.getStatus()) {
      case 201 -> {
        aktivna = true;
        prijava.setNarudzbaAktivna(true);
        zapisiFacade.dodaj(prijava.getKorisnickoIme(), "-", "-", "NOVA NARUDŽBA");
        poruka = "Narudžba je pokrenuta.";
      }
      case 409 -> {
        aktivna = true;
        prijava.setNarudzbaAktivna(true);
        poruka = "Već imate aktivnu narudžbu — možete je dopuniti ili platiti.";
        ucitajAktivnuNarudzbu();
      }
      case 401 -> poruka = "Autentikacija neuspješna (401).";
      default -> poruka = "Neočekivana greška (" + r.getStatus() + ").";
    }
    return null;
  }



  public String dodajJelo() {

    if (!aktivna) {
      poruka = "Prvo pokrenite narudžbu.";
      return null;
    }
    if (odabranoJeloId == null || odabranoJeloId.isBlank()) {
      poruka = "Niste odabrali jelo.";
      return null;
    }

    Response r;
    try {
      r = klijent.postJelo(prijava.getKorisnickoIme(), prijava.getLozinka(),
          new Narudzba(null, odabranoJeloId, true, kolicinaJelo, 0, 0));
    } catch (Exception ex) {
      poruka = "Greška kod slanja jela.";
      return null;
    }

    if (r.getStatus() == 201) {

      Jelovnik j = JelovnikCache.getById(odabranoJeloId);

      if (j == null) {
        j = jelovnikBean.getJelovnik().stream().filter(xx -> xx.id().equals(odabranoJeloId))
            .findFirst().orElse(null);
      }

      if (j != null) {
        jela.merge(j, kolicinaJelo, Integer::sum);
        poruka = "Jelo dodano.";
      } else {
        poruka = "Jelo nije pronađeno (lokalno).";
      }

    } else {
      poruka = "Nije bilo moguće dodati jelo.";
    }
    return null;
  }

  public String dodajPice() {

    if (!aktivna) {
      poruka = "Prvo pokrenite narudžbu.";
      return null;
    }
    if (odabranoPiceId == null || odabranoPiceId.isBlank()) {
      poruka = "Niste odabrali piće.";
      return null;
    }

    Response r;
    try {
      r = klijent.postPice(prijava.getKorisnickoIme(), prijava.getLozinka(),
          new Narudzba(null, odabranoPiceId, false, kolicinaPice, 0, 0));
    } catch (Exception ex) {
      poruka = "Greška kod slanja pića.";
      return null;
    }

    if (r.getStatus() == 201) {

      KartaPica p = KartaPicaCache.getById(odabranoPiceId);

      if (p == null) {
        p = kartaPicaBean.getPica().stream().filter(xx -> xx.id().equals(odabranoPiceId))
            .findFirst().orElse(null);
      }

      if (p != null) {
        pica.merge(p, kolicinaPice, Integer::sum);
        poruka = "Piće dodano.";
      } else {
        poruka = "Piće nije pronađeno (lokalno).";
      }

    } else {
      poruka = "Nije bilo moguće dodati piće.";
    }
    return null;
  }


  private void ucitajAktivnuNarudzbu() {

    jela.clear();
    pica.clear();

    List<Narudzba> stavke;
    try {
      stavke = klijent.getNarudzba(prijava.getKorisnickoIme(), prijava.getLozinka());
    } catch (Exception ex) {
      poruka = "Greška pri dohvaćanju aktivne narudžbe.";
      return;
    }

    JelovnikCache.addAll(jelovnikBean.getJelovnik());
    KartaPicaCache.addAll(kartaPicaBean.getPica());

    for (Narudzba st : stavke) {

      if (st.jelo()) {
        Jelovnik j = JelovnikCache.getById(st.id());

        if (j == null) {
          j = jelovnikBean.getJelovnik().stream().filter(x -> x.id().equals(st.id())).findFirst()
              .orElse(null);
          if (j != null) {
            JelovnikCache.addAll(List.of(j));
          }
        }

        if (j != null) {
          jela.merge(j, (int) st.kolicina(), Integer::sum);
        }

      } else {
        KartaPica p = KartaPicaCache.getById(st.id());

        if (p == null) {
          p = kartaPicaBean.getPica().stream().filter(x -> x.id().equals(st.id())).findFirst()
              .orElse(null);
          if (p != null) {
            KartaPicaCache.addAll(List.of(p));
          }
        }

        if (p != null) {
          pica.merge(p, (int) st.kolicina(), Integer::sum);
        }
      }
    }
  }



  public String platiRacun() {

    if (!aktivna) {
      poruka = "Nema aktivne narudžbe.";
      return null;
    }

    Response r = klijent.postRacun(prijava.getKorisnickoIme(), prijava.getLozinka());

    switch (r.getStatus()) {
      case 201 -> {
        poruka = "Račun je uspješno plaćen.";
        aktivna = false;
        prijava.setNarudzbaAktivna(false);
        zapisiFacade.dodaj(prijava.getKorisnickoIme(), "-", "-", "PLAĆANJE RAČUNA");
        jela.clear();
        pica.clear();
      }
      case 409 -> poruka = "Račun se ne može platiti – nema stavki.";
      case 401 -> poruka = "Authentikacija nije uspjela (401).";
      default -> poruka = "Greška pri plaćanju računa (" + r.getStatus() + ").";
    }
    return null;
  }


}
