package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jf;

import java.io.IOException;
import java.security.Principal;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.jpa.pomocnici.ZapisiFacade;
import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;


@WebFilter("/*")
public class EvidencijaPrijaveFilter implements Filter {

  @EJB
  private ZapisiFacade zapisiFacade;

  @Override
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest r = (HttpServletRequest) req;
    HttpSession ses = r.getSession(false);
    Principal p = r.getUserPrincipal();
    if (p != null && (ses == null || ses.getAttribute("zapisan") == null)) {

      if (ses == null) {
        ses = r.getSession(true);
      }
      zapisiFacade.dodaj(p.getName(), r.getRemoteAddr(), r.getRemoteHost(), "PRIJAVA");
      ses.setAttribute("zapisan", Boolean.TRUE);
    }

    chain.doFilter(req, res);
  }
}
