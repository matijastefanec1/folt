package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Bean za čuvanje globalnih statistika aplikacije: - ukupni broj obračuna, - trenutni broj
 * otvorenih narudžbi po partneru, - broj plaćenih računa po partneru.
 */
@ApplicationScoped
public class GlobalniPodaci {
  /** Ukupan broj zaprimljenih obračuna. */
  private int brojObracuna;
  /** Broj otvorenih narudžbi, ključ = partnerId, vrijednost = count. */
  private Map<Integer, Integer> brojOtvorenihNarudzbi = new ConcurrentHashMap<>();
  /** Broj plaćenih računa, ključ = partnerId, vrijednost = count. */
  private Map<Integer, Integer> brojRacuna = new ConcurrentHashMap<>();

  /**
   * Dohvat ukupnog broja zaprimljenih obračuna.
   * 
   * @return broj obračuna
   */
  public int getBrojObracuna() {
    return brojObracuna;
  }

  /**
   * Postavi ukupni broj zaprimljenih obračuna.
   * 
   * @param brojObracuna novi broj obračuna
   */
  public void setBrojObracuna(int brojObracuna) {
    this.brojObracuna = brojObracuna;
  }

  /** Povećava ukupan broj zaprimljenih obračuna za 1. */
  public void incBrojObracuna() {
    brojObracuna++;
  }

  /**
   * Dohvat broja otvorenih narudžbi za partnera.
   * 
   * @param partnerId identifikator partnera
   * @return broj otvorenih narudžbi (ili 0 ako ih nema)
   */
  public int getOtvorene(int partnerId) {
    return brojOtvorenihNarudzbi.getOrDefault(partnerId, 0);
  }

  /**
   * Povećava broj otvorenih narudžbi za partnera za 1.
   * 
   * @param partnerId identifikator partnera
   */
  public void incOtvorene(int partnerId) {
    brojOtvorenihNarudzbi.merge(partnerId, 1, Integer::sum);
  }

  /**
   * Smanjuje broj otvorenih narudžbi za partnera za 1, ali ne dozvoljava negativne vrijednosti.
   * 
   * @param partnerId identifikator partnera
   */
  public void decOtvorene(int partnerId) {
    brojOtvorenihNarudzbi.compute(partnerId, (id, cnt) -> {
      if (cnt == null || cnt <= 1) {
        return 0;
      }
      return cnt - 1;
    });
  }

  /**
   * Dohvat broja plaćenih računa za partnera.
   * 
   * @param partnerId identifikator partnera
   * @return broj plaćenih računa (ili 0 ako ih nema)
   */
  public int getRacuni(int partnerId) {
    return brojRacuna.getOrDefault(partnerId, 0);
  }

  /**
   * Povećava broj plaćenih računa za partnera za 1.
   * 
   * @param partnerId identifikator partnera
   */
  public void incRacuni(int partnerId) {
    brojRacuna.merge(partnerId, 1, Integer::sum);
  }
}
