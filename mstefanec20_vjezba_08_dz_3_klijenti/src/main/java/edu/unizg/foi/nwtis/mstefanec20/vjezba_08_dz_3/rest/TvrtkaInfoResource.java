package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.rest;

import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.metrics.annotation.Timed;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.GlobalniPodaci;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ws.WebSocketTvrtka;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("nwtis/v1/api/tvrtka")
public class TvrtkaInfoResource {
  @Path("kraj/info")
  @GET
  @Operation(summary = "Infromacija o zaustavljanju posluzitelja tvrtka")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "204", description = "Pogrešna operacija")})
  @Counted(name = "brojZahtjeva_krajInfo", description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_getPosluziteljKrajInfo", description = "Vrijeme trajanja metode")
  public Response getPosluziteljKrajInfo() {
    WebSocketTvrtka.send("KRAJ");
    return Response.status(Response.Status.OK).build();
  }

  @Path("kraj/info")
  @HEAD
  public Response headPosluziteljKrajInfo() {
    WebSocketTvrtka.send("KRAJ");
    return Response.ok().build();
  }


  @Path("obracun/ws")
  @GET
  @Operation(summary = "Infromacija o novom obračunu")
  @APIResponses({@APIResponse(responseCode = "200", description = "OK")})
  @Counted(name = "brojZahtjeva_getObracunWs",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_getObracunWs", description = "Vrijeme trajanja metode")
  public Response getObracunWs() {
    GlobalniPodaci gp = CDI.current().select(GlobalniPodaci.class).get();
    gp.incBrojObracuna();
    WebSocketTvrtka.send("");
    return Response.ok().build();
  }
}
