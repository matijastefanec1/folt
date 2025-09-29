<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List, edu.unizg.foi.nwtis.podaci.Obracun" %>
<!DOCTYPE html>
<html>
<head>
  <title>Pregled obračuna</title>
  <style>
    table, th, td { border:1px solid #ccc; border-collapse:collapse; padding:5px; }
    th { background:#eee; }
  </style>
</head>
<body>
  <h1>Pregled obračuna</h1>

  <form method="get"
        action="${pageContext.request.contextPath}/mvc/tvrtka/privatno/obracun">
    <label>Od (ms):</label>
    <input name="od" value="${param.od}" required />

    <label>Do (ms):</label>
    <input name="do" value="${param.do}" required />

    <label>Tip:</label>
    <select name="tip">
      <option value="sve"  ${param.tip=='sve'  ? 'selected' : ''}>Sve</option>
      <option value="jelo" ${param.tip=='jelo' ? 'selected' : ''}>Jelo</option>
      <option value="pice" ${param.tip=='pice' ? 'selected' : ''}>Piće</option>
    </select>

    <label>Partner ID (opcionalno):</label>
    <input name="id" value="${param.id}" />

    <input type="submit" value="Filtriraj" />
  </form>

  <br/>

  <table>
    <tr>
      <th>Partner</th><th>ID</th><th>Jelo</th><th>Količina</th>
      <th>Cijena</th><th>Vrijeme</th>
    </tr>
  <%
    List<Obracun> lista = (List<Obracun>) request.getAttribute("obracunLista");
    if (lista != null) {
      for (Obracun o : lista) {
  %>
    <tr>
      <td><%= o.partner()  %></td>
      <td><%= o.id()       %></td>
      <td><%= o.jelo()     %></td>
      <td><%= o.kolicina() %></td>
      <td><%= o.cijena()   %></td>
      <td><%= o.vrijeme()  %></td>
    </tr>
  <%
      }
    }
  %>
  </table>

</body>
</html>
