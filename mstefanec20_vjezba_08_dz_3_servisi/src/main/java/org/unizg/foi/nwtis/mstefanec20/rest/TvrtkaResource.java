package org.unizg.foi.nwtis.mstefanec20.rest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.dao.ObracunDAO;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.dao.PartnerDAO;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Obracun;
import edu.unizg.foi.nwtis.podaci.Partner;
import edu.unizg.foi.nwtis.podaci.PartnerPopis;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("api/tvrtka")
public class TvrtkaResource {

  @Inject
  @ConfigProperty(name = "adresa")
  private String tvrtkaAdresa;
  @Inject
  @ConfigProperty(name = "mreznaVrataKraj")
  private String mreznaVrataKraj;
  @Inject
  @ConfigProperty(name = "mreznaVrataRegistracija")
  private String mreznaVrataRegistracija;
  @Inject
  @ConfigProperty(name = "mreznaVrataRad")
  private String mreznaVrataRad;
  @Inject
  @ConfigProperty(name = "kodZaAdminTvrtke")
  private String kodZaAdminTvrtke;
  @Inject
  @ConfigProperty(name = "kodZaKraj")
  private String kodZaKraj;

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  TvrtkaInfoKlijent infoKlijent;


  @HEAD
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response headPosluzitelj() {
    try (Socket socket = new Socket(tvrtkaAdresa, Integer.parseInt(mreznaVrataRegistracija))) {
      return Response.ok().build();
    } catch (IOException ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * HEAD /status/{id}: provjerava je li dio poslužitelja aktivan ili u pauzi.
   *
   * @param id identifikator dijela (1=registracija, 2=rad)
   * @return 200 ako je aktivan ili u pauzi, inače 204
   */
  @Path("status/{id}")
  @HEAD
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPosluziteljStatus(@PathParam("id") int id) {
    if (id != 1 && id != 2) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }

    String komanda = "STATUS " + this.kodZaAdminTvrtke + " " + id;
    String odgovor = posaljiKomandu(komanda);

    if ("OK 1".equals(odgovor)) {
      return Response.ok().build(); // aktivan => 200
    }
    if ("OK 0".equals(odgovor)) {
      return Response.status(Response.Status.NO_CONTENT).build(); // pauza => 204
    }
    return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build(); // ostalo => 204
  }

  /**
   * HEAD /pauza/{id}: pauzira određeni dio poslužitelja.
   *
   * @param id identifikator dijela (1=registracija, 2=rad)
   * @return 200 ako je uspješno pauzirano, 204 inače
   */
  @Path("pauza/{id}")
  @HEAD
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPosluziteljPauza(@PathParam("id") int id) {
    var status = posaljiKomandu("PAUZA " + this.kodZaAdminTvrtke + " " + id);
    if (status != null) {
      return Response.status(Response.Status.OK).build();
    } else {
      return Response.noContent().build();
    }
  }

  /**
   * HEAD /start/{id}: pokreće ponovno rad određenog dijela poslužitelja.
   *
   * @param id identifikator dijela (1=registracija, 2=rad)
   * @return 200 ako je uspješno pokrenuto, 204 inače
   */
  @Path("start/{id}")
  @HEAD
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPosluziteljStart(@PathParam("id") int id) {
    if (id != 1 && id != 2) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }

    String komanda = "START " + this.kodZaAdminTvrtke + " " + id;
    String odgovor = posaljiKomandu(komanda);

    if (odgovor != null && odgovor.startsWith("OK")) {
      return Response.ok().build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  /**
   * HEAD /kraj: šalje komandu KRAJ na sve dijelove poslužitelja Tvrtke.
   *
   * @return 200 ako je obustava poslužitelja uspješna, 204 inače
   */
  @HEAD
  @Path("kraj")
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPosluziteljKraj() {
    String odgovor = posaljiKomandu("KRAJ " + this.kodZaKraj);
    if (odgovor != null && odgovor.trim().equals("OK")) {
      return Response.ok().build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  @Path("kraj/info")
  @HEAD
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPosluziteljKrajInfo() {
    try (Response odgovor = infoKlijent.getKrajInfo();) {
      return Response.status(odgovor.getStatus()).build();
    } catch (Exception e) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }



  /**
   * GET /partner: vraća JSON listu svih registriranih partnera.
   *
   * @return 200 s listom partnera, 500 ako dođe do pogreške
   */
  @Path("partner")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getPartneri() {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var partnerDAO = new PartnerDAO(vezaBP);
      var partneri = partnerDAO.dohvatiSve(true);
      return Response.ok(partneri).status(Response.Status.OK).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * GET /partner/{id}: vraća JSON podataka o jednom partneru.
   *
   * @param id identifikator partnera
   * @return 200 s partnerom, 404 ako ne postoji, 500 pri pogrešci
   */
  @Path("partner/{id}")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "404", description = "Not Found"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getPartner(@PathParam("id") int id) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var partnerDAO = new PartnerDAO(vezaBP);
      var partner = partnerDAO.dohvati(id, true);
      if (partner != null) {
        return Response.ok(partner).status(Response.Status.OK).build();
      } else {
        return Response.status(Response.Status.NOT_FOUND).build();
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * POST /partner: dodaje novog partnera u bazu.
   *
   * @param partner objekt novog partnera
   * @return 201 ako je kreirano, 409 ako već postoji, 500 pri pogrešci
   */
  @Path("partner")
  @POST
  @Consumes({MediaType.APPLICATION_JSON})
  @Produces({MediaType.APPLICATION_JSON})
  @APIResponses(value = {@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "409", description = "Conflict"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response postPartner(Partner partner) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var partnerDAO = new PartnerDAO(vezaBP);
      var status = partnerDAO.dodaj(partner);
      if (status) {
        return Response.status(Response.Status.CREATED).build();
      } else {
        return Response.status(Response.Status.CONFLICT).build();
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * GET /partner/provjera: vraća liste partnera usklađene s onima na serveru.
   *
   * @return 200 s popisom zajedničkih partnera, 500 inače
   */
  @Path("partner/provjera")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getPartneriProvjera() {
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new PartnerDAO(veza);
      List<Partner> db = dao.dohvatiSve(false);

      List<PartnerPopis> server;
      try (Socket sock = new Socket(tvrtkaAdresa, Integer.parseInt(mreznaVrataRegistracija));
          PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
          BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream()))) {

        out.println("POPIS");
        sock.shutdownOutput();

        String status = in.readLine();
        if (!"OK".equals(status)) {
          throw new IOException("Server status: " + status);
        }
        String json = in.readLine();
        server = List.of(new Gson().fromJson(json, PartnerPopis[].class));
      }

      Set<Integer> ids = server.stream().map(PartnerPopis::id).collect(Collectors.toSet());
      List<Partner> zajednicki = db.stream().filter(p -> ids.contains(p.id())).toList();

      return Response.ok(zajednicki).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  /**
   * GET /jelovnik: dohvaća i spaja jelovnike svih vrsta kuhinja.
   *
   * @return 200 s listom stavki jelovnika, 500 pri pogrešci
   */
  @Path("jelovnik")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getJelovnici() {
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new PartnerDAO(veza);
      List<Partner> partneri = dao.dohvatiSve(false);

      List<String> vrste = partneri.stream().map(Partner::vrstaKuhinje).distinct().toList();

      List<Jelovnik> svi = new ArrayList<>();
      for (String vrsta : vrste) {
        partneri.stream().filter(p -> p.vrstaKuhinje().equals(vrsta)).findFirst().ifPresent(p -> {
          try (Socket sock = new Socket(tvrtkaAdresa, Integer.parseInt(mreznaVrataRad));
              PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
              BufferedReader in =
                  new BufferedReader(new InputStreamReader(sock.getInputStream()))) {

            out.println("JELOVNIK " + p.id() + " " + p.sigurnosniKod());
            String status = in.readLine();
            if (!"OK".equals(status))
              return;
            String json = in.readLine();
            Jelovnik[] niz = new Gson().fromJson(json, Jelovnik[].class);
            svi.addAll(Arrays.asList(niz));

          } catch (IOException ex) {
          }
        });
      }

      return Response.ok(svi).build();

    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * GET /jelovnik/{id} vraća jelovnik partnera.
   *
   * @param idPartnera identifikator partnera
   * @return 200 OK i JSON Jelovnik, 404 ako partner ne postoji, 500 pri bilo kojoj internoj
   *         pogrešci
   */
  @Path("jelovnik/{id}")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "404", description = "Not Found"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getJelovnikPartnera(@PathParam("id") int idPartnera) {

    try (var veza = restConfiguration.dajVezu()) {

      PartnerDAO pDao = new PartnerDAO(veza);
      Partner p = pDao.dohvati(idPartnera, false);
      if (p == null) {
        return Response.status(Response.Status.NOT_FOUND).build();
      }

      try (Socket sock = new Socket(tvrtkaAdresa, Integer.parseInt(mreznaVrataRad));
          PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
          BufferedReader in = new BufferedReader(
              new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

        out.println("JELOVNIK " + p.id() + " " + p.sigurnosniKod());
        String status = in.readLine();
        if (!"OK".equals(status)) {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

        String json = in.readLine();
        Jelovnik[] stavke = new Gson().fromJson(json, Jelovnik[].class);
        return Response.ok(Arrays.asList(stavke)).build();

      } catch (IOException ex) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }

    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  /**
   * GET /kartapica dohvaća karte pića svih registriranih partnera i vraća listu.
   *
   * @return 200 OK i JSON KartaPica ili 500 za pogrešku
   */
  @Path("kartapica")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getKartaPica() {

    try (var veza = restConfiguration.dajVezu()) {

      var pDao = new PartnerDAO(veza);
      List<Partner> partneri = pDao.dohvatiSve(false);
      Map<String, KartaPica> sve = new LinkedHashMap<>();

      for (Partner p : partneri) {
        try (Socket sock = new Socket(tvrtkaAdresa, Integer.parseInt(mreznaVrataRad));
            PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

          out.println("KARTAPIĆA " + p.id() + " " + p.sigurnosniKod());
          String status = in.readLine();
          if (!"OK".equals(status))
            continue;
          String json = in.readLine();
          KartaPica[] niz = new Gson().fromJson(json, KartaPica[].class);
          for (KartaPica kp : niz) {
            sve.putIfAbsent(kp.id(), kp);
          }

        } catch (IOException ignored) {
        }
      }

      return Response.ok(new ArrayList<>(sve.values())).build();

    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  /**
   * POST /obracun: sprema niz obračuna u bazu.
   *
   * @param noviObracuni lista novih obračuna
   * @return 200 OK s potvrdom, 500 pri pogrešci
   */
  @POST
  @Path("obracun")
  @APIResponses(value = {@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public Response postObracun(Obracun[] noviObracuni) {
    // 1) pohrani nove obračune u bazu
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new ObracunDAO(veza);
      boolean uspjeh = dao.dodajSve(noviObracuni);
      if (!uspjeh) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    // 2) obavijesti klijentski WS endpoint
    Response wsResp;
    try {
      wsResp = infoKlijent.getObracunInfo();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
    if (wsResp.getStatus() != 200) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    // 3) vrati CREATED
    return Response.status(Response.Status.CREATED).build();
  }

  /**
   * GET /obracun: vraća sve obračune ili one unutar zadanog vremenskog raspona.
   *
   * @param od početno vrijeme (ms), može biti null
   * @param do kraj vremena (ms), može biti null
   * @return 200 s popisom obračuna, 500 pri pogrešci
   */
  @Path("obracun")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getObracuni(@jakarta.ws.rs.QueryParam("od") Long od,
      @jakarta.ws.rs.QueryParam("do") Long doV) {
    try (var vezaBP = restConfiguration.dajVezu()) {
      var dao = new ObracunDAO(vezaBP);
      var obracuni = dao.dohvatiSve(od, doV);
      return Response.ok(obracuni).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * GET /obracun/jelo: vraća samo obračune za jela unutar vremenskog raspona.
   *
   * @see #getObracuni(Long, Long)
   */
  @Path("obracun/jelo")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getObracuniJela(@jakarta.ws.rs.QueryParam("od") Long od,
      @jakarta.ws.rs.QueryParam("do") Long doV) {
    try (var vezaBP = restConfiguration.dajVezu()) {
      var dao = new ObracunDAO(vezaBP);
      var obracuni = dao.dohvatiJela(od, doV);
      return Response.ok(obracuni).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * GET /obracun/pice: vraća samo obračune za pića unutar vremenskog raspona.
   *
   * @see #getObracuni(Long, Long)
   */
  @Path("obracun/pice")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getObracuniPice(@jakarta.ws.rs.QueryParam("od") Long od,
      @jakarta.ws.rs.QueryParam("do") Long doV) {
    try (var vezaBP = restConfiguration.dajVezu()) {
      var dao = new ObracunDAO(vezaBP);
      var obracuni = dao.dohvatiPice(od, doV);
      return Response.ok(obracuni).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * GET /obracun/{id}: vraća obračune za konkretnog partnera unutar vremenskog raspona.
   *
   * @param id identifikator partnera
   * @see #getObracuni(Long, Long)
   */
  @Path("obracun/{id}")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getObracuniZaPartnera(@PathParam("id") int id,
      @jakarta.ws.rs.QueryParam("od") Long od, @jakarta.ws.rs.QueryParam("do") Long doV) {
    try (var vezaBP = restConfiguration.dajVezu()) {
      var dao = new ObracunDAO(vezaBP);
      var obracuni = dao.dohvatiZaPartnera(id, od, doV);
      return Response.ok(obracuni).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * POST /obracun/ws: šalje niz obračuna i istovremeno obavještava partnera.
   *
   * @param noviObracuni lista obračuna koje treba pohraniti i poslati
   * @return 200 OK ako je sve uspješno, 409 za konflikt, 500 pri pogrešci
   */
  @POST
  @Path("obracun/ws")
  @APIResponses(value = {@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public Response postObracunWS(Obracun[] noviObracuni) {
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new ObracunDAO(veza);
      boolean pohranjeno = dao.dodajSve(noviObracuni);
      if (!pohranjeno) {
        return Response.status(Response.Status.CONFLICT).build();
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    try (Response odg = infoKlijent.getObracunInfo()) {
      // ako klijent ne odgovori 200, ne prekidamo – bilježimo u logu
      if (odg.getStatus() != 200) {
        System.err.println("infoKlijent.getObracunInfo() vratio HTTP " + odg.getStatus());
      }
    } catch (Exception e) {
      System.err.println("Greška pri pozivu klijenta za WS info: " + e);
    }

    int partnerId = noviObracuni[0].partner();
    String sigKod;
    try (var veza = restConfiguration.dajVezu()) {
      var p = new PartnerDAO(veza).dohvati(partnerId, false);
      if (p == null) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }
      sigKod = p.sigurnosniKod();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    try (Socket sock = new Socket(tvrtkaAdresa, Integer.parseInt(mreznaVrataRad));
        PrintWriter out =
            new PrintWriter(new OutputStreamWriter(sock.getOutputStream(), "utf8"), true);
        BufferedReader in =
            new BufferedReader(new InputStreamReader(sock.getInputStream(), "utf8"))) {

      out.println("OBRAČUNWS " + partnerId + " " + sigKod);
      out.println(new Gson().toJson(noviObracuni));
      out.flush();
      sock.shutdownOutput();

      String odgovor = in.readLine();
      if ("OK".equals(odgovor)) {
        return Response.status(Response.Status.CREATED).build();
      } else {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }
    } catch (IOException ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  /**
   * GET /spava: REST endpoint za spavanje servera zadan broj milisekundi.
   *
   * @param vrijeme trajanje spavanja u ms (>=0)
   * @return 200 OK s porukom, 400 za neispravan parametar, 500 pri prekidu
   */
  @Path("spava")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "400", description = "Nedostaje ili neispravan parametar"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response spavaREST(@jakarta.ws.rs.QueryParam("vrijeme") Long vrijeme) {
    if (vrijeme == null || vrijeme < 0) {
      return Response.status(Response.Status.BAD_REQUEST).build();
    }

    try {
      Thread.sleep(vrijeme);
      return Response.ok("Spavano " + vrijeme + " ms").build();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  /**
   * Pomoćna metoda za slanje komande na kontrolni socket poslužitelja Tvrtke.
   *
   * @param komanda tekstualna komanda (npr. "STATUS …", "KRAJ …")
   * @return odgovor u jednom retku ili null
   */
  private String posaljiKomandu(String komanda) {
    try {
      var mreznaUticnica = new Socket(this.tvrtkaAdresa, Integer.parseInt(this.mreznaVrataKraj));
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      out.write(komanda + "\n");
      out.flush();
      mreznaUticnica.shutdownOutput();
      var linija = in.readLine();
      mreznaUticnica.shutdownInput();
      mreznaUticnica.close();
      return linija;
    } catch (IOException e) {
    }
    return null;
  }
}
