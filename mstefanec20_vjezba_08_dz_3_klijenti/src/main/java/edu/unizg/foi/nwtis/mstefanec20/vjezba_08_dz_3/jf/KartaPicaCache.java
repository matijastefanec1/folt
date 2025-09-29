package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import edu.unizg.foi.nwtis.podaci.KartaPica;

public class KartaPicaCache {
  private static final Map<String, KartaPica> MAP = new HashMap<>();

  public static void addAll(List<KartaPica> lista) {
    lista.forEach(j -> MAP.put(j.id(), j));
  }

  public static KartaPica getById(String id) {
    return MAP.get(id);
  }
}
