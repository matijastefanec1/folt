package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.konfiguracije.Konfiguracija;
import edu.unizg.foi.nwtis.konfiguracije.KonfiguracijaApstraktna;
import edu.unizg.foi.nwtis.konfiguracije.NeispravnaKonfiguracija;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Obracun;
import edu.unizg.foi.nwtis.podaci.Partner;
import edu.unizg.foi.nwtis.podaci.PartnerPopis;

/**
 * Klasa PosluziteljTvrtka.
 */
public class PosluziteljTvrtka {


  /** kuhinje. */
  private Map<String, String> kuhinje = new ConcurrentHashMap<>();

  /** jelovnici. */
  private Map<String, Map<String, Jelovnik>> jelovnici = new ConcurrentHashMap<>();

  /** karta pica. */
  private Map<String, KartaPica> kartaPica = new ConcurrentHashMap<>();

  /** partneri. */
  private Map<Integer, Partner> partneri = new ConcurrentHashMap<>();

  /** Konfiguracijski podaci. */
  private Konfiguracija konfig;

  /** Pokretač dretvi. */
  private ExecutorService executor = null;

  /** Pauza dretve. */
  private int pauzaDretve = 1000;

  /** Kod za kraj rada. */
  private String kodZaKraj = "";

  /** Zastavica za kraj rada. */
  private AtomicBoolean kraj = new AtomicBoolean(false);
  private AtomicBoolean pauzaRegistracija = new AtomicBoolean(false);
  private AtomicBoolean pauzaPartneri = new AtomicBoolean(false);



  /**
   * Glavna metoda.
   *
   * @param args niz argumenata, mora sadržavati točno jedan element: putanju do konfiguracijske
   *        datoteke
   */
  public static void main(String[] args) {
    if (args.length != 1) {
      System.out.println("Broj argumenata nije 1.");
      return;
    }

    var program = new PosluziteljTvrtka();
    var nazivDatoteke = args[0];

    program.pripremiKreni(nazivDatoteke);
  }

  /**
   * Funkcija koja šalje grešku.
   *
   * @param out parametar za ispis greske
   * @param kodGreske parametar za kod greske
   * @param poruka parametar za poruku koda greske
   */
  private void posaljiGresku(PrintWriter out, int kodGreske, String poruka) {
    out.write("ERROR " + kodGreske + " - " + poruka + "\n");
    out.flush();
  }

  /**
   * Pokreće poslužitelj:
   * <ol>
   * <li>učitava konfiguraciju, partnere, jelovnike i kartu pića;</li>
   * <li>starta tri virtualne dretve za kraj, registraciju i rad;</li>
   * <li>u petlji čeka postavljanje zastavice za kraj ili završetak svih dretvi;</li>
   * <li>gaši executor i ispisuje stanje dretvi.</li>
   * </ol>
   *
   * @param nazivDatoteke putanja do konfiguracijske datoteke
   */
  public void pripremiKreni(String nazivDatoteke) {
    if (!this.ucitajKonfiguraciju(nazivDatoteke) || !this.ucitajPartnere() || !ucitajJelovnike()
        || !ucitajKartuPica()) {
      return;
    }
    this.kodZaKraj = this.konfig.dajPostavku("kodZaKraj");
    this.pauzaDretve = Integer.parseInt(this.konfig.dajPostavku("pauzaDretve"));

    var builder = Thread.ofVirtual();
    var factory = builder.factory();
    this.executor = Executors.newThreadPerTaskExecutor(factory);

    var dretvaZaKraj = this.executor.submit(() -> this.pokreniPosluziteljKraj());
    var dretvaZaRegistraciju = this.executor.submit(() -> this.pokreniPosluziteljRegistracija());
    var dretvaZaRad = this.executor.submit(() -> this.pokreniPosluziteljRad());

    while (true) {
      if (this.kraj.get()) {
        if (!dretvaZaRegistraciju.isDone()) {
          dretvaZaRegistraciju.cancel(true);
        }
        if (!dretvaZaRad.isDone()) {
          dretvaZaRad.cancel(true);
        }
        break;
      }

      if (dretvaZaKraj.isDone() && dretvaZaRegistraciju.isDone() && dretvaZaRad.isDone()) {
        break;
      }

      try {
        Thread.sleep(this.pauzaDretve);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();

        break;
      }
    }
    executor.shutdownNow();
  }

  /**
   * Pokreni posluzitelj kraj.
   */
  public void pokreniPosluziteljKraj() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataKraj"));
    var brojCekaca = 10;
    try (ServerSocket ss = new ServerSocket(mreznaVrata, brojCekaca)) {
      while (!this.kraj.get()) {
        var mreznaUticnica = ss.accept();
        executor.submit(() -> odrediKomanduKraj(mreznaUticnica));
      }
      ss.close();

    } catch (IOException e) {
    }
  }

  /**
   * Pokreni posluzitelj registracija.
   */
  public void pokreniPosluziteljRegistracija() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRegistracija"));
    var brojCekaca = 10;
    try (ServerSocket ss = new ServerSocket(mreznaVrata, brojCekaca)) {
      while (!this.kraj.get()) {
        var mreznaUticnica = ss.accept();
        executor.submit(() -> odrediKomanduPartnera(mreznaUticnica));
      }
    } catch (IOException e) {
    }
  }

  /**
   * Pokreni posluzitelj rad.
   */
  public void pokreniPosluziteljRad() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRad"));
    int brojCekaca = 10;
    try (ServerSocket ss = new ServerSocket(mreznaVrata, brojCekaca)) {
      while (!this.kraj.get()) {
        var mreznaUticnica = ss.accept();
        executor.submit(() -> odrediKomanduRad(mreznaUticnica));
      }
    } catch (IOException e) {
    }
  }

  /**
   * Obradi dolazni „KRAJ” zahtjev:
   * <ul>
   * <li>provjeri sintaksu i ispravnost koda,</li>
   * <li>provjeri da zahtjev dolazi s lokalne adrese,</li>
   * <li>ako je sve OK, postavi zastavicu za kraj rada.</li>
   * </ul>
   *
   * @param mreznaUticnica konekcija s klijentom
   * @return {@code true} ako je zahtjev uspješno obrađen, inače {@code false}
   */
  private void obradiKraj(Socket socket, String linija, BufferedReader in, PrintWriter out) {
    String regex = "^KRAJ\\s+(\\S+)$";
    Matcher m = Pattern.compile(regex).matcher(linija);
    if (!m.matches()) {
      posaljiGresku(out, 60, "Format komande nije ispravan ili kodZaKraj");
      return;
    }
    String kod = m.group(1);
    if (!kod.equals(this.kodZaKraj)) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }

    boolean sviOK = true;
    for (Partner p : partneri.values()) {
      try (var ps = new Socket(p.adresa(), p.mreznaVrataKraj());
          var pw = new PrintWriter(
              new OutputStreamWriter(ps.getOutputStream(), StandardCharsets.UTF_8), true);
          var pr = new BufferedReader(
              new InputStreamReader(ps.getInputStream(), StandardCharsets.UTF_8))) {
        pw.write("KRAJ " + kod + "\n");
        pw.flush();
        String odgovor = pr.readLine();
        if (odgovor == null || !odgovor.trim().equals("OK")) {
          sviOK = false;
          break;
        }

      } catch (IOException e) {
        sviOK = false;
        break;
      }
    }

    if (!sviOK) {
      posaljiGresku(out, 14, "Barem jedan partner nije završio rad");
      return;
    }

    try {
      String baza = "http://20.24.5.20:8080/nwtis/v1/api/tvrtka";
      URI uri = URI.create(baza + "/kraj/info");
      var client = java.net.http.HttpClient.newHttpClient();
      var request = java.net.http.HttpRequest.newBuilder(uri)
          .method("HEAD", java.net.http.HttpRequest.BodyPublishers.noBody()).build();
      var resp = client.send(request, java.net.http.HttpResponse.BodyHandlers.discarding());
      int code = resp.statusCode();
      if (code < 200 || code >= 300) {
        posaljiGresku(out, 17, "RESTful zahtjev nije uspješan ");
        return;
      }
    } catch (Exception e) {
      return;
    }

    out.write("OK\n");
    out.flush();

    try {
      socket.close();
    } catch (IOException e) {
    }

    this.kraj.set(true);

  }


  /**
   * Čita jednu liniju, parsira naredbu i prosljeđuje je na daljnju obradu: {@code PARTNER},
   * {@code OBRIŠI} ili {@code POPIS}.
   *
   * @param mreznaUticnica konekcija s partner-klijentom
   */
  public void odrediKomanduPartnera(Socket mreznaUticnica) {
    try (
        BufferedReader in = new BufferedReader(
            new InputStreamReader(mreznaUticnica.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(mreznaUticnica.getOutputStream(), StandardCharsets.UTF_8),
            true)) {
      String linija = in.readLine();
      if (linija == null || linija.isBlank()) {
        posaljiGresku(out, 20, "Format komande nije ispravan");
        return;
      }
      String[] dijelovi = linija.trim().split("\\s+");
      String komanda = dijelovi[0];

      switch (komanda) {
        case "PARTNER" -> obradiZahtjevRegistracije(mreznaUticnica, linija, in, out);
        case "OBRIŠI" -> obrisiPartnera(mreznaUticnica, linija, in, out);
        case "POPIS" -> obradiPopis(mreznaUticnica, linija, in, out);
        default -> {
          posaljiGresku(out, 20, "Format komande nije ispravan");
        }
      }
    } catch (IOException e) {
    } finally {
      try {
        mreznaUticnica.close();
      } catch (IOException e) {
      }
    }
  }

  /**
   * Obradi naredbu PARTNER (registracija novog partnera):
   * <ol>
   * <li>parsira parametre iz linije,</li>
   * <li>provjeri da ID nije već registriran i da je vrsta kuhinje podržana,</li>
   * <li>generira sigurnosni kod,</li>
   * <li>spremi novog partnera i vraća "OK sigKod".</li>
   * </ol>
   *
   * @param mreznaUticnica socket povezane sesije
   * @param linija cijela tekstualna naredba
   * @param in input stream, nije korišten u ovoj metodi
   * @param out output stream na koji se šalje odgovor
   */
  public void obradiZahtjevRegistracije(Socket mreznaUticnica, String linija, BufferedReader in,
      PrintWriter out) {
    try {
      if (pauzaRegistracija.get()) {
        posaljiGresku(out, 24, "Poslužitelj za registraciju partnera u pauzi");
        return;
      }

      String regex = "^PARTNER\\s+(\\d+)\\s+\"([^\"]+)\"\\s+(\\S+)\\s+(\\S+)\\s+"
          + "(\\d+)\\s+([\\d.]+)\\s+([\\d.]+)\\s+(\\d+)\\s+(\\S+)$";
      Matcher matcher = Pattern.compile(regex).matcher(linija);
      if (!matcher.matches()) {
        posaljiGresku(out, 20, "Format komande nije ispravan");
        return;
      }

      int id = Integer.parseInt(matcher.group(1));
      String naziv = matcher.group(2);
      String vrsta = matcher.group(3);
      String adresa = matcher.group(4);
      int port = Integer.parseInt(matcher.group(5));
      float gpsSirina = Float.parseFloat(matcher.group(6));
      float gpsDuzina = Float.parseFloat(matcher.group(7));
      int mreznaVrataKraj = Integer.parseInt(matcher.group(8));
      String adminKod = matcher.group(9);

      if (this.partneri.containsKey(id)) {
        posaljiGresku(out, 21, "Već postoji partner s id " + id);
        return;
      }
      if (!kuhinje.containsKey(vrsta)) {
        posaljiGresku(out, 20, "Nepoznata vrsta kuhinje: " + vrsta);
        return;
      }

      String temelji = naziv + adresa;
      String sigKod = Integer.toHexString(temelji.hashCode());

      Partner noviPartner = new Partner(id, naziv, vrsta, adresa, port, mreznaVrataKraj, gpsSirina,
          gpsDuzina, sigKod, adminKod);
      this.partneri.put(id, noviPartner);

      if (spremiPartnerDatoteku()) {
        out.write("OK " + sigKod + "\n");
        out.flush();
      } else {
        posaljiGresku(out, 29, "Nešto drugo nije u redu");
      }

    } catch (Exception e) {
    } finally {
      try {
        mreznaUticnica.close();
      } catch (IOException e) {
      }
    }
  }


  /**
   * Obradi naredbu OBRIŠI:
   * <ul>
   * <li>provjeri sintaksu "OBRIŠI id sigKod",</li>
   * <li>provjeri postojanje partnera i ispravnost koda,</li>
   * <li>ukloni partnera iz kolekcije i ažuriraj datoteku.</li>
   * </ul>
   *
   * @param mreznaUticnica socket preko kojeg je poslan zahtjev za brisanje
   * @param linija originalna naredba
   * @param in input stream, nije korišten u ovoj metodi
   * @param out output stream na koji se vraća "OK" ili "ERROR …"
   */
  public void obrisiPartnera(Socket mreznaUticnica, String linija, BufferedReader in,
      PrintWriter out) {
    try {
      String regex = "^OBRIŠI\\s+(\\d+)\\s+(\\w+)$";
      Pattern pattern = Pattern.compile(regex);
      Matcher matcher = pattern.matcher(linija);

      if (!matcher.matches()) {
        posaljiGresku(out, 20, "Format komande nije ispravan");
        return;
      }

      int id = Integer.parseInt(matcher.group(1));
      String kod = matcher.group(2);

      Partner partner = this.partneri.get(id);

      if (partner == null) {
        posaljiGresku(out, 23, "Ne postoji partner s id " + id
            + "u kolekciji partnera i/ili neispravan sigurnosni kod partnera");
        return;
      }

      if (!partner.sigurnosniKod().equals(kod)) {
        posaljiGresku(out, 22, "Neispravan sigurnosni kod partnera");
        return;
      }

      this.partneri.remove(id);
      if (spremiPartnerDatoteku()) {
        out.write("OK\n");
        out.flush();
      } else {
        posaljiGresku(out, 29, "Nešto drugo nije u redu");
      }

    } catch (Exception e) {
      posaljiGresku(out, 29, "Nešto drugo nije u redu");
    }
  }

  /**
   * Obradi naredbu POPIS:
   * <ul>
   * <li>provjeri da je linija točno "POPIS",</li>
   * <li>iz postojeće kolekcije {@code partneri} napravi listu {@link PartnerPopis},</li>
   * <li>pošalje "OK" i JSON te liste.</li>
   * </ul>
   *
   * @param mreznaUticnica socket preko kojeg klijent traži popis
   * @param linija originalni tekst naredbe
   * @param in ne koristi se, ali je dostupan za čitanje eventualnih dodatnih podataka
   * @param out izlazni tok na koji se ispisuje odgovor
   */
  public void obradiPopis(Socket mreznaUticnica, String linija, BufferedReader in,
      PrintWriter out) {
    try {
      if (!"POPIS".equals(linija.trim())) {
        posaljiGresku(out, 20, "Format komande nije ispravan");
        out.flush();
        return;
      }

      List<PartnerPopis> popis = this.partneri.values().stream().map(p -> new PartnerPopis(p.id(),
          p.naziv(), p.vrstaKuhinje(), p.adresa(), p.mreznaVrata(), p.gpsSirina(), p.gpsDuzina()))
          .toList();

      Gson gson = new Gson();
      String json = gson.toJson(popis);

      out.write("OK\n");
      out.write(json + "\n");
      out.flush();
    } catch (Exception e) {
      posaljiGresku(out, 29, "Nešto drugo nije u redu");
    } finally {
      try {
        mreznaUticnica.close();
      } catch (IOException e) {
      }
    }
  }

  /**
   * Dispatch metoda za radni poslužitelj: čita prvu liniju, parsira komandu i poziva odgovarajuću
   * metodu obradiJelovnik(), obradiKartuPica() ili obradiObracun().
   *
   * @param mreznaUticnica socket preko kojeg je klijent povezan
   */
  public void odrediKomanduRad(Socket mreznaUticnica) {
    try (
        BufferedReader in = new BufferedReader(
            new InputStreamReader(mreznaUticnica.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(mreznaUticnica.getOutputStream(), StandardCharsets.UTF_8),
            true)) {
      String linija = in.readLine();
      if (linija == null || linija.isBlank()) {
        posaljiGresku(out, 30, "Format komande nije ispravan1");
        return;
      }
      String[] dijelovi = linija.trim().split("\\s+");
      String komanda = dijelovi[0];

      switch (komanda) {
        case "JELOVNIK" -> obradiJelovnik(in, out, dijelovi);
        case "KARTAPIĆA" -> obradiKartuPica(in, out, dijelovi);
        case "OBRAČUNWS" -> obradiObracunWS(in, out, dijelovi);
        case "OBRAČUN" -> obradiObracun(in, out, dijelovi);
        default -> posaljiGresku(out, 30, "Format komande nije ispravan");
      }
    } catch (Exception e) {
    } finally {
      try {
        mreznaUticnica.close();
      } catch (IOException e) {
      }
    }
  }

  /**
   * Obradi naredbu {@code JELOVNIK id sigKod}:
   * <ul>
   * <li>provjeri postojanje partnera i ispravnost koda,</li>
   * <li>vraća JSON odabrane kolekcije jelovnika.</li>
   * </ul>
   *
   * @param in input stream od kojeg čitamo originalni zahtjev
   * @param out output stream na koji šaljemo odgovor
   * @param dijelovi tokeni originalne naredbe
   */
  public void obradiJelovnik(BufferedReader in, PrintWriter out, String[] dijelovi) {
    if (dijelovi.length != 3) {
      posaljiGresku(out, 30, "Format komande nije ispravan");
      return;
    }

    try {
      int id = Integer.parseInt(dijelovi[1]);
      String sigurnosniKod = dijelovi[2];
      Partner partner = this.partneri.get(id);
      if (partner == null || !partner.sigurnosniKod().equals(sigurnosniKod)) {
        posaljiGresku(out, 31, "Ne postoji partner s id " + id
            + " u kolekciji partnera i/ili neispravan sigurnosni kod partnera");
        return;
      }

      String vrstaKuhinje = partner.vrstaKuhinje();
      if (!this.jelovnici.containsKey(vrstaKuhinje)) {
        posaljiGresku(out, 32, "Ne postoji jelovnik s vrstom kuhinje koju partner ima ugovorenu");
        return;
      }

      Gson gson = new Gson();
      String jsonJelovnika = gson.toJson(this.jelovnici.get(vrstaKuhinje).values());
      out.write("OK\n");
      out.write(jsonJelovnika + "\n");
      out.flush();
    } catch (Exception e) {
      posaljiGresku(out, 39, "Nešto drugo nije u redu");
    }
  }

  /**
   * Obradi naredbu {@code KARTAPIĆA id sigKod}:
   * <ul>
   * <li>provjeri postojanje partnera i ispravnost koda,</li>
   * <li>vraća JSON kompletne karte pića.</li>
   * </ul>
   *
   * @param in input stream od kojeg čitamo originalni zahtjev
   * @param out output stream na koji šaljemo odgovor
   * @param dijelovi tokeni originalne naredbe
   */
  public void obradiKartuPica(BufferedReader in, PrintWriter out, String[] dijelovi) {
    if (dijelovi.length != 3) {
      posaljiGresku(out, 30, "Format komande nije ispravan");
      return;
    }

    try {
      int id = Integer.parseInt(dijelovi[1]);
      String sigurnosniKod = dijelovi[2];
      Partner partner = this.partneri.get(id);

      if (partner == null || !partner.sigurnosniKod().equals(sigurnosniKod)) {
        posaljiGresku(out, 31, "Ne postoji partner s id " + id
            + " u kolekciji partnera i/ili neispravan sigurnosni kod partnera");
        return;
      }

      Gson gson = new Gson();
      String jsonKartaPica = gson.toJson(this.kartaPica.values());
      out.write("OK\n" + jsonKartaPica + "\n");
      out.flush();

    } catch (Exception e) {
      posaljiGresku(out, 34, "Neispravna karta pića");
    }
  }


  private void obradiObracunWS(BufferedReader in, PrintWriter out, String[] dijelovi) {
    if (dijelovi.length != 3) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }
    int id;
    try {
      id = Integer.parseInt(dijelovi[1]);
    } catch (NumberFormatException e) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }
    String sigKod = dijelovi[2];
    Partner partner = this.partneri.get(id);
    if (partner == null || !partner.sigurnosniKod().equals(sigKod)) {
      return;
    }

    StringBuilder sb = new StringBuilder();
    try {
      String line;
      while ((line = in.readLine()) != null) {
        sb.append(line).append("\n");
        if (line.contains("]")) {
          break;
        }
      }
    } catch (IOException e) {
      posaljiGresku(out, 35, "Neispravan obračun");
      return;
    }
    String json = sb.toString().trim();
    if (json.isEmpty()) {
      posaljiGresku(out, 35, "Neispravan obračun");
      return;
    }

    Obracun[] noviObracuni;
    try {
      noviObracuni = new Gson().fromJson(json, Obracun[].class);
    } catch (Exception e) {
      posaljiGresku(out, 35, "Neispravan obračun");
      return;
    }

    String nazivDat = konfig.dajPostavku("datotekaObracuna");
    Path put = Path.of(nazivDat);
    Obracun[] stari = new Obracun[0];
    if (Files.exists(put) && Files.isReadable(put)) {
      try (BufferedReader bfr = Files.newBufferedReader(put, StandardCharsets.UTF_8)) {
        Obracun[] tmp = new Gson().fromJson(bfr, Obracun[].class);
        if (tmp != null)
          stari = tmp;
      } catch (Exception e) {
      }
    }

    Obracun[] svi = kombinirajObracune(stari, noviObracuni);
    try (var writer = Files.newBufferedWriter(put, StandardCharsets.UTF_8)) {
      new Gson().toJson(svi, writer);
    } catch (IOException e) {
      posaljiGresku(out, 29, "Nešto drugo nije u redu");
      return;
    }

    out.write("OK\n");
    out.flush();
  }

  /**
   * Obradi naredbu OBRAČUN id sigKod
   * <ol>
   * <li>provjeri format i ispravnost ID i sigKod,</li>
   * <li>ako je rad s partnerima u pauzi, vrati ERROR 36,</li>
   * <li>čita JSON niz dok ne nađe line s ']',</li>
   * <li>parsira JSON u Obracun[],</li>
   * <li>dohvati stare iz datoteke, spoji s novima i spremi natrag,</li>
   * <li>pošalji REST POST /api/tvrtka/obracun s tim istim JSON-om,</li>
   * <li>ako REST vrati 2xx vrati OK, inače ERROR 37.</li>
   * </ol>
   */
  public synchronized void obradiObracun(BufferedReader in, PrintWriter out, String[] dijelovi) {
    if (pauzaPartneri.get()) {
      posaljiGresku(out, 15, "Poslužitelj za partnere u pauzi");
      return;
    }

    if (dijelovi.length != 3) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }
    int id;
    try {
      id = Integer.parseInt(dijelovi[1]);
    } catch (NumberFormatException e) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }
    String sigurnosniKod = dijelovi[2];
    Partner partner = this.partneri.get(id);
    if (partner == null || !partner.sigurnosniKod().equals(sigurnosniKod)) {

      return;
    }

    StringBuilder sb = new StringBuilder();
    try {
      String line;
      while ((line = in.readLine()) != null) {
        sb.append(line).append("\n");
        if (line.contains("]")) {
          break;
        }
      }
    } catch (IOException e) {
      posaljiGresku(out, 35, "Neispravan obračun");
      return;
    }
    String jsonObracuna = sb.toString().trim();
    if (jsonObracuna.isEmpty()) {
      posaljiGresku(out, 35, "Neispravan obračun");
      return;
    }

    Gson gson = new Gson();
    Obracun[] noviObracuni;
    try {
      noviObracuni = gson.fromJson(jsonObracuna, Obracun[].class);
    } catch (Exception ex) {
      posaljiGresku(out, 35, "Neispravan obračun");
      return;
    }

    String nazivDatoteke = konfig.dajPostavku("datotekaObracuna");
    Path putanja = Path.of(nazivDatoteke);
    Obracun[] postojeci = new Obracun[0];
    if (Files.exists(putanja) && Files.isReadable(putanja)) {
      try (BufferedReader bfr = Files.newBufferedReader(putanja, StandardCharsets.UTF_8)) {
        Obracun[] tmp = gson.fromJson(bfr, Obracun[].class);
        if (tmp != null)
          postojeci = tmp;
      } catch (Exception ignored) {
      }
    }

    Obracun[] sviObracuni = kombinirajObracune(postojeci, noviObracuni);
    try (var writer = Files.newBufferedWriter(putanja, StandardCharsets.UTF_8)) {
      gson.toJson(sviObracuni, writer);
    } catch (IOException e) {
      posaljiGresku(out, 29, "Nešto drugo nije u redu");
      return;
    }

    try {
      String baza = this.konfig.dajPostavku("restAdresa");
      URI uri = URI.create(baza + "/obracun");
      String body = gson.toJson(noviObracuni);
      var client = HttpClient.newHttpClient();
      var request = HttpRequest.newBuilder(uri).header("Content-Type", "application/json")
          .POST(HttpRequest.BodyPublishers.ofString(body)).build();
      var resp = client.send(request, HttpResponse.BodyHandlers.discarding());
      int status = resp.statusCode();
      if (status < 200 || status >= 300) {
        posaljiGresku(out, 37, "RESTful zahtjev nije uspješan");
        return;
      }
    } catch (Exception e) {
      posaljiGresku(out, 37, "RESTful zahtjev nije uspješan");
      return;
    }

    out.write("OK\n");
    out.flush();
  }



  public void odrediKomanduKraj(Socket mreznaUticnica) {
    try (
        BufferedReader in = new BufferedReader(
            new InputStreamReader(mreznaUticnica.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(mreznaUticnica.getOutputStream(), StandardCharsets.UTF_8),
            true)) {

      String linija = in.readLine();
      if (linija == null || linija.isBlank()) {
        posaljiGresku(out, 50, "Format komande nije ispravan");
        return;
      }

      String[] dijelovi = linija.trim().split("\\s+");
      String komanda = dijelovi[0];

      switch (komanda) {
        case "KRAJ" -> obradiKraj(mreznaUticnica, linija, in, out);
        case "KRAJWS" -> obradiKrajWS(mreznaUticnica, linija, in, out);
        case "STATUS" -> obradiStatus(linija, in, out);
        case "PAUZA" -> obradiPauza(linija, in, out);
        case "START" -> obradiStart(linija, in, out);
        case "SPAVA" -> obradiSpava(linija, in, out);
        case "OSVJEŽI" -> obradiOsvjezi(linija, in, out);

        default -> posaljiGresku(out, 50, "Nepoznata komanda u poslužitelju za kraj.");
      }

    } catch (IOException e) {
    } finally {
      try {
        mreznaUticnica.close();
      } catch (IOException e) {
      }
    }
  }


  public void obradiStatus(String linija, BufferedReader in, PrintWriter out) {
    String regex = "^STATUS\\s+(\\w+)\\s+([12])$";
    Matcher matcher = Pattern.compile(regex).matcher(linija);

    if (!matcher.matches()) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }

    String kod = matcher.group(1);
    int dio = Integer.parseInt(matcher.group(2));

    String ispravniKod = this.konfig.dajPostavku("kodZaAdminTvrtke");

    if (!kod.equals(ispravniKod)) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }

    boolean aktivan = switch (dio) {
      case 1 -> !pauzaRegistracija.get();
      case 2 -> !pauzaPartneri.get();
      default -> {
        posaljiGresku(out, 13, "Pogrešan broj dijela poslužitelja");
        yield false;
      }
    };

    out.write("OK " + (aktivan ? "1" : "0") + "\n");
    out.flush();
  }


  public void obradiPauza(String linija, BufferedReader in, PrintWriter out) {
    String regex = "^PAUZA\\s+(\\w+)\\s+([12])$";
    Matcher matcher = Pattern.compile(regex).matcher(linija);

    if (!matcher.matches()) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }

    String kod = matcher.group(1);
    int dio = Integer.parseInt(matcher.group(2));
    String ispravniKod = this.konfig.dajPostavku("kodZaAdminTvrtke");

    if (!kod.equals(ispravniKod)) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }

    switch (dio) {
      case 1 -> {
        if (pauzaRegistracija.get()) {
          posaljiGresku(out, 13, "Pogrešna promjena pauze ili starta");
          return;
        }
        pauzaRegistracija.set(true);
      }
      case 2 -> {
        if (pauzaPartneri.get()) {
          posaljiGresku(out, 13, "Pogrešna promjena pauze ili starta");
          return;
        }
        pauzaPartneri.set(true);
      }
      default -> {
        posaljiGresku(out, 13, "Pogrešna promjena pauze ili starta");
        return;
      }
    }

    out.write("OK\n");
    out.flush();
  }

  public void obradiStart(String linija, BufferedReader in, PrintWriter out) {
    String regex = "^START\\s+(\\w+)\\s+([12])$";
    Matcher matcher = Pattern.compile(regex).matcher(linija);

    if (!matcher.matches()) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }

    String kod = matcher.group(1);
    int dio = Integer.parseInt(matcher.group(2));
    String ispravniKod = this.konfig.dajPostavku("kodZaAdminTvrtke");

    if (!kod.equals(ispravniKod)) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }

    switch (dio) {
      case 1 -> {
        if (!pauzaRegistracija.get()) {
          posaljiGresku(out, 13, "Pogrešna promjena pauze ili starta");
          return;
        }
        pauzaRegistracija.set(false);
      }
      case 2 -> {
        if (!pauzaPartneri.get()) {
          posaljiGresku(out, 13, "Pogrešna promjena pauze ili starta");
          return;
        }
        pauzaPartneri.set(false);
      }
      default -> {
        posaljiGresku(out, 13, "Pogrešna promjena pauze ili starta");
        return;
      }
    }

    out.write("OK\n");
    out.flush();
  }


  public void obradiSpava(String linija, BufferedReader in, PrintWriter out) {
    String regex = "^SPAVA\\s+(\\w+)\\s+(\\d+)$";
    Matcher matcher = Pattern.compile(regex).matcher(linija);

    if (!matcher.matches()) {
      posaljiGresku(out, 60, "Format komande nije ispravan");
      return;
    }

    String kod = matcher.group(1);
    int trajanje = Integer.parseInt(matcher.group(2));

    String ispravniKod = this.konfig.dajPostavku("kodZaAdminTvrtke");

    if (!kod.equals(ispravniKod)) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }

    try {
      Thread.sleep(trajanje);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      posaljiGresku(out, 16, "Prekid spavanja dretve");
      return;
    }

    out.write("OK\n");
    out.flush();
  }

  private void obradiKrajWS(Socket socket, String linija, BufferedReader in, PrintWriter out) {
    String regex = "^KRAJWS\\s+(\\S+)$";
    Matcher matcher = Pattern.compile(regex).matcher(linija);
    if (!matcher.matches()) {
      posaljiGresku(out, 50, "Format komande nije ispravan");
      return;
    }
    String kod = matcher.group(1);
    if (!kod.equals(this.kodZaKraj)) {
      posaljiGresku(out, 10, "Neispravan kod za kraj");
      return;
    }
    boolean sviOK = true;
    for (Partner partner : partneri.values()) {
      try (Socket ps = new Socket(partner.adresa(), partner.mreznaVrata());
          PrintWriter pout = new PrintWriter(
              new OutputStreamWriter(ps.getOutputStream(), StandardCharsets.UTF_8), true);
          BufferedReader pin = new BufferedReader(
              new InputStreamReader(ps.getInputStream(), StandardCharsets.UTF_8))) {
        pout.write("KRAJ " + kod + "\n");
        pout.flush();
        String odgovor = pin.readLine();
        if (!"OK".equals(odgovor)) {
          sviOK = false;
          break;
        }
      } catch (IOException e) {
        sviOK = false;
        break;
      }
    }
    if (sviOK) {
      out.write("OK\n");
      out.flush();
      this.kraj.set(true);
    } else {
      posaljiGresku(out, 14, "Barem jedan partner nije završio rad");
    }
  }

  private void obradiOsvjezi(String linija, BufferedReader in, PrintWriter out) {
    String regex = "^OSVJEŽI\\s+(\\w+)$";
    Matcher matcher = Pattern.compile(regex).matcher(linija);
    if (!matcher.matches()) {
      posaljiGresku(out, 50, "Format komande nije ispravan");
      return;
    }
    String kod = matcher.group(1);
    String ispravanKod = this.konfig.dajPostavku("kodZaAdminTvrtke");

    if (!kod.equals(ispravanKod)) {
      posaljiGresku(out, 12, "Pogrešan kodZaAdminTvrtke");
      return;
    }
    if (this.pauzaPartneri.get()) {
      posaljiGresku(out, 13, "Rad s partnerima je u pauzi");
      return;
    }
    boolean jelOk = ucitajJelovnike();
    boolean picOk = ucitajKartuPica();
    if (!jelOk || !picOk) {
      posaljiGresku(out, 29, "Nešto drugo nije u redu");
      return;
    }
    out.write("OK\n");
    out.flush();
  }

  /**
   * Kombinira dva niza obračuna u jedan.
   *
   * @param postojeci niz već postojećih {@link Obracun} objekata
   * @param novi niz novih {@link Obracun} objekata koje treba dodati
   * @return novi niz koji sadrži sve elemente iz oba proslijeđena niza
   */
  public Obracun[] kombinirajObracune(Obracun[] postojeci, Obracun[] novi) {
    int ukupno = postojeci.length + novi.length;
    Obracun[] kombinirano = new Obracun[ukupno];
    System.arraycopy(postojeci, 0, kombinirano, 0, postojeci.length);
    System.arraycopy(novi, 0, kombinirano, postojeci.length, novi.length);
    return kombinirano;
  }

  /**
   * Ucitaj konfiguraciju.
   *
   * @param nazivDatoteke naziv datoteke
   * @return true, ako je uspješno učitavanje konfiguracije
   */
  public boolean ucitajKonfiguraciju(String nazivDatoteke) {
    try {
      this.konfig = KonfiguracijaApstraktna.preuzmiKonfiguraciju(nazivDatoteke);
      return true;
    } catch (NeispravnaKonfiguracija ex) {
    }
    return false;
  }

  /**
   * Vraća objekt konfiguracije koji je učitan iz datoteke.
   *
   * @return {@link Konfiguracija} s postavkama poslužitelja
   */
  public Konfiguracija getKonfig() {
    return this.konfig;
  }

  /**
   * Spremi listu partnera u datoteku u JSON obliku. Ako je lista prazna, piše se {@code []}.
   *
   * @return {@code true} ako je zapis uspješan, inače {@code false}
   */
  private boolean spremiPartnerDatoteku() {
    String nazivDatoteke = this.konfig.dajPostavku("datotekaPartnera");
    Path datoteka = Path.of(nazivDatoteke);

    try (var writer = Files.newBufferedWriter(datoteka, StandardCharsets.UTF_8)) {
      Gson gson = new Gson();
      var listaPartnera = this.partneri.values().stream().toList();

      if (listaPartnera.isEmpty()) {
        writer.write("[]");
      } else {
        gson.toJson(listaPartnera, writer);
      }
      return true;
    } catch (IOException e) {
      return false;
    }
  }

  /**
   * Učitaj partnere iz datoteke JSON formata. Ako je datoteka prazna, samo postavi warning i vrati
   * {@code true}.
   *
   * @return {@code true} ako je učitavanje (ili prazna datoteka) uspješno, inače {@code false}
   */
  public boolean ucitajPartnere() {
    String nazivDatoteke = this.konfig.dajPostavku("datotekaPartnera");
    Path datoteka = Path.of(nazivDatoteke);

    if (!Files.exists(datoteka) || !Files.isReadable(datoteka)) {
      return false;
    }

    try (var reader = Files.newBufferedReader(datoteka, StandardCharsets.UTF_8)) {
      Gson gson = new Gson();
      Partner[] nizPartnera = gson.fromJson(reader, Partner[].class);
      if (nizPartnera == null) {
        return true;
      }
      Arrays.stream(nizPartnera).forEach(p -> this.partneri.put(p.id(), p));
      return true;
    } catch (IOException e) {
      return false;
    }
  }

  /**
   * Učitava jelovnike za sve kuhinje iz datoteka čiji su nazivi u postavkama "kuhinja_i". Svaki
   * jelovnik sprema u mapu {@code jelovnici(vrstaKuhinje → mapa jela)}.
   *
   * @return {@code true} ako je barem jedan jelovnik uspješno učitan, inače {@code false}
   */
  public boolean ucitajJelovnike() {
    boolean ucitano = false;

    for (int i = 1; i <= 9; i++) {
      String key = "kuhinja_" + i;
      String vrijednostKuhinje = konfig.dajPostavku(key);
      if (vrijednostKuhinje == null || vrijednostKuhinje.isBlank())
        continue;

      String dijelovi[] = vrijednostKuhinje.split(";");
      if (dijelovi.length != 2)
        continue;

      String vrstaKuhinje = dijelovi[0];
      String nazivKuhinje = dijelovi[1];
      this.kuhinje.put(vrstaKuhinje, nazivKuhinje);

      String nazivDatoteke = key + ".json";
      var datoteka = Path.of(nazivDatoteke);
      if (!Files.exists(datoteka) || !Files.isRegularFile(datoteka) || !Files.isReadable(datoteka))
        continue;

      try (BufferedReader bfr = Files.newBufferedReader(datoteka, StandardCharsets.UTF_8)) {
        Gson gson = new Gson();
        Jelovnik[] jelovnikArray = gson.fromJson(bfr, Jelovnik[].class);
        Map<String, Jelovnik> jelovnikMap = new ConcurrentHashMap<>();
        for (Jelovnik j : jelovnikArray) {
          jelovnikMap.put(j.id(), j);
        }

        this.jelovnici.put(vrstaKuhinje, jelovnikMap);
        ucitano = true;
      } catch (IOException e) {
      }
    }
    return ucitano;
  }

  /**
   * Učitava kolekciju pića iz datoteke čija je putanja u postavci "datotekaKartaPica". Ako datoteka
   * ne postoji ili nije čitljiva, vraća false.
   *
   * @return {@code true} ako je karta pića uspješno učitana, inače {@code false}
   */
  public boolean ucitajKartuPica() {
    var nazivDatoteke = this.konfig.dajPostavku("datotekaKartaPica");
    var datoteka = Path.of(nazivDatoteke);
    if (!Files.exists(datoteka) || !Files.isRegularFile(datoteka) || !Files.isReadable(datoteka)) {
      return false;
    }

    try (BufferedReader bfr = Files.newBufferedReader(datoteka, StandardCharsets.UTF_8)) {
      Gson gson = new Gson();
      var nizKartaPica = gson.fromJson(bfr, KartaPica[].class);
      var tokKartaPica = Arrays.stream(nizKartaPica);
      tokKartaPica.forEach(kp -> {
        this.kartaPica.put(kp.id(), kp);
      });
    } catch (IOException e) {
      return false;
    }

    return true;
  }

  /**
   * Dohvaca kartu pica.
   *
   * @return the karta pica
   */
  public Map<String, KartaPica> getKartaPica() {
    return this.kartaPica;
  }
}
