package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import edu.unizg.foi.nwtis.podaci.Obracun;

public class ObracunDAO {
  private static final Logger LOG = Logger.getLogger(ObracunDAO.class.getName());
  private Connection vezaBP;

  public ObracunDAO(Connection vezaBP) {
    this.vezaBP = vezaBP;
  }

  /**
   * Ubaci jedan Obracun u tablicu obracuni.
   */
  public boolean dodaj(Obracun o) {
    String sql = """
        INSERT INTO obracuni
          (partner, id, jelo, kolicina, cijena, vrijeme)
        VALUES (?, ?, ?, ?, ?, ?)
        """;
    try (PreparedStatement ps = vezaBP.prepareStatement(sql)) {
      ps.setInt(1, o.partner());
      ps.setString(2, o.id());
      ps.setBoolean(3, o.jelo());
      ps.setFloat(4, o.kolicina());
      ps.setFloat(5, o.cijena());
      ps.setTimestamp(6, new Timestamp(o.vrijeme()));
      int cnt = ps.executeUpdate();
      return cnt == 1;
    } catch (SQLException ex) {
      LOG.log(Level.SEVERE, "Greška pri dodavanju obračuna", ex);
      return false;
    }
  }

  /**
   * Ubaci niz obračuna u transakciji. Ako bilo koji ne uspije, rollback.
   */
  public boolean dodajSve(Obracun[] niz) {
    boolean ok = true;
    try {
      vezaBP.setAutoCommit(false);
      for (Obracun o : niz) {
        if (!dodaj(o)) {
          ok = false;
          break;
        }
      }
      if (ok)
        vezaBP.commit();
      else
        vezaBP.rollback();
    } catch (SQLException ex) {
      LOG.log(Level.SEVERE, "Greška u transakciji pri dodavanju obračuna", ex);
      try {
        vezaBP.rollback();
      } catch (SQLException ignore) {
      }
      ok = false;
    } finally {
      try {
        vezaBP.setAutoCommit(true);
      } catch (SQLException ignore) {
      }
    }
    return ok;
  }

  public List<Obracun> dohvatiSve(Long od, Long doV) {
    List<Obracun> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT * FROM obracuni WHERE 1=1");

    if (od != null) {
      sql.append(" AND vrijeme >= ?");
    }
    if (doV != null) {
      sql.append(" AND vrijeme <= ?");
    }
    sql.append(" ORDER BY vrijeme");

    try (PreparedStatement stmt = vezaBP.prepareStatement(sql.toString())) {
      int paramIndex = 1;
      if (od != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(od));
      }
      if (doV != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(doV));
      }

      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        var o = new Obracun(rs.getInt("partner"), rs.getString("id"), rs.getBoolean("jelo"),
            rs.getFloat("kolicina"), rs.getFloat("cijena"), rs.getTimestamp("vrijeme").getTime());
        lista.add(o);
      }
    } catch (SQLException e) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, e);
    }

    return lista;
  }

  public List<Obracun> dohvatiJela(Long od, Long doV) {
    List<Obracun> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT * FROM obracuni WHERE jelo = TRUE");

    if (od != null) {
      sql.append(" AND vrijeme >= ?");
    }
    if (doV != null) {
      sql.append(" AND vrijeme <= ?");
    }
    sql.append(" ORDER BY vrijeme");

    try (PreparedStatement stmt = vezaBP.prepareStatement(sql.toString())) {
      int paramIndex = 1;
      if (od != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(od));
      }
      if (doV != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(doV));
      }

      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        var o = new Obracun(rs.getInt("partner"), rs.getString("id"), rs.getBoolean("jelo"),
            rs.getFloat("kolicina"), rs.getFloat("cijena"), rs.getTimestamp("vrijeme").getTime());
        lista.add(o);
      }
    } catch (SQLException e) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, e);
    }

    return lista;
  }

  public List<Obracun> dohvatiPice(Long od, Long doV) {
    List<Obracun> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT * FROM obracuni WHERE jelo = FALSE");

    if (od != null) {
      sql.append(" AND vrijeme >= ?");
    }
    if (doV != null) {
      sql.append(" AND vrijeme <= ?");
    }
    sql.append(" ORDER BY vrijeme");

    try (PreparedStatement stmt = vezaBP.prepareStatement(sql.toString())) {
      int paramIndex = 1;
      if (od != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(od));
      }
      if (doV != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(doV));
      }

      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        var o = new Obracun(rs.getInt("partner"), rs.getString("id"), rs.getBoolean("jelo"),
            rs.getFloat("kolicina"), rs.getFloat("cijena"), rs.getTimestamp("vrijeme").getTime());
        lista.add(o);
      }
    } catch (SQLException e) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, e);
    }

    return lista;
  }

  public List<Obracun> dohvatiZaPartnera(int id, Long od, Long doV) {
    List<Obracun> lista = new ArrayList<>();
    StringBuilder sql = new StringBuilder("SELECT * FROM obracuni WHERE partner = ?");

    if (od != null) {
      sql.append(" AND vrijeme >= ?");
    }
    if (doV != null) {
      sql.append(" AND vrijeme <= ?");
    }
    sql.append(" ORDER BY vrijeme");

    try (PreparedStatement stmt = vezaBP.prepareStatement(sql.toString())) {
      int paramIndex = 1;
      stmt.setInt(paramIndex++, id);
      if (od != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(od));
      }
      if (doV != null) {
        stmt.setTimestamp(paramIndex++, new Timestamp(doV));
      }

      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        var o = new Obracun(rs.getInt("partner"), rs.getString("id"), rs.getBoolean("jelo"),
            rs.getFloat("kolicina"), rs.getFloat("cijena"), rs.getTimestamp("vrijeme").getTime());
        lista.add(o);
      }
    } catch (SQLException e) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, e);
    }

    return lista;
  }

}
