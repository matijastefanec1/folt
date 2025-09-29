package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Klasa KorisnikKupac.
 */
public class KorisnikKupac {

  /** Konstanta LOGGER. */
  private static final Logger LOGGER = Logger.getLogger(KorisnikKupac.class.getName());

  /** konfiguracija. */
  private Properties konfiguracija;

  /**
   * Ulazna točka programa Kupac.
   * 
   * Provjerava argumenate, učitava konfiguraciju te pokreće obradu CSV skripte s naredbama kupaca.
   * 
   *
   * @param args niz od dva argumenta:
   *        <ol>
   *        <li>putanja do konfiguracijske datoteke (properties)</li>
   *        <li>putanja do CSV datoteke s naredbama</li>
   *        </ol>
   */
  public static void main(String[] args) {
    if (args.length != 2) {
      return;
    }

    KorisnikKupac kupac = new KorisnikKupac();
    String configFile = args[0];
    String csvFile = args[1];

    if (!kupac.ucitajKonfiguraciju(configFile)) {
      return;
    }

    kupac.obradiCSV(csvFile);
  }

  /**
   * Učitava konfiguraciju iz .properties datoteke.
   *
   * Otvara i parsira datoteku u objekt Properties za kasniju uporabu.
   *
   *
   * @param fileName putanja i naziv datoteke u Properties formatu
   * @return <code>true</code> ako je datoteka uspješno učitana, <code>false</code> u slučaju
   *         pogreške pri čitanju
   */
  private boolean ucitajKonfiguraciju(String fileName) {
    konfiguracija = new Properties();
    try (FileInputStream fis = new FileInputStream(fileName)) {
      konfiguracija.load(fis);
      return true;
    } catch (IOException e) {
      LOGGER.log(Level.SEVERE, "Greška pri učitavanju konfiguracije iz datoteke " + fileName, e);
      return false;
    }
  }

  /**
   * Čita CSV datoteku s naredbama kupaca i izvršava ih redom.
   * 
   * Svaki redak ima polja odvojena sa ';':
   * <ol>
   * <li>korisnik</li>
   * <li>adresa poslužitelja</li>
   * <li>port poslužitelja</li>
   * <li>vrijeme spavanja prije slanja naredbe (ms)</li>
   * <li>komanda (npr. JELOVNIK korisnik)</li>
   * </ol>
   * Zanemaruje prazne retke i komentare (#), ignorira nepoznate komande.
   * 
   *
   * @param csvFile putanja do CSV datoteke s naredbama
   */
  private void obradiCSV(String csvFile) {
    try {
      List<String> redci = Files.readAllLines(Paths.get(csvFile), StandardCharsets.UTF_8);
      for (String red : redci) {
        red = red.trim();
        if (red.isEmpty() || red.startsWith("#")) {
          continue;
        }
        String[] polja = red.split(";");
        if (polja.length < 5) {
          continue;
        }
        String korisnik = polja[0].trim();
        String adresa = polja[1].trim();
        int port;
        try {
          port = Integer.parseInt(polja[2].trim());
        } catch (NumberFormatException e) {
          continue;
        }
        int spavanje;
        try {
          spavanje = Integer.parseInt(polja[3].trim());
        } catch (NumberFormatException e) {
          continue;
        }
        StringBuilder komandaBuilder = new StringBuilder();
        for (int i = 4; i < polja.length; i++) {
          if (i > 4) {
            komandaBuilder.append(" ");
          }
          komandaBuilder.append(polja[i].trim());
        }
        String komanda = komandaBuilder.toString();
        if (!komanda.endsWith("\n")) {
          komanda += "\n";
        }

        String komandaTrim = komanda.trim();
        String komandaProvjera = komandaTrim.split("\\s+")[0];

        if (!komandaProvjera.equals("JELOVNIK") && !komandaProvjera.equals("KARTAPIĆA")
            && !komandaProvjera.equals("NARUDŽBA") && !komandaProvjera.equals("JELO")
            && !komandaProvjera.equals("PIĆE") && !komandaProvjera.equals("RAČUN")) {
          continue;
        }

        System.out.println("Šaljem naredbu: " + komanda.trim() + " (Kupac: " + korisnik
            + ", Server: " + adresa + ":" + port + ", Spavanje: " + spavanje + " ms)");
        posaljiNaredbu(adresa, port, spavanje, komanda);
      }
    } catch (IOException e) {
      LOGGER.log(Level.SEVERE, "Greška pri čitanju CSV datoteke: " + csvFile, e);
    }
  }

  /**
   * Spaja se na zadanu adresu i port, odspava određeno vrijeme, šalje naredbu i ispisuje odgovor.
   *
   * @param adresa adresa poslužitelja
   * @param port port poslužitelja
   * @param spavanje vrijeme spavanja u milisekundama prije slanja naredbe
   * @param komanda naredba koju šaljemo
   */
  private void posaljiNaredbu(String adresa, int port, int spavanje, String komanda) {
    try (Socket socket = new Socket(adresa, port);
        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

      Thread.sleep(spavanje);

      out.write(komanda);
      out.flush();

      String odgovor = in.readLine();
      if (odgovor == null) {
        // System.out.println("Nema odgovora");
      } else {
        System.out.println("Odgovor: " + odgovor);
        if (odgovor.equals("OK")) {
          String json = in.readLine();
          if (json != null) {
            System.out.println(json);
          }
        }
      }
    } catch (IOException | InterruptedException e) {
      LOGGER.log(Level.SEVERE, "Greška prilikom slanja naredbe: " + komanda.trim(), e);
    }
  }
}
