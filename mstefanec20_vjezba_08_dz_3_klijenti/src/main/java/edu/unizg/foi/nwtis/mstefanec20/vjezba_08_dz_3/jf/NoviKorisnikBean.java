package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.util.HashMap;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@Named("noviKorisnik")
@RequestScoped
public class NoviKorisnikBean {

  @Inject
  @RestClient
  ServisPartnerKlijent klijent;

  private String korisnik;
  private String lozinka;
  private String prezime;
  private String ime;
  private String email;

  private String poruka;

  public String getKorisnik() {
    return korisnik;
  }

  public void setKorisnik(String korisnik) {
    this.korisnik = korisnik;
  }

  public String getLozinka() {
    return lozinka;
  }

  public void setLozinka(String lozinka) {
    this.lozinka = lozinka;
  }

  public String getPrezime() {
    return prezime;
  }

  public void setPrezime(String prezime) {
    this.prezime = prezime;
  }

  public String getIme() {
    return ime;
  }

  public void setIme(String ime) {
    this.ime = ime;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPoruka() {
    return poruka;
  }

  /**
   * Poziv REST metode POST /api/partner/korisnik
   */
  public String dodajKorisnika() {
    HashMap<String, Object> m = new HashMap<>();
    m.put("korisnik", korisnik);
    m.put("lozinka", lozinka);
    m.put("prezime", prezime);
    m.put("ime", ime);
    m.put("email", email);
    String json = new Gson().toJson(m);

    Response r = klijent.postKorisnik(json);

    switch (r.getStatus()) {
      case 201 -> poruka = "Korisnik uspješno dodan.";
      case 409 -> poruka = "Korisnik već postoji!";
      default -> poruka = "Greška pri dodavanju: HTTP " + r.getStatus();
    }
    return null;
  }
}
