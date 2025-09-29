<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>vježba 8 - dz 3</title>
    </head>
    <body>
        <h1>vježba 8 - dz 3</h1>
        <ul>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/pocetak">Početna stranica Tvrtka</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/index.xhtml">Početna stranica Partner</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/kraj">Kraj</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/status">Pregled statusa poslužitelja Tvrtka</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/start/1">Start poslužitelja Tvrtka - za registraciju</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/pauza/1">Pauza poslužitelja Tvrtka - za registraciju</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/start/2">Start poslužitelja Tvrtka - za partnere</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/pauza/2">Pauza poslužitelja Tvrtka - za partnere</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/admin/nadzornaKonzolaTvrtka">Nadzorna konzola tvrtka</a>
            </li>
            <li>
                <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/ispisKorisnik">Ispis korisnika</a>
            </li>
            <li>
  <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/status">
    Provjera rada poslužitelja
  </a>
</li>
<li>
  <a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/partneri">
    Popis partnera
  </a>
</li>
            <li><a href="${pageContext.servletContext.contextPath}/mvc/tvrtka/privatno/obracun">
  Pregled obračuna
</a></li>
<li>
    <a href="${pageContext.request.contextPath}/mvc/tvrtka/admin/noviPartner">
      Dodaj novog partnera
    </a>
  </li>
  <li>
    <a href="${pageContext.request.contextPath}/mvc/tvrtka/admin/spava">
      Spavanje poslužitelja
    </a>
  </li>
            
       </ul>
    </body>
</html>
