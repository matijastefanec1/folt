package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3;

import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import edu.unizg.foi.nwtis.podaci.Narudzba;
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
@RegisterRestClient(configKey = "klijentPartner")
public interface ServisPartnerKlijent {


  /** HEAD /api/partner – provjera radi li poslužitelj. */
  @HEAD
  Response headPosluzitelj();



  /** GET /api/partner – lista svih partnera. */
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  Response getPartneri();

  /** GET /api/partner/{id} – detalji jednog partnera. */
  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  Response getPartner(@PathParam("id") int id);


  @POST
  @Path("korisnik")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.TEXT_PLAIN)
  Response postKorisnik(String jsonKorisnik);

  @GET
  @Path("jelovnik")
  @Produces(MediaType.APPLICATION_JSON)
  List<Jelovnik> getJelovnik(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @GET
  @Path("kartapica")
  @Produces(MediaType.APPLICATION_JSON)
  List<KartaPica> getKartaPica(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @POST
  @Path("narudzba")
  Response postNarudzba(@HeaderParam("korisnik") String k, @HeaderParam("lozinka") String l);

  @POST
  @Path("jelo")
  @Consumes(MediaType.APPLICATION_JSON)
  Response postJelo(@HeaderParam("korisnik") String k, @HeaderParam("lozinka") String l,
      Narudzba narudzba);

  @POST
  @Path("pice")
  @Consumes(MediaType.APPLICATION_JSON)
  Response postPice(@HeaderParam("korisnik") String k, @HeaderParam("lozinka") String l,
      Narudzba narudzba);

  @POST
  @Path("racun")
  @Produces({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
  Response postRacun(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @GET
  @Path("narudzba")
  @Produces(MediaType.APPLICATION_JSON)
  List<Narudzba> getNarudzba(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @GET
  @Path("spava")
  @Produces(MediaType.TEXT_PLAIN)
  Response spava(@HeaderParam("korisnik") String korisnik, @HeaderParam("lozinka") String lozinka,
      @QueryParam("vrijeme") Long vrijeme);


  @GET
  @Path("korisnik")
  @Produces(MediaType.APPLICATION_JSON)
  List<Korisnik> getKorisnici();

  @GET
  @Path("korisnik/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  Korisnik getKorisnik(@PathParam("id") String id);

  @HEAD
  @Path("status/{id}")
  Response headStatus(@PathParam("id") int id);

  @HEAD
  @Path("pauza/{id}")
  Response headPauza(@PathParam("id") int id);

  @HEAD
  @Path("start/{id}")
  Response headStart(@PathParam("id") int id);

  @HEAD
  @Path("kraj")
  Response headKraj();



}
