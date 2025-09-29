package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import edu.unizg.foi.nwtis.podaci.Jelovnik;

public class JelovnikCache {
  private static final Map<String, Jelovnik> MAP = new HashMap<>();

  public static void addAll(List<Jelovnik> lista) {
    lista.forEach(j -> MAP.put(j.id(), j));
  }

  public static Jelovnik getById(String id) {
    return MAP.get(id);
  }
}
