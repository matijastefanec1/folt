package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.entiteti;

import java.io.Serializable;
import java.sql.Timestamp;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/** Red u tablici OBRACUNI. */
@Entity
@Table(name = "OBRACUNI")
@NamedQuery(name = "Obracuni.findAll", query = "SELECT o FROM Obracuni o")
public class Obracuni implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @SequenceGenerator(name = "OBRACUNI_RB_GENERATOR", sequenceName = "OBRACUNI_ID",
      allocationSize = 1)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "OBRACUNI_RB_GENERATOR")
  private int rb;

  private double cijena;


  private String id;
  private boolean jelo;
  private double kolicina;
  @Transient
  private String sigurnosnikod;
  @Transient
  private double gpsduzina;

  @Transient
  private double gpssirina;

  private Timestamp vrijeme;

  @ManyToOne
  @JoinColumn(name = "PARTNER")
  private Partneri partneri;


  public int getRb() {
    return rb;
  }

  public void setRb(int rb) {
    this.rb = rb;
  }

  public double getCijena() {
    return cijena;
  }

  public void setCijena(double cijena) {
    this.cijena = cijena;
  }

  public double getGpsduzina() {
    return this.gpsduzina;
  }

  public void setGpsduzina(double gpsduzina) {
    this.gpsduzina = gpsduzina;
  }

  public double getGpssirina() {
    return this.gpssirina;
  }

  public void setGpssirina(double gpssirina) {
    this.gpssirina = gpssirina;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public boolean getJelo() {
    return jelo;
  }

  public void setJelo(boolean jelo) {
    this.jelo = jelo;
  }

  public double getKolicina() {
    return kolicina;
  }

  public void setKolicina(double kolicina) {
    this.kolicina = kolicina;
  }

  public String getSigurnosnikod() {
    return sigurnosnikod;
  }

  public void setSigurnosnikod(String sigurnosnikod) {
    this.sigurnosnikod = sigurnosnikod;
  }

  public Timestamp getVrijeme() {
    return vrijeme;
  }

  public void setVrijeme(Timestamp vrijeme) {
    this.vrijeme = vrijeme;
  }

  public Partneri getPartneri() {
    return partneri;
  }

  public void setPartneri(Partneri partneri) {
    this.partneri = partneri;
  }
}
