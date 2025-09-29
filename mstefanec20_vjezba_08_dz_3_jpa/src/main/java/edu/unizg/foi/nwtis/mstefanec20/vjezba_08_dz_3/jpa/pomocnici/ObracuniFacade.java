package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Obracuni;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Stateless
public class ObracuniFacade implements Serializable {

  private static final long serialVersionUID = 1L;

  @PersistenceContext(unitName = "vjezba_08_dz_3_jpa")
  private EntityManager em;


  public List<Obracuni> dohvatiObracune(int partnerId, LocalDate od, LocalDate _do) {

    LocalDateTime from = od.atStartOfDay(); // 00:00:00
    LocalDateTime to = _do.atTime(23, 59, 59); // 23:59:59

    TypedQuery<Obracuni> q = em.createQuery("""
        SELECT o
          FROM Obracuni o
         WHERE o.partneri.id = :pid
           AND o.vrijeme    BETWEEN :od AND :do
         ORDER BY o.vrijeme
        """, Obracuni.class);

    q.setParameter("pid", partnerId);
    q.setParameter("od", Timestamp.valueOf(from));
    q.setParameter("do", Timestamp.valueOf(to));

    return q.getResultList();
  }
}
