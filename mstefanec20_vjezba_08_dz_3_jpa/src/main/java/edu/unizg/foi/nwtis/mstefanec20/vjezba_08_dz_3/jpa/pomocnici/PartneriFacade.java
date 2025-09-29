package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti.Partneri;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Stateless;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

@Stateless
public class PartneriFacade extends EntityManagerProducer implements Serializable {
  private static final long serialVersionUID = 1L;
  private CriteriaBuilder cb;

  @PostConstruct
  private void init() {
    cb = getEntityManager().getCriteriaBuilder();
  }

  public List<Partneri> findAllEntities() {
    CriteriaQuery<Partneri> cq = cb.createQuery(Partneri.class);
    Root<Partneri> root = cq.from(Partneri.class);
    cq.select(root);
    TypedQuery<Partneri> q = getEntityManager().createQuery(cq);
    return q.getResultList();
  }

  public Partneri findEntity(int id) {
    return getEntityManager().find(Partneri.class, id);
  }

  public Partner toDomain(Partneri e) {
    if (e == null)
      return null;
    return new Partner(e.getId(), e.getNaziv(), e.getVrstakuhinje(), e.getAdresa(),
        e.getMreznavrata(), e.getMreznavratakraj(), (float) e.getGpssirina(),
        (float) e.getGpsduzina(), e.getSigurnosnikod(), e.getAdminkod());
  }

  public List<Partner> toDomainList(List<Partneri> list) {
    return list.stream().map(this::toDomain).collect(Collectors.toList());
  }
}
