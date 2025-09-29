/*
 * To change this license header, choose License Headers in Project Properties. To change this
 * template file, choose Tools | Templates and open the template in the editor.
 */
package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3;

import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.podaci.Obracun;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.mvc.View;
import jakarta.mvc.binding.BindingResult;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;


@Controller
@Path("tvrtka")
@RequestScoped
public class Kontroler {

  @Inject
  private Models model;

  @Inject
  private BindingResult bindingResult;

  @Inject
  @RestClient
  ServisTvrtkaKlijent servisTvrtka;

  @GET
  @Path("pocetak")
  @View("index.jsp")
  public void pocetak() {}

  @GET
  @Path("admin/nadzornaKonzolaTvrtka")
  @View("nadzornaKonzolaTvrtka.jsp")
  @RolesAllowed("admin")
  public void nadzornaKonzolaTvrtka() {
    Response r1 = servisTvrtka.headPosluziteljStatus(1);
    Response r2 = servisTvrtka.headPosluziteljStatus(2);
    model.put("status1", r1.getStatus());
    model.put("status2", r2.getStatus());
  }


  @GET
  @Path("admin/pauza/{id}")
  @View("nadzornaKonzolaTvrtka.jsp")
  @RolesAllowed("admin")
  public void pauza(@PathParam("id") int id) {
    int code = servisTvrtka.headPosluziteljPauza(id).getStatus();
    model.put("poruka", "Pauza dijela " + id + ": HTTP " + code);
    nadzornaKonzolaTvrtka();
  }

  @GET
  @Path("admin/start/{id}")
  @View("nadzornaKonzolaTvrtka.jsp")
  @RolesAllowed("admin")
  public void start(@PathParam("id") int id) {
    int code = servisTvrtka.headPosluziteljStart(id).getStatus();
    model.put("poruka", "Start dijela " + id + ": HTTP " + code);
    nadzornaKonzolaTvrtka();
  }

  @GET
  @Path("admin/kraj")
  @View("nadzornaKonzolaTvrtka.jsp")
  @RolesAllowed("admin")
  public String krajServera() {
    int code = servisTvrtka.headPosluziteljKraj().getStatus();
    model.put("poruka", "Kraj rada poslužitelja: HTTP " + code);
    return "nadzornaKonzolaTvrtka.jsp";
  }



  @GET
  @Path("privatno/kraj")
  @View("status.jsp")
  @RolesAllowed({"nwtis", "admin"})
  public void kraj() {
    var status = this.servisTvrtka.headPosluziteljKraj().getStatus();
    this.model.put("statusOperacije", status);
    dohvatiStatuse();
  }

  @GET
  @Path("privatno/status")
  @View("status.jsp")
  @RolesAllowed({"nwtis", "admin"})
  public void status() {
    dohvatiStatuse();
  }

  @GET
  @Path("privatno/start/{id}")
  @View("status.jsp")
  @RolesAllowed({"nwtis", "admin"})
  public void startId(@PathParam("id") int id) {
    var status = this.servisTvrtka.headPosluziteljStart(id).getStatus();
    this.model.put("status", status);
    this.model.put("samoOperacija", true);
  }

  @GET
  @Path("privatno/pauza/{id}")
  @View("status.jsp")
  @RolesAllowed({"nwtis", "admin"})
  public void pauzatId(@PathParam("id") int id) {
    var status = this.servisTvrtka.headPosluziteljPauza(id).getStatus();
    this.model.put("status", status);
    this.model.put("samoOperacija", true);
  }

  @GET
  @Path("privatno/partner")
  @View("partneri.jsp")
  @RolesAllowed({"nwtis", "admin"})
  public void partneri() {
    var odgovor = this.servisTvrtka.getPartneri();
    var status = odgovor.getStatus();
    if (status == 200) {
      var partneri = odgovor.readEntity(new GenericType<List<Partner>>() {});
      this.model.put("status", status);
      this.model.put("partneri", partneri);
    }
  }

  @GET
  @Path("status")
  @View("status.jsp")
  public void statusJavno() {
    int code = servisTvrtka.headPosluzitelj().getStatus();
    model.put("status", code);
  }


  @GET
  @Path("partneri")
  @View("partneri.jsp")
  public void partneriJavno() {
    var resp = servisTvrtka.getPartneri();
    if (resp.getStatus() == 200) {
      var lista = resp.readEntity(new GenericType<List<Partner>>() {});
      model.put("partneri", lista);
    }
  }

  @GET
  @Path("partner/{id}")
  @View("partner.jsp")
  public void partnerDetalji(@PathParam("id") int id) {
    var resp = servisTvrtka.getPartner(id);
    if (resp.getStatus() == 200) {
      var p = resp.readEntity(Partner.class);
      model.put("partner", p);
    }
  }


  @GET
  @Path("privatno/obracun")
  @View("obracun.jsp")
  @RolesAllowed({"nwtis", "admin"})
  public void obracun(@DefaultValue("sve") @QueryParam("tip") String tip,
      @QueryParam("id") Integer partnerId, @QueryParam("od") long od, @QueryParam("do") long _do) {

    jakarta.ws.rs.core.Response resp;
    switch (tip) {
      case "jelo":
        resp = servisTvrtka.getObracuniJelo(od, _do);
        break;
      case "pice":
        resp = servisTvrtka.getObracuniPice(od, _do);
        break;
      default:
        if (partnerId != null) {
          resp = servisTvrtka.getObracuniPartner(partnerId, od, _do);
        } else {
          resp = servisTvrtka.getObracuni(od, _do);
        }
        break;
    }

    List<Obracun> lista =
        resp.getStatus() == 200 ? resp.readEntity(new GenericType<List<Obracun>>() {}) : List.of();
    model.put("obracunLista", lista);
  }


  @GET
  @Path("admin/noviPartner")
  @View("noviPartner.jsp")
  @RolesAllowed("admin")
  public void prikaziFormuNoviPartner() {
    // prazno, samo prikaz JSP-a
  }

  @POST
  @Path("admin/noviPartner")
  @View("noviPartner.jsp")
  @RolesAllowed("admin")
  public void dodajNovogPartnera(@FormParam("id") int id, @FormParam("naziv") String naziv,
      @FormParam("vrstaKuhinje") String vrstaKuhinje, @FormParam("adresa") String adresa,
      @FormParam("mreznaVrata") int mreznaVrata, @FormParam("mreznaVrataKraj") int mreznaVrataKraj,
      @FormParam("gpsSirina") float gpsSirina, @FormParam("gpsDuzina") float gpsDuzina,
      @FormParam("sigurnosniKod") String sigurnosniKod, @FormParam("adminKod") String adminKod) {

    Partner p = new Partner(id, naziv, vrstaKuhinje, adresa, mreznaVrata, mreznaVrataKraj,
        gpsSirina, gpsDuzina, sigurnosniKod, adminKod);

    Response r = servisTvrtka.postPartner(p);

    String poruka;
    if (r.getStatus() == 201) {
      poruka = "Partner uspješno dodan.";
    } else if (r.getStatus() == 409) {
      poruka = "Partner već postoji!";
    } else {
      poruka = "Greška pri dodavanju partnera: HTTP " + r.getStatus();
    }
    model.put("poruka", poruka);
  }

  @GET
  @Path("admin/spava")
  @View("spava.jsp")
  @RolesAllowed("admin")
  public void spava(@QueryParam("vrijeme") Long vrijeme) {

    if (vrijeme != null) {
      Response r = servisTvrtka.getSpava(vrijeme);
      String poruka;
      if (r.getStatus() == 200) {
        poruka = "Poslužitelj je spavao " + vrijeme + " ms.";
      } else {
        poruka = "Greška pri spavanju: HTTP " + r.getStatus();
      }
      model.put("poruka", poruka);
    }
  }


  private void dohvatiStatuse() {
    this.model.put("samoOperacija", false);
    var statusT = this.servisTvrtka.headPosluzitelj().getStatus();
    this.model.put("statusT", statusT);
    var statusT1 = this.servisTvrtka.headPosluziteljStatus(1).getStatus();
    this.model.put("statusT1", statusT1);
    var statusT2 = this.servisTvrtka.headPosluziteljStatus(2).getStatus();
    this.model.put("statusT2", statusT2);
  }

}
