<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="edu.unizg.foi.nwtis.podaci.Partner" %>
<%
  Partner p = (Partner) request.getAttribute("partner");
%>
<!DOCTYPE html>
<html>
<head><title>Detalji partnera</title></head>
<body>
  <h1>Detalji partnera</h1>
  <ul>
    <li>ID: <%= p.id() %></li>
    <li>Naziv: <%= p.naziv() %></li>
    <li>Adresa: <%= p.adresa() %></li>
    <li>Port: <%= p.mreznaVrata() %></li>
    <li>Port za kraj: <%= p.mreznaVrataKraj() %></li>
    <li>Admin kod: <%= p.adminKod() %></li>
  </ul>
  <a href="<%= request.getContextPath() %>/mvc/tvrtka/partneri">Natrag na popis</a>
</body>
</html>
