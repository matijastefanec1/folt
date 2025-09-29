<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Dodavanje novog partnera</title>
  <style>
    table { border-collapse: collapse; }
    td { padding: 4px; vertical-align: top; }
  </style>
</head>
<body>
  <h1>Dodavanje novog partnera</h1>

  <%
    String poruka = (String) request.getAttribute("poruka");
    if (poruka != null) {
  %>
    <p style="color:red"><%= poruka %></p>
  <%
    }
  %>

  <form method="post"
        action="${pageContext.request.contextPath}/mvc/tvrtka/admin/noviPartner">
    <table>
      <tr><td>ID:</td>
          <td><input name="id" value="<%= request.getParameter("id")!=null?request.getParameter("id"):"" %>" required/></td>
      </tr>
      <tr><td>Naziv:</td>
          <td><input name="naziv" value="<%= request.getParameter("naziv")!=null?request.getParameter("naziv"):"" %>" required/></td>
      </tr>
      <tr><td>Vrsta kuhinje:</td>
          <td><input name="vrstaKuhinje" value="<%= request.getParameter("vrstaKuhinje")!=null?request.getParameter("vrstaKuhinje"):"" %>" required/></td>
      </tr>
      <tr><td>Adresa:</td>
          <td><input name="adresa" value="<%= request.getParameter("adresa")!=null?request.getParameter("adresa"):"" %>" required/></td>
      </tr>
      <tr><td>Mrežna vrata:</td>
          <td><input name="mreznaVrata" value="<%= request.getParameter("mreznaVrata")!=null?request.getParameter("mreznaVrata"):"" %>" required/></td>
      </tr>
      <tr><td>Mrežna vrata kraj:</td>
          <td><input name="mreznaVrataKraj" value="<%= request.getParameter("mreznaVrataKraj")!=null?request.getParameter("mreznaVrataKraj"):"" %>" required/></td>
      </tr>
      <tr><td>GPS širina:</td>
          <td><input name="gpsSirina" value="<%= request.getParameter("gpsSirina")!=null?request.getParameter("gpsSirina"):"" %>" required/></td>
      </tr>
      <tr><td>GPS dužina:</td>
          <td><input name="gpsDuzina" value="<%= request.getParameter("gpsDuzina")!=null?request.getParameter("gpsDuzina"):"" %>" required/></td>
      </tr>
      <tr><td>Sigurnosni kod:</td>
          <td><input name="sigurnosniKod" value="<%= request.getParameter("sigurnosniKod")!=null?request.getParameter("sigurnosniKod"):"" %>" required/></td>
      </tr>
      <tr><td>Admin kod:</td>
          <td><input name="adminKod" value="<%= request.getParameter("adminKod")!=null?request.getParameter("adminKod"):"" %>" required/></td>
      </tr>
      <tr><td colspan="2" style="text-align:right">
          <input type="submit" value="Dodaj partnera"/>
      </td></tr>
    </table>
  </form>

  <p><a href="${pageContext.request.contextPath}/mvc/tvrtka/pocetak">Natrag na početnu</a></p>
</body>
</html>
