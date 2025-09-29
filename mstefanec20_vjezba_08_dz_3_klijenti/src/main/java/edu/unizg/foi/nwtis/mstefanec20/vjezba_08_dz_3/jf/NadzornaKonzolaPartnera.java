package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ServisPartnerKlijent;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;


@Named
@ApplicationScoped
public class NadzornaKonzolaPartnera implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;


  /** Koliko dijelova nadziremo (1 po defaultu). */
  @Inject
  @ConfigProperty(name = "brojDijelovaPartner", defaultValue = "1")
  private Integer brojDijelova;


  @Inject
  @RestClient
  private ServisPartnerKlijent klijent;


  private final Map<Integer, Boolean> statusi = new ConcurrentHashMap<>();
  private List<Integer> ids;


  @PostConstruct
  private void init() {
    ids = new ArrayList<>();
    for (int i = 1; i <= brojDijelova; i++)
      ids.add(i);
    osvjeziStatuse();
  }


  /** Dohvaća status za sve dijelove. */
  public void osvjeziStatuse() {
    ids.forEach(id -> {
      try (Response r = klijent.headStatus(id)) {
        statusi.put(id, r.getStatus() == Response.Status.OK.getStatusCode());
      } catch (Exception ex) {
        statusi.put(id, false);
      }
    });
  }

  /** PAUZA za dio. */
  public void pauzirajDio(Integer id) {
    try (Response r = klijent.headPauza(id)) {
    } catch (Exception ignored) {
    }
    osvjeziStatuse();
  }

  /** START za dio. */
  public void startDio(Integer id) {
    try (Response r = klijent.headStart(id)) {
    } catch (Exception ignored) {
    }
    osvjeziStatuse();
  }

  /** KRAJ za cijeli Partner poslužitelj. */
  public void krajPosluzitelj() {
    try (Response r = klijent.headKraj()) {
    } catch (Exception ignored) {
    }
    osvjeziStatuse();
  }


  public List<Integer> getIds() {
    return ids;
  }

  public String tekstStatus(Integer id) {
    return statusi.getOrDefault(id, false) ? "RADI" : "NE RADI";
  }

  public String boja(Integer id) {
    return statusi.getOrDefault(id, false) ? "boja-zeleno" : "boja-crveno";
  }
}
