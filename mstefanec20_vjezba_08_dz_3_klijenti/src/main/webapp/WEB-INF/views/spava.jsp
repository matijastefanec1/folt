<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Spavanje poslužitelja</title>
  <style>
    label { display:inline-block; width:120px; }
  </style>
</head>
<body>
  <h1>Spavanje poslužitelja (admin)</h1>

  <%
    String poruka = (String) request.getAttribute("poruka");
    if (poruka != null) {
  %>
    <p style="color:blue"><%= poruka %></p>
  <%
    }
  %>

  <form method="get"
        action="${pageContext.request.contextPath}/mvc/tvrtka/admin/spava">
    <label>Trajanje (ms):</label>
    <input name="vrijeme"
           value="${param.vrijeme != null ? param.vrijeme : ''}"
           required />
    <input type="submit" value="Spavaj" />
  </form>

  <p><a href="${pageContext.request.contextPath}/mvc/tvrtka/pocetak">
      Natrag na početnu konzolu</a></p>
</body>
</html>
