package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serializable;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.KorisniciFacade;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.ZapisiFacade;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

@SessionScoped
@Named("prijavaKorisnika")
public class PrijavaKorisnika implements Serializable {
  private static final long serialVersionUID = -1826447622277477398L;
  private String korisnickoIme;
  private String lozinka;
  private Korisnik korisnik;
  private boolean prijavljen = false;
  private String poruka = "";
  private boolean partnerOdabran = false;
  private boolean narudzbaAktivna = false;

  private Partner odabraniPartner;
  @Inject
  RestConfiguration restConfiguration;

  @Inject
  KorisniciFacade korisniciFacade;
  @EJB
  private ZapisiFacade zapisiFacade;

  @Inject
  private SecurityContext securityContext;


  public String getKorisnickoIme() {
    return korisnickoIme;
  }

  public void setKorisnickoIme(String korisnickoIme) {
    this.korisnickoIme = korisnickoIme;
  }

  public String getLozinka() {
    return lozinka;
  }

  public void setLozinka(String lozinka) {
    this.lozinka = lozinka;
  }

  public String getIme() {
    return this.korisnik.ime();
  }

  public String getPrezime() {
    return this.korisnik.prezime();
  }

  public String getEmail() {
    return this.korisnik.email();
  }

  public boolean isPrijavljen() {
    if (!this.prijavljen) {
      provjeriPrijavuKorisnika();
    }
    return this.prijavljen;
  }

  @PostConstruct
  private void provjeriPrijavuKorisnika() {
    if (this.securityContext.getCallerPrincipal() != null) {
      var korIme = this.securityContext.getCallerPrincipal().getName();
      this.korisnik = this.korisniciFacade.pretvori(this.korisniciFacade.find(korIme));
      if (this.korisnik != null) {
        this.prijavljen = true;
        this.korisnickoIme = korIme;
        this.lozinka = this.korisnik.lozinka();
      }
    }
  }

  public String getPoruka() {
    return poruka;
  }

  public String prijavaKorisnika() {
    if (this.korisnickoIme != null && this.korisnickoIme.trim().length() > 3 && this.lozinka != null
        && this.lozinka.trim().length() > 5) {

      this.korisnik =
          korisniciFacade.pretvori(korisniciFacade.find(this.korisnickoIme, this.lozinka));
      if (this.korisnik != null) {
        this.prijavljen = true;
        this.poruka = "";
        return "index.xhtml";
      }

    }
    this.prijavljen = false;
    this.poruka = "Neuspješna prijava korisnika.";
    return "prijavaKorisnika.xhtml";
  }

  public String odjavaKorisnika() {
    var ext = FacesContext.getCurrentInstance().getExternalContext();
    var req = (HttpServletRequest) ext.getRequest();
    String korisnik = req.getRemoteUser();


    if (this.prijavljen) {
      zapisiFacade.dodaj(korisnik, req.getRemoteAddr(), req.getRemoteHost(), "ODJAVA");
      this.prijavljen = false;
      try {
        req.logout();
      } catch (ServletException ex) {
      }

      FacesContext facesContext = FacesContext.getCurrentInstance();
      facesContext.getExternalContext().invalidateSession();

      return "/index.xhtml?faces-redirect=true";
    }
    return "";
  }

  public void setOdabraniPartner(Partner partner) {
    this.odabraniPartner = partner;
  }

  public Partner getOdabraniPartner() {
    return this.odabraniPartner;
  }

  public void setPartnerOdabran(boolean partnerOdabran) {
    this.partnerOdabran = partnerOdabran;
  }

  public boolean getPartnerOdabran() {
    return this.partnerOdabran;
  }

  public boolean isNarudzbaAktivna() {
    return narudzbaAktivna;
  }

  public void setNarudzbaAktivna(boolean narudzbaAktivna) {
    this.narudzbaAktivna = narudzbaAktivna;
  }

}
