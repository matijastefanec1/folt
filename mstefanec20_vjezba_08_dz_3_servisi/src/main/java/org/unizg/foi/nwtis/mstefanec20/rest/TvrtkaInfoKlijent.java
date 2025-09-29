package org.unizg.foi.nwtis.mstefanec20.rest;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("api/tvrtka")
@RegisterRestClient(configKey = "klijentTvrtkaInfo")
public interface TvrtkaInfoKlijent {

  @GET
  @Path("kraj/info")
  Response getKrajInfo();

  @GET
  @Path("obracun/ws")
  Response getObracunInfo();
}
