package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import edu.unizg.foi.nwtis.konfiguracije.Konfiguracija;
import edu.unizg.foi.nwtis.konfiguracije.KonfiguracijaApstraktna;
import edu.unizg.foi.nwtis.konfiguracije.NeispravnaKonfiguracija;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Narudzba;
import edu.unizg.foi.nwtis.podaci.Obracun;

/**
 * Klasa PosluziteljPartner.
 */
public class PosluziteljPartner {

  /** Konfiguracijski podaci. */
  private Konfiguracija konfig;

  /** jelovnik. */
  private Map<String, Jelovnik> jelovnik = new ConcurrentHashMap<>();

  /** karta pica. */
  private Map<String, KartaPica> kartaPica = new ConcurrentHashMap<>();

  /** otvorene narudzbe. */
  private Map<String, List<Narudzba>> otvoreneNarudzbe = new ConcurrentHashMap<>();

  /** placene narudzbe. */
  private List<Narudzba> placeneNarudzbe = new java.util.ArrayList<>();


  /** kraj */
  private AtomicBoolean kraj = new AtomicBoolean(false);

  /** pauza za prijem zahtjeva kupaca. */
  private AtomicBoolean pauzaKupaca = new AtomicBoolean(false);

  /** broj obradjenih narudzbi. */
  private int brojObradjenihNarudzbi = 0;

  private ExecutorService executor;

  private ServerSocket dataServer;
  private ServerSocket controlServer;


  /**
   * Glavna metoda.
   *
   * @param args argumenti
   */
  public static void main(String[] args) {

    if (args.length == 0 || args.length > 2) {
      return;
    }

    PosluziteljPartner partner = new PosluziteljPartner();
    String nazivDatoteke = args[0];

    if (!partner.ucitajKonfiguraciju(nazivDatoteke)) {
      return;
    }


    if (args.length == 1) {
      partner.obradiRegistraciju();
      return;
    }

    var linija = args[1].trim();

    if (linija.equalsIgnoreCase("KRAJ")) {
      partner.posaljiKraj();
    } else if (linija.equalsIgnoreCase("PARTNER")) {
      partner.pokreniPartnerPosluzitelj();
    } else {
      System.out.println("Nepoznata komanda: " + linija);
    }
  }

  /**
   * Učita konfiguraciju iz zadane datoteke.
   *
   * @param nazivDatoteke putanja do konfiguracijske datoteke (txt|xml|bin|json)
   * @return {@code true} ako je konfiguracija uspješno učitana, inače {@code false}
   */
  private boolean ucitajKonfiguraciju(String nazivDatoteke) {
    try {
      this.konfig = KonfiguracijaApstraktna.preuzmiKonfiguraciju(nazivDatoteke);
      return true;
    } catch (NeispravnaKonfiguracija ex) {
    }
    return false;
  }

  /**
   * Pokreće poslužitelj za kupce:
   * <ul>
   * <li>preuzima jelovnik i kartu pića od poslužitelja Tvrtke,</li>
   * <li>pokreće virtualne dretve koje prihvaćaju zahtjeve kupaca,</li>
   * <li>obrađuje zahtjeve dok se ne postavi zastavica za kraj rada.</li>
   * </ul>
   */
  private void pokreniPartnerPosluzitelj() {
    int port = Integer.parseInt(konfig.dajPostavku("mreznaVrata"));
    int portKraj = Integer.parseInt(konfig.dajPostavku("mreznaVrataKrajPartner"));
    int brojCekaca = Integer.parseInt(konfig.dajPostavku("brojCekaca"));
    int pauza = Integer.parseInt(konfig.dajPostavku("pauzaDretve"));

    String id = konfig.dajPostavku("id");
    String sigKod = konfig.dajPostavku("sigKod");
    if (id == null || sigKod == null) {
      return;
    }

    boolean jelovnikUcitani = preuzmiJelovnik(id, sigKod);

    boolean kartaUcitana = preuzmiKartuPica(id, sigKod);

    if (!jelovnikUcitani || !kartaUcitana) {
      return;
    }

    var builder = Thread.ofVirtual();
    var factory = builder.factory();
    this.executor = Executors.newThreadPerTaskExecutor(factory);

    try {
      dataServer = new ServerSocket(port, brojCekaca);
      controlServer = new ServerSocket(portKraj, brojCekaca);
    } catch (IOException e) {
      return;
    }

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      kraj.set(true);
      try {
        dataServer.close();
        controlServer.close();
      } catch (IOException ignored) {
      }
    }));

    executor.submit(() -> pokreniPosluziteljKrajPartner());

    while (!kraj.get() && !Thread.currentThread().isInterrupted()) {
      try {
        Socket uticnica = dataServer.accept();
        executor.submit(() -> odrediKomandu(uticnica));
        Thread.sleep(pauza);
      } catch (IOException e) {
        if (kraj.get()) {
          break;
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
      }
    }

    try {
      dataServer.close();
    } catch (IOException ignored) {
    }
    try {
      controlServer.close();
    } catch (IOException ignored) {
    }

    executor.shutdown();
    try {
      if (!executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
        executor.shutdownNow();
      }
    } catch (InterruptedException e) {
      executor.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }


  /** Pokrece kontrolni server partnera za komande KRAJ/OSVJEŽI/STATUS/PAUZA/START/SPAVA. */
  private void pokreniPosluziteljKrajPartner() {
    while (!kraj.get()) {
      try {
        Socket s = controlServer.accept();
        executor.submit(() -> odrediKomanduKrajPartner(s));
      } catch (IOException e) {
        if (kraj.get()) {
          break;
        }
      }
    }
  }

  /**
   * Čita i dispatcha kontrolnu komandu: parsira prvu riječ i poziva odgovarajuću obradu ili vraća
   * ERROR.
   */
  private void odrediKomanduKrajPartner(Socket s) {
    try (
        BufferedReader in =
            new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
      String linija = in.readLine();
      if (linija == null || linija.isBlank()) {
        out.write("ERROR 60 - Format komande nije ispravan\n");
      } else {
        String[] dijelovi = linija.trim().split("\\s+");
        switch (dijelovi[0]) {
          case "KRAJ" -> obradiKrajPartner(dijelovi, out);
          case "OSVJEŽI" -> obradiOsvjeziPartner(dijelovi, out);
          case "STATUS" -> obradiStatusPartner(dijelovi, out);
          case "PAUZA" -> obradiPauzaPartner(dijelovi, out);
          case "START" -> obradiStartPartner(dijelovi, out);
          case "SPAVA" -> obradiSpavaPartner(dijelovi, out);


          default -> out.write("ERROR 60 - Format komande nije ispravan\n");
        }
      }
      out.flush();
    } catch (IOException e) {
    } finally {
      try {
        s.close();
      } catch (IOException ignored) {
      }
    }
  }

  /**
   * Obrada KRAJ komande: provjera formata i koda, postavljanje zastavice kraj ili ERROR 60/61.
   */
  private void obradiKrajPartner(String[] dijelovi, PrintWriter out) {
    boolean ispravnaKomanda = false;
    if (dijelovi.length != 2) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
    } else if (!dijelovi[1].equals(konfig.dajPostavku("kodZaKraj"))) {
      out.write("ERROR 61 - Neispravan kodZaKraj\n");
    } else {
      out.write("OK\n");
      out.flush();
      try {
        Thread.sleep(100);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }

      ispravnaKomanda = true;
      kraj.set(true);
    }
    out.flush();

    if (ispravnaKomanda) {
      try {
        dataServer.close();
        controlServer.close();
      } catch (IOException ignored) {
      }
    }
  }

  /**
   * Obrada OSVJEŽI komande: provjera koda i pauze, preuzimanje jelovnika/karte pića ili ERROR
   * 48/61/69.
   */
  private void obradiOsvjeziPartner(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 2) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    String kod = dijelovi[1];
    if (!kod.equals(konfig.dajPostavku("kodZaAdminPartnera"))) {
      out.write("ERROR 61 - Neispravan kodZaAdminPartnera\n");
    } else if (pauzaKupaca.get()) {
      out.write("ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n");
    } else {
      String id = konfig.dajPostavku("id");
      String sigKod = konfig.dajPostavku("sigKod");
      boolean kartaOk = preuzmiKartuPica(id, sigKod);
      boolean jelovnikOk = preuzmiJelovnik(id, sigKod);
      if (!kartaOk) {
        out.write("Neuspješno preuzimanje karte pića\n");
      } else if (!jelovnikOk) {
        out.write("Neuspješno preuzimanje jelovnika\n");
      } else {
        out.write("OK\n");
      }
    }
  }

  /**
   * Obrada STATUS komande: provjera komande, vraća OK status ili ERROR 60/61/62.
   */
  private void obradiStatusPartner(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 3) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    String kod = dijelovi[1];
    if (!kod.equals(konfig.dajPostavku("kodZaAdminPartnera"))) {
      out.write("ERROR 61 - Neispravan kodZaAdminPartnera\n");
      return;
    }
    int dio;
    try {
      dio = Integer.parseInt(dijelovi[2]);
    } catch (NumberFormatException e) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    if (dio != 1) {
      out.write("ERROR 62 - Pogrešna promjena pauze ili starta\\n");
      return;
    }
    int status = pauzaKupaca.get() ? 0 : 1;
    out.write("OK " + status + "\n");
  }

  /**
   * Obrada PAUZA komande: provjera komande, postavljanje pauze ili ERROR 60/61/62.
   */
  private void obradiPauzaPartner(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 3) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    String adminKod = dijelovi[1];
    if (!adminKod.equals(konfig.dajPostavku("kodZaAdminPartnera"))) {
      out.write("ERROR 61 - Neispravan kodZaAdminPartnera\n");
      return;
    }
    int dio;
    try {
      dio = Integer.parseInt(dijelovi[2]);
    } catch (NumberFormatException e) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    if (dio != 1) {
      out.write("ERROR 62 - Pogrešna promjena pauze ili starta\\n");
      return;
    }
    pauzaKupaca.set(true);
    out.write("OK\n");
  }

  /**
   * Obrada START komande: provjera komande, uklanjanje pauze ili ERROR 60/61/62.
   */
  private void obradiStartPartner(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 3) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    String adminKod = dijelovi[1];
    if (!adminKod.equals(konfig.dajPostavku("kodZaAdminPartnera"))) {
      out.write("ERROR 61 - Neispravan kodZaAdminPartnera\n");
      return;
    }
    int dio;
    try {
      dio = Integer.parseInt(dijelovi[2]);
    } catch (NumberFormatException e) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      return;
    }
    if (dio != 1) {
      out.write("ERROR 62 - Pogrešna promjena pauze ili starta\\n");
      return;
    }
    pauzaKupaca.set(false);
    out.write("OK\n");
  }

  /**
   * Obrada SPAVA komande: provjera koda, spavanje dretve ili OK/ERROR 63.
   */
  private void obradiSpavaPartner(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 3) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    String adminKod = dijelovi[1];
    if (!adminKod.equals(konfig.dajPostavku("kodZaAdminPartnera"))) {
      out.write("ERROR 61 - Neispravan kodZaAdminPartnera\n");
      out.flush();
      return;
    }
    int ms;
    try {
      ms = Integer.parseInt(dijelovi[2]);
    } catch (NumberFormatException e) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      out.flush();
      return;
    }

    if (ms < 0) {
      out.write("ERROR 60 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    try {
      Thread.sleep(ms);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
    }
    out.write("OK\n");
    out.flush();
  }



  /**
   * Obradi zahtjev kupca:
   * <ul>
   * <li>čita prvu liniju s kokomandom sa socketa,</li>
   * <li>parsira naziv komande,</li>
   * <li>preusmjerava poziv na odgovarajuću metodu za obradu (JELOVNIK, KARTAPIĆA, NARUDŽBA, JELO,
   * PIĆE, RAČUN),</li>
   * <li>ako komanda nije podržana, vraća ERROR 40,</li>
   * </ul>
   *
   * @param s otvoreni socket klijenta putem kojeg se prima zahtjev i šalje odgovor
   */
  private void odrediKomandu(Socket s) {
    try (
        BufferedReader in =
            new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

      String linija = in.readLine();
      if (linija == null || linija.isBlank()) {
        out.write("ERROR 40 - Format komande nije ispravan\n");
        out.flush();
        return;
      }
      String[] dijelovi = linija.trim().split("\\s+");
      String komanda = dijelovi[0];
      switch (komanda) {
        case "JELOVNIK" -> obradiJelovnikKupca(dijelovi, out);
        case "KARTAPIĆA" -> obradiKartaPicaKupca(dijelovi, out);
        case "NARUDŽBA" -> obradiNarudzbuKupca(dijelovi, out);
        case "JELO" -> obradiJelo(dijelovi, out);
        case "PIĆE" -> obradiPice(dijelovi, out);
        case "RAČUN" -> obradiRacun(dijelovi, out);
        case "STANJE" -> obradiStanje(in, out, dijelovi);
        case "KRAJ" -> {
          if (dijelovi.length != 2) {
            out.write("ERROR 40 - Format komande nije ispravan\n");
          } else if (!dijelovi[1].equals(konfig.dajPostavku("kodZaKraj"))) {
            out.write("ERROR 12 - Neispravan kodZaKraj\n");
          } else {
            out.write("OK\n");
            kraj.set(true);
          }
          out.flush();
        }
        default -> {
          out.write("ERROR 40 - Format komande nije ispravan\n");
          out.flush();
        }
      }
    } catch (IOException e) {
    } finally {
      try {
        s.close();
      } catch (IOException e) {
      }
    }
  }

  /**
   * Obradi naredbu JELOVNIK korisnik:
   * <ul>
   * <li>provjerava da je format ispravan,</li>
   * <li>ako je jelovnik učitan, vraća "OK" i JSON jelovnika,</li>
   * <li>inače vraća odgovarajući ERROR kod.</li>
   * </ul>
   *
   * @param dijelovi tokeni naredbe (["JELOVNIK", korisnik])
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  private void obradiJelovnikKupca(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 2) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }

    if (jelovnik.isEmpty()) {
      out.write("ERROR 46 - Neuspješno preuzimanje jelovnika\n");
      out.flush();
      return;
    }
    Gson gson = new Gson();
    String json = gson.toJson(jelovnik.values());
    out.write("OK\n" + json + "\n");
    out.flush();
  }

  /**
   * Obradi naredbu KARTAPIĆA korisnik:
   * <ul>
   * <li>provjerava da je format ispravan,</li>
   * <li>ako je karta pića učitana, vraća "OK" i JSON karte,</li>
   * <li>inače vraća odgovarajući ERROR kod.</li>
   * </ul>
   *
   * @param dijelovi tokeni naredbe (["KARTAPIĆA", korisnik])
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  private void obradiKartaPicaKupca(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 2) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    if (kartaPica.isEmpty()) {
      out.write("ERROR 47 - Neuspješno preuzimanje karte pića\n");
      out.flush();
      return;
    }
    Gson gson = new Gson();
    String json = gson.toJson(kartaPica.values());
    out.write("OK\n" + json + "\n");
    out.flush();
  }

  /**
   * Obradi naredbu NARUDŽBA korisnik:
   * <ul>
   * <li>provjerava da korisnik nema otvorenu narudžbu,</li>
   * <li>ako je sve u redu, otvara novu narudžbu i vraća "OK",</li>
   * <li>inače vraća ERROR 44.</li>
   * </ul>
   *
   * @param dijelovi tokeni naredbe (["NARUDŽBA", korisnik])
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  private void obradiNarudzbuKupca(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 2) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    String korisnik = dijelovi[1];
    if (otvoreneNarudzbe.containsKey(korisnik)) {
      out.write("ERROR 44 - Već postoji otvorena narudžba za korisnika " + korisnik + "\n");
      out.flush();
      return;
    }
    otvoreneNarudzbe.put(korisnik, new java.util.ArrayList<>());
    out.write("OK\n");
    out.flush();
  }

  /**
   * Obradi naredbu JELO korisnik idJela količina:
   * <ul>
   * <li>provjerava format i postojanje otvorene narudžbe,</li>
   * <li>provjerava da jelo postoji u jelovniku,</li>
   * <li>dodaje stavku u narudžbu i vraća "OK",</li>
   * <li>inače vraća odgovarajući ERROR kod.</li>
   * </ul>
   *
   * @param dijelovi tokeni naredbe (["JELO", korisnik, idJela, kolicina])
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  private void obradiJelo(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 4) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    String korisnik = dijelovi[1];
    String idJela = dijelovi[2];
    float kolicina;
    try {
      kolicina = Float.parseFloat(dijelovi[3]);
    } catch (NumberFormatException e) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    if (!otvoreneNarudzbe.containsKey(korisnik)) {
      out.write("ERROR 43 - Ne postoji otvorena narudžba za korisnika " + korisnik + "\n");
      out.flush();
      return;
    }
    if (!jelovnik.containsKey(idJela)) {
      out.write(
          "ERROR 41 - Ne postoji jelo s id " + idJela + " u kolekciji jelovnika kod partnera\n");
      out.flush();
      return;
    }
    Jelovnik j = jelovnik.get(idJela);
    float cijena = j.cijena();
    long vrijeme = System.currentTimeMillis();
    Narudzba stavka = new Narudzba(korisnik, idJela, true, kolicina, cijena, vrijeme);
    otvoreneNarudzbe.get(korisnik).add(stavka);
    out.write("OK\n");
    out.flush();
  }

  /**
   * Obradi naredbu PIĆE korisnik idPića količina:
   * <ul>
   * <li>provjerava format i postojanje otvorene narudžbe,</li>
   * <li>provjerava da piće postoji u karti pića,</li>
   * <li>dodaje stavku u narudžbu i vraća "OK",</li>
   * <li>inače vraća odgovarajući ERROR kod.</li>
   * </ul>
   *
   * @param dijelovi tokeni naredbe (["PIĆE", korisnik, idPića, kolicina])
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  private void obradiPice(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 4) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    String korisnik = dijelovi[1];
    String idPica = dijelovi[2];
    float kolicina;
    try {
      kolicina = Float.parseFloat(dijelovi[3]);
    } catch (NumberFormatException e) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    if (!otvoreneNarudzbe.containsKey(korisnik)) {
      out.write("ERROR 43 - Ne postoji otvorena narudžba za korisnika " + korisnik + "\n");
      out.flush();
      return;
    }
    if (!kartaPica.containsKey(idPica)) {
      out.write(
          "ERROR 42 - Ne postoji piće s id " + idPica + " u kolekciji karte pića kod partnera\n");
      out.flush();
      return;
    }
    KartaPica p = kartaPica.get(idPica);
    float cijena = p.cijena();
    long vrijeme = System.currentTimeMillis();
    Narudzba stavka = new Narudzba(korisnik, idPica, false, kolicina, cijena, vrijeme);
    otvoreneNarudzbe.get(korisnik).add(stavka);
    out.write("OK\n");
    out.flush();
  }

  /**
   * Obradi naredbu RAČUN korisnik:
   * <ul>
   * <li>provjerava postojanje otvorene narudžbe,</li>
   * <li>premješta stavke u plaćene narudžbe,</li>
   * <li>ako je dosegnuta kvota, računa agregat i vraća "OK" + JSON obračuna,</li>
   * <li>inače vraća samo "OK".</li>
   * </ul>
   *
   * @param dijelovi tokeni naredbe (["RAČUN", korisnik])
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  private void obradiRacun(String[] dijelovi, PrintWriter out) {
    if (dijelovi.length != 2) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    String korisnik = dijelovi[1];
    if (!otvoreneNarudzbe.containsKey(korisnik)) {
      out.write("ERROR 43 - Ne postoji otvorena narudžba za korisnika " + korisnik + "\n");
      out.flush();
      return;
    }
    List<Narudzba> narudzbaStavke = otvoreneNarudzbe.get(korisnik);
    otvoreneNarudzbe.remove(korisnik);
    placeneNarudzbe.addAll(narudzbaStavke);

    brojObradjenihNarudzbi++;
    int kvotaNarudzbi = Integer.parseInt(konfig.dajPostavku("kvotaNarudzbi"));

    if (brojObradjenihNarudzbi % kvotaNarudzbi == 0) {
      Map<String, float[]> agregat = new ConcurrentHashMap<>();
      for (Narudzba stavka : placeneNarudzbe) {
        String tipPrefix = stavka.jelo() ? "JELO_" : "PIC_";
        String key = tipPrefix + stavka.id();
        float[] sum = agregat.getOrDefault(key, new float[] {0.0f, 0.0f});
        sum[0] += stavka.kolicina();
        sum[1] += stavka.cijena() * stavka.kolicina();
        agregat.put(key, sum);
      }
      placeneNarudzbe.clear();

      int partnerId = Integer.parseInt(konfig.dajPostavku("id"));
      List<Obracun> obracunList = new java.util.ArrayList<>();
      for (Map.Entry<String, float[]> entry : agregat.entrySet()) {
        String key = entry.getKey();
        boolean jeJelo = key.startsWith("JELO_");
        String idArtikla = jeJelo ? key.substring(5) : key.substring(4);
        float ukupnaKolicina = entry.getValue()[0];
        float ukupno = entry.getValue()[1];
        obracunList.add(new Obracun(partnerId, idArtikla, jeJelo, ukupnaKolicina, ukupno,
            System.currentTimeMillis()));
      }
      Gson gson = new Gson();
      String jsonObracun = gson.toJson(obracunList);
      out.write("OK\n" + jsonObracun + "\n");
    } else {
      out.write("OK\n");
    }
    out.flush();
  }


  private void obradiStanje(BufferedReader in, PrintWriter out, String[] dijelovi) {
    if (pauzaKupaca.get()) {
      out.write("ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n");
      out.flush();
      return;
    }

    if (dijelovi.length != 2) {
      out.write("ERROR 40 - Format komande nije ispravan\n");
      out.flush();
      return;
    }
    String korisnik = dijelovi[1];

    if (!otvoreneNarudzbe.containsKey(korisnik)) {
      out.write("ERROR 43 - Ne postoji otvorena narudžba za korisnika " + korisnik + "\n");
      out.flush();
      return;
    }

    List<Narudzba> stavke = otvoreneNarudzbe.get(korisnik);
    Gson gson = new Gson();

    out.write("OK\n");
    out.write(gson.toJson(stavke) + "\n");
    out.flush();
  }



  /**
   * Preuzme jelovnik od poslužitelja Tvrtke:
   * <ul>
   * <li>spaja se na mreznaVrataRad,</li>
   * <li>šalje "JELOVNIK id sigKod",</li>
   * <li>čita i parsira JSON jelovnika,</li>
   * <li>sprema stavke u lokalnu mapu.</li>
   * </ul>
   *
   * @param id identifikator partnera
   * @param sigKod sigurnosni kod partnera
   * @return {@code true} ako je jelovnik uspješno preuzet, inače {@code false}
   */
  private boolean preuzmiJelovnik(String id, String sigKod) {
    String adresa = konfig.dajPostavku("adresa");
    int port = Integer.parseInt(konfig.dajPostavku("mreznaVrataRad"));
    String komanda = "JELOVNIK " + id + " " + sigKod + "\n";
    try (Socket mreznaUticnica = new Socket(adresa, port);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(mreznaUticnica.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(mreznaUticnica.getInputStream(), StandardCharsets.UTF_8))) {

      out.write(komanda);
      out.flush();
      String odgovor = in.readLine();
      if (odgovor == null || !odgovor.equals("OK")) {
        return false;
      }
      String json = in.readLine();
      if (json == null || json.isBlank()) {
        return false;
      }
      Gson gson = new Gson();
      Type listType = new TypeToken<List<Jelovnik>>() {}.getType();
      List<Jelovnik> lista = gson.fromJson(json, listType);
      if (lista == null || lista.isEmpty()) {
        return false;
      }
      for (Jelovnik j : lista) {
        jelovnik.put(j.id(), j);
      }
      return true;
    } catch (IOException ex) {
      return false;
    }
  }

  /**
   * Preuzme kartu pića od poslužitelja Tvrtke:
   * <ul>
   * <li>spaja se na mreznaVrataRad,</li>
   * <li>šalje "KARTAPIĆA id sigKod",</li>
   * <li>čita i parsira JSON karte pića,</li>
   * <li>sprema stavke u lokalnu mapu.</li>
   * </ul>
   *
   * @param id identifikator partnera
   * @param sigKod sigurnosni kod partnera
   * @return {@code true} ako je karta pića uspješno preuzeta, inače {@code false}
   */
  boolean preuzmiKartuPica(String id, String sigKod) {
    String adresa = konfig.dajPostavku("adresa");
    int port = Integer.parseInt(konfig.dajPostavku("mreznaVrataRad"));
    String komanda = "KARTAPIĆA " + id + " " + sigKod + "\n";
    try (Socket socket = new Socket(adresa, port);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

      out.write(komanda);
      out.flush();
      String odgovor = in.readLine();
      if (odgovor == null || !odgovor.equals("OK")) {
        return false;
      }
      String json = in.readLine();
      if (json == null || json.isBlank()) {
        return false;
      }
      Gson gson = new Gson();
      Type listType = new TypeToken<List<KartaPica>>() {}.getType();
      List<KartaPica> lista = gson.fromJson(json, listType);
      if (lista == null || lista.isEmpty()) {
        return false;
      }
      for (KartaPica kp : lista) {
        kartaPica.put(kp.id(), kp);
      }
      return true;
    } catch (IOException ex) {
      return false;
    }
  }

  /**
   * Obradi registraciju partnera:
   * <ul>
   * <li>parsira ID, naziv, kuhinju, adresu, vrata i GPS iz konfiguracije,</li>
   * <li>šalje "PARTNER …" naredbu,</li>
   * <li>čita odgovor i ažurira sigKod u konfiguraciji,</li>
   * <li>sprema konfiguraciju.</li>
   * </ul>
   */
  private void obradiRegistraciju() {
    try {
      int id = Integer.parseInt(konfig.dajPostavku("id"));
      String naziv = konfig.dajPostavku("naziv");
      String kuhinja = konfig.dajPostavku("kuhinja");
      String adresa = konfig.dajPostavku("adresa");
      int port = Integer.parseInt(konfig.dajPostavku("mreznaVrata"));
      int mreznaVrataKraj = Integer.parseInt(konfig.dajPostavku("mreznaVrataKraj"));
      float gpsSirina = Float.parseFloat(konfig.dajPostavku("gpsSirina"));
      float gpsDuzina = Float.parseFloat(konfig.dajPostavku("gpsDuzina"));
      String sigKod = konfig.dajPostavku("sigKod");
      String adminKod = konfig.dajPostavku("kodZaAdminPartnera");

      String adresaTvrtke = konfig.dajPostavku("adresa");
      int portRegistracije = Integer.parseInt(konfig.dajPostavku("mreznaVrataRegistracija"));

      String komanda = String.format("PARTNER %d \"%s\" %s %s %d %d %.5f %.5f %s %s", id, naziv,
          kuhinja, adresa, port, mreznaVrataKraj, gpsSirina, gpsDuzina, sigKod, adminKod);

      try (Socket mreznaUticnica = new Socket(adresaTvrtke, portRegistracije);
          BufferedReader in = new BufferedReader(
              new InputStreamReader(mreznaUticnica.getInputStream(), StandardCharsets.UTF_8));
          PrintWriter out = new PrintWriter(
              new OutputStreamWriter(mreznaUticnica.getOutputStream(), StandardCharsets.UTF_8),
              true)) {
        out.write(komanda + "\n");
        out.flush();
        mreznaUticnica.shutdownOutput();

        String odgovor = in.readLine();
        mreznaUticnica.shutdownInput();
        if (odgovor != null && odgovor.startsWith("OK")) {
          String sigurnosniKod = odgovor.split("\\s+")[1];
          boolean azurirano = konfig.azurirajPostavku("sigKod", sigurnosniKod);
          if (!azurirano) {
            konfig.spremiPostavku("sigKod", sigurnosniKod);
          }
          konfig.spremiKonfiguraciju();
        }
      }
    } catch (Exception e) {
    }
  }

  /**
   * Šalje naredbu za kraj rada poslužitelja Tvrtke:
   * <ul>
   * <li>šalje "KRAJ kodZaKraj",</li>
   * <li>čita odgovor i ispisuje poruku o uspješnom zaustavljanju.</li>
   * </ul>
   */
  private void posaljiKraj() {
    var kodZaKraj = this.konfig.dajPostavku("kodZaKraj");
    var adresa = this.konfig.dajPostavku("adresa");
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataKraj"));

    try {
      var mreznaUticnica = new Socket(adresa, mreznaVrata);
      PrintWriter out = new PrintWriter(
          new OutputStreamWriter(mreznaUticnica.getOutputStream(), StandardCharsets.UTF_8));
      out.write("KRAJ " + kodZaKraj + "\n");
      out.flush();
      mreznaUticnica.shutdownOutput();
      mreznaUticnica.shutdownInput();
      mreznaUticnica.close();
    } catch (IOException e) {
    }
  }

}
