package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.PartneriFacade;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;

@FacesConverter(value = "partnerConverter", managed = true)
public class PartnerConverter implements Converter<Partner> {

  @Inject
  private PartneriFacade facade;

  @Override
  public String getAsString(FacesContext context, UIComponent component, Partner object) {
    if (object == null) {
      return "";
    }
    return String.valueOf(object.id());
  }

  @Override
  public Partner getAsObject(FacesContext context, UIComponent component, String submittedValue) {
    if (submittedValue == null || submittedValue.isBlank()) {
      return null;
    }
    try {
      int id = Integer.parseInt(submittedValue);
      // dohvat entiteta i pretvorba u record Partner
      var entitet = facade.findEntity(id);
      return facade.toDomain(entitet);
    } catch (NumberFormatException ex) {
      return null;
    }
  }
}
