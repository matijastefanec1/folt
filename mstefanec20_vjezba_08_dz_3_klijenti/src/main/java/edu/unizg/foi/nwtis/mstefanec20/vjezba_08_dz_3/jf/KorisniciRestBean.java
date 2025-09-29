package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("korisniciRestBean")
@ViewScoped
public class KorisniciRestBean implements Serializable {

  private static final long serialVersionUID = 1L;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijent;

  private String prezime = "";
  private String ime = "";

  private List<Korisnik> lista;

  @PostConstruct
  private void init() {
    ucitajSve();
  }

  public String pretrazi() {
    ucitajSve();
    lista = lista.stream().filter(k -> k.prezime().toLowerCase().startsWith(prezime.toLowerCase()))
        .filter(k -> k.ime().toLowerCase().startsWith(ime.toLowerCase()))
        .collect(Collectors.toList());
    return null;
  }

  private void ucitajSve() {
    try {
      lista = klijent.getKorisnici();
    } catch (Exception ex) {
      lista = List.of();
    }
  }

  public String getPrezime() {
    return prezime;
  }

  public void setPrezime(String p) {
    prezime = p;
  }

  public String getIme() {
    return ime;
  }

  public void setIme(String i) {
    ime = i;
  }

  public List<Korisnik> getLista() {
    return lista;
  }
}
