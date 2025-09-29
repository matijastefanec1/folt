package org.unizg.foi.nwtis.mstefanec20.rest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.dao.KorisnikDAO;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import edu.unizg.foi.nwtis.podaci.Narudzba;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("api/partner")
public class PartnerResource {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @ConfigProperty(name = "adresaPartner")
  private String partnerAdresa;

  @Inject
  @ConfigProperty(name = "mreznaVrataRadPartner")
  private int partnerPortRad;
  @Inject
  @ConfigProperty(name = "mreznaVrataKrajPartner")
  private int partnerPortKraj;
  @Inject
  @ConfigProperty(name = "kodZaAdminPartnera")
  private String kodZaAdminPartnera;

  @Inject
  @ConfigProperty(name = "kodZaKraj")
  private String kodZaKraj;
  @Inject
  @ConfigProperty(name = "idPartner")
  private int idPartner;

  private final Gson gson = new Gson();

  /**
   * Provjerava dostupnost partner–servisa (HEAD /api/partner).
   *
   * @return 200 OK ako je servis dostupan, 500 inače
   */
  @HEAD
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  public Response headPartner() {
    try (Socket sock = new Socket(partnerAdresa, partnerPortRad)) {
      return Response.ok().build();
    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Provjerava status dijela servisa (HEAD /status/{id}).
   *
   * @param id broj dijela (samo 1 je valjan)
   * @return 200 OK ako je dio aktivan, 204 inače
   */
  @Path("status/{id}")
  @HEAD
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headStatusPartner(@PathParam("id") int id) {
    if (id != 1) {
      return Response.noContent().build();
    }

    String komanda = "STATUS " + kodZaAdminPartnera + " " + id;
    try (Socket socket = new Socket(partnerAdresa, partnerPortKraj);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

      out.println(komanda);
      String odgovor = in.readLine();

      if ("OK 0".equals(odgovor) || "OK 1".equals(odgovor)) {
        return Response.ok().build();
      } else {
        return Response.noContent().build();
      }

    } catch (IOException ex) {
      return Response.noContent().build();
    }
  }

  /**
   * Stavlja prijem narudžbi u pauzu ili ga uklanja iz pauze (HEAD /pauza/{id}).
   *
   * @param id broj dijela (samo 1 je valjan)
   * @return 200 OK ako je komanda prihvaćena, 204 inače
   */
  @Path("pauza/{id}")
  @HEAD
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPartnerPauza(@PathParam("id") int id) {
    if (id != 1) {
      return Response.noContent().build();
    }
    String kom = "PAUZA " + kodZaAdminPartnera + " " + id;
    String resp = posaljiKomandu(kom);
    if (resp != null) {
      return Response.ok().build();
    } else {
      return Response.noContent().build();
    }
  }

  /**
   * Pokreće ili nastavlja prijem narudžbi (HEAD /start/{id}).
   *
   * @param id broj dijela (samo 1 je valjan)
   * @return 200 OK ako je komanda prihvaćena, 204 inače
   */
  @Path("start/{id}")
  @HEAD
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPartnerStart(@PathParam("id") int id) {
    if (id != 1) {
      return Response.noContent().build();
    }
    String kom = "START " + kodZaAdminPartnera + " " + id;
    String resp = posaljiKomandu(kom);
    if (resp != null && resp.startsWith("OK")) {
      return Response.ok().build();
    } else {
      return Response.noContent().build();
    }
  }

  /**
   * Zaustavlja partner–servis (HEAD /kraj).
   *
   * @return 200 OK ako je uspješno poslano, 204 inače
   */
  @Path("kraj")
  @HEAD
  @Produces(MediaType.TEXT_PLAIN)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "204", description = "No Content")})
  public Response headPartnerKraj() {
    String kom = "KRAJ " + kodZaKraj;
    String resp = posaljiKomandu(kom);
    if ("OK".equals(resp)) {
      return Response.ok().build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  /**
   * Dohvaća jelovnik za korisnika preko partner servisa.
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @return 200 OK + JSON jelovnika ili 401/500 u slučaju pogreške
   */
  @Path("jelovnik")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getJelovnik(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {

    try (var veza = restConfiguration.dajVezu()) {
      KorisnikDAO kdao = new KorisnikDAO(veza);
      Korisnik k = kdao.dohvati(korisnik, lozinka, true);
      if (k == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println("JELOVNIK " + korisnik);
      sock.shutdownOutput();

      String status = in.readLine();
      if (!"OK".equals(status)) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }

      String json = in.readLine();
      Jelovnik[] niz = gson.fromJson(json, Jelovnik[].class);
      List<Jelovnik> jelovnik = Arrays.asList(niz);

      return Response.ok(jelovnik).build();

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  /**
   * Dohvaća kartu pića za korisnika preko partner–servisa.
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @return 200 OK + JSON karte ili 401/500 u slučaju pogreške
   */
  @Path("kartapica")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getKartaPica(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {

    try (var veza = restConfiguration.dajVezu()) {
      KorisnikDAO kdao = new KorisnikDAO(veza);
      Korisnik k = kdao.dohvati(korisnik, lozinka, true);
      if (k == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println("KARTAPIĆA " + korisnik);
      sock.shutdownOutput();

      String status = in.readLine();
      if (!"OK".equals(status)) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }

      String json = in.readLine();
      KartaPica[] niz = gson.fromJson(json, KartaPica[].class);
      List<KartaPica> karta = Arrays.asList(niz);

      return Response.ok(karta).build();

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Dohvaća stanje narudžbe (STANJE).
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @return 200 OK + JSON stavki ili 401/500 u slučaju pogreške
   */
  @Path("narudzba")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getNarudzba(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {

    try (var veza = restConfiguration.dajVezu()) {
      KorisnikDAO kdao = new KorisnikDAO(veza);
      Korisnik k = kdao.dohvati(korisnik, lozinka, true);
      if (k == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println("STANJE " + korisnik);
      sock.shutdownOutput();

      String status = in.readLine();
      if (!"OK".equals(status)) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }

      String json = in.readLine();
      Narudzba[] niz = gson.fromJson(json, Narudzba[].class);
      List<Narudzba> stavke = Arrays.asList(niz);

      return Response.ok(stavke).build();

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Pokreće novu narudžbu (POST NARUDŽBA).
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @return 201 Created, 409 Conflict ili 500 Internal Server Error
   */
  @Path("narudzba")
  @POST
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "409", description = "Conflict"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response postNarudzba(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {

    try (var veza = restConfiguration.dajVezu()) {
      var kdao = new KorisnikDAO(veza);
      if (kdao.dohvati(korisnik, lozinka, true) == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println("NARUDŽBA " + korisnik);
      sock.shutdownOutput();

      String odgovor = in.readLine();
      if ("OK".equals(odgovor)) {
        return Response.status(Response.Status.CREATED).build();
      }
      if (odgovor != null && odgovor.startsWith("ERROR 44")) {
        return Response.status(Response.Status.CONFLICT).build();
      }

      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Dodaje jelo u narudžbu (POST JELO).
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @param req ID jela i količina
   * @return 201 Created, 409 Conflict ili 500 Internal Server Error
   */
  @Path("jelo")
  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "409", description = "Conflict"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response postJelo(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka, Narudzba narudzba) {

    try (var veza = restConfiguration.dajVezu()) {
      KorisnikDAO kdao = new KorisnikDAO(veza);
      Korisnik k = kdao.dohvati(korisnik, lozinka, true);
      if (k == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    String komanda = String.format("JELO %s %s %s", korisnik, narudzba.id(), narudzba.kolicina());
    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println(komanda);
      sock.shutdownOutput();

      String odgovor = in.readLine();
      if ("OK".equals(odgovor)) {
        return Response.status(Response.Status.CREATED).build();
      }
      if (odgovor != null && odgovor.startsWith("ERROR")) {
        return Response.status(Response.Status.CONFLICT).build();
      }
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Dodaje piće u narudžbu (POST PIĆE).
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @param req ID pića i količina
   * @return 201 Created, 409 Conflict ili 500 Internal Server Error
   */
  @Path("pice")
  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "409", description = "Conflict"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response postPice(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka, Narudzba narudzba) {

    try (var veza = restConfiguration.dajVezu()) {
      var kdao = new KorisnikDAO(veza);
      var k = kdao.dohvati(korisnik, lozinka, true);
      if (k == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    String komanda = String.format("PIĆE %s %s %s", korisnik, narudzba.id(), narudzba.kolicina());
    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println(komanda);
      sock.shutdownOutput();

      String odgovor = in.readLine();
      if ("OK".equals(odgovor)) {
        return Response.status(Response.Status.CREATED).build();
      }
      if (odgovor != null && odgovor.startsWith("ERROR")) {
        return Response.status(Response.Status.CONFLICT).build();
      }
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Zatvara narudžbu i vraća obračun (POST RAČUN).
   *
   * @param korisnik korisničko ime
   * @param lozinka lozinka
   * @return 201 Created + JSON obračuna ili 409/500 u slučaju pogreške
   */
  @Path("racun")
  @POST
  @Produces({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
  @APIResponses({@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "401", description = "Unauthorized"),
      @APIResponse(responseCode = "409", description = "Conflict"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response postRacun(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {

    try (var veza = restConfiguration.dajVezu()) {
      var kdao = new KorisnikDAO(veza);
      if (kdao.dohvati(korisnik, lozinka, true) == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    String komanda = "RAČUN " + korisnik;
    try (Socket sock = new Socket(partnerAdresa, partnerPortRad);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8))) {

      out.println(komanda);
      sock.shutdownOutput();

      String odgovor = in.readLine();
      if (odgovor == null) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }
      if (odgovor.startsWith("ERROR")) {
        if (odgovor.startsWith("ERROR 43")) {
          return Response.status(Response.Status.CONFLICT).entity(odgovor).build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(odgovor).build();
      }

      String json = in.readLine();
      if (json != null && !json.isBlank()) {
        var obracunNiz = gson.fromJson(json, edu.unizg.foi.nwtis.podaci.Obracun[].class);
        var listaObracuna = List.of(obracunNiz);
        return Response.status(Response.Status.CREATED).entity(listaObracuna).build();
      } else {
        return Response.status(Response.Status.CREATED).build();
      }

    } catch (IOException e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Dohvaća sve korisnike (GET /korisnik).
   *
   * @return 200 OK + JSON liste korisnika ili 500 Internal Server Error
   */
  @Path("korisnik")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getKorisnici() {
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new KorisnikDAO(veza);
      List<Korisnik> svi =
          dao.dohvatiSve().stream().map(Korisnik::korisnikBezLozinke).collect(Collectors.toList());
      return Response.ok(svi).build();
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Dohvaća jednog korisnika po korisničkom imenu (GET /korisnik/{id}).
   *
   * @param korisnickoIme korisničko ime
   * @return 200 OK + JSON korisnika ili 404/500 u slučaju pogreške
   */
  @Path("korisnik/{id}")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "404", description = "Not Found"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response getKorisnik(@PathParam("id") String korisnickoIme) {
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new KorisnikDAO(veza);
      Korisnik k = dao.dohvati(korisnickoIme, "", false);
      if (k == null) {
        return Response.status(Response.Status.NOT_FOUND).build();
      }
      return Response.ok(k.korisnikBezLozinke()).build();
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Dodaje novog korisnika (POST /korisnik).
   *
   * @param novi objekt Korisnik
   * @return 201 Created ili 409 Conflict ili 500 Internal Server Error
   */
  @Path("korisnik")
  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.TEXT_PLAIN)
  @APIResponses({@APIResponse(responseCode = "201", description = "Created"),
      @APIResponse(responseCode = "409", description = "Conflict"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response postKorisnik(Korisnik novi) {
    try (var veza = restConfiguration.dajVezu()) {
      var dao = new KorisnikDAO(veza);
      boolean uspjeh = dao.dodaj(novi);
      if (uspjeh) {
        return Response.status(Response.Status.CREATED).build();
      } else {
        return Response.status(Response.Status.CONFLICT).build();
      }
    } catch (Exception ex) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Pauzira izvršavanje ili ga nastavlja (GET /spava).
   *
   * @param vrijeme trajanje u ms
   * @return 200 OK + poruka ili 400/500 u slučaju pogreške
   */
  @Path("spava")
  @GET
  @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
  @APIResponses({@APIResponse(responseCode = "200", description = "OK"),
      @APIResponse(responseCode = "500", description = "Internal Server Error")})
  public Response spavaPartner(@QueryParam("vrijeme") Long vrijeme) {
    if (vrijeme == null || vrijeme < 0) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

    String komanda = "SPAVA " + kodZaAdminPartnera + " " + vrijeme;
    String odgovor = posaljiKomandu(komanda);
    if ("OK".equals(odgovor)) {
      return Response.ok().build();
    } else {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  /**
   * Pomoćna metoda: šalje arbitrarni tekstualni komandu partner–servisu.
   *
   * @param komanda tekst naredbe
   * @return prvi red odgovora ili null u slučaju IO pogreške
   */
  private String posaljiKomandu(String komanda) {
    try (Socket sock = new Socket(partnerAdresa, partnerPortKraj);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(sock.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(sock.getOutputStream(), StandardCharsets.UTF_8), true)) {

      out.write(komanda + "\n");
      out.flush();
      sock.shutdownOutput();

      String odgovor = in.readLine();

      return odgovor;
    } catch (IOException e) {
      return null;
    }
  }

}
