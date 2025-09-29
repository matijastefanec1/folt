package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Zapisi;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;

@Stateless
public class ZapisiFacade implements Serializable {

  private static final long serialVersionUID = 1L;

  @PersistenceContext(unitName = "vjezba_08_dz_3_jpa")
  private EntityManager em;

  public void dodaj(String user, String ip, String host, String opis) {
    Zapisi z = new Zapisi();
    z.setKorisnickoime(user);
    z.setIpadresaracunala(ip);
    z.setAdresaracunala(host);
    z.setOpisrada(opis);
    z.setVrijeme(new Timestamp(System.currentTimeMillis()));
    em.persist(z);
  }

  public List<String> dohvatiSveKorisnike() {
    return em
        .createQuery("SELECT DISTINCT z.korisnickoime " + "FROM Zapisi z "
            + "WHERE z.korisnickoime IS NOT NULL " + "ORDER BY z.korisnickoime", String.class)
        .getResultList();
  }

  public List<Zapisi> dohvatiZapise(String korisnik, Timestamp od, Timestamp _do) {

    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Zapisi> cq = cb.createQuery(Zapisi.class);

    Root<Zapisi> z = cq.from(Zapisi.class);

    Expression<Timestamp> attrVrijeme = z.get("vrijeme");
    Expression<String> attrUser = z.get("korisnickoime");

    cq.select(z).where(cb.and(cb.equal(attrUser, korisnik), cb.between(attrVrijeme, od, _do)))
        .orderBy(cb.asc(attrVrijeme));

    TypedQuery<Zapisi> q = em.createQuery(cq);
    return q.getResultList();
  }
}
