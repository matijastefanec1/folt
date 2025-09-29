<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Nadzorna konzola tvrtke</title>
  <style>
    table, th, td { border:1px solid #ccc; border-collapse:collapse; padding:5px; }
    th { background:#eee; }
    #chatBox   { width:100%; height:120px; border:1px solid #ccc; overflow-y:auto; padding:4px; }
    #chatBox div { margin-bottom:4px; }
  </style>
</head>
<body>
  <h2>Nadzorna konzola tvrtke</h2>

  <div>
    <form method="get" action="${pageContext.request.contextPath}/mvc/tvrtka/admin/pauza/1" style="display:inline">
      <input type="submit" value="PAUZA 1"/>
    </form>
    <form method="get" action="${pageContext.request.contextPath}/mvc/tvrtka/admin/start/1" style="display:inline">
      <input type="submit" value="START 1"/>
    </form>
    <span>Status1: <%= request.getAttribute("status1") %></span>
  </div>
  <div style="margin-top:0.3em">
    <form method="get" action="${pageContext.request.contextPath}/mvc/tvrtka/admin/pauza/2" style="display:inline">
      <input type="submit" value="PAUZA 2"/>
    </form>
    <form method="get" action="${pageContext.request.contextPath}/mvc/tvrtka/admin/start/2" style="display:inline">
      <input type="submit" value="START 2"/>
    </form>
    <span>Status2: <%= request.getAttribute("status2") %></span>
  </div>



  <p>Status poslužitelja: 
    <span id="indikator-statusa" style="font-weight:bold;">?</span>
  </p>
  <p>Broj obračuna: <span id="brojObracuna">0</span></p>
  <p>Interna poruka: <span id="internaPoruka"></span></p>
  
  <div style="margin:1em 0">
    <form method="get" action="${pageContext.request.contextPath}/mvc/tvrtka/admin/kraj" style="display:inline">
      <input type="submit" value="KRAJ POSLUŽITELJA" />
    </form>
  </div>
  


  <h4>Interna poruka:</h4>
  <div id="chatBox"></div>
  <form id="msgForm" onsubmit="sendMsg(); return false;">
    <input type="text" id="poruka" placeholder="Unesi poruku..." />
    <button type="submit">Pošalji poruku</button>
  </form>

  <script>
    const ws = new WebSocket(
      'ws://' + location.host + '${pageContext.request.contextPath}/ws/tvrtka'
    );

    ws.onopen = () => console.log('WS otvoren');
    ws.onerror = () => {
      const ind = document.getElementById('indikator-statusa');
      ind.innerText = 'NE RADI';
      ind.style.color = 'red';
    };

    ws.onmessage = e => {
    	  const [status, broj, poruka] = e.data.split(';');

    	  const ind = document.getElementById('indikator-statusa');
    	  ind.textContent = status;
    	  ind.style.color = status === 'RADI' ? 'green' : 'red';

    	  document.getElementById('brojObracuna').textContent = broj;

    	  document.getElementById('internaPoruka').textContent = poruka;

    	  if (poruka && poruka.trim() !== '') {
    	    const div = document.createElement('div');
    	    div.textContent = poruka;
    	    document.getElementById('chatBox').appendChild(div);
    	    document.getElementById('chatBox').scrollTop =
    	      document.getElementById('chatBox').scrollHeight;
    	  }
    	};

    	function sendMsg() {
    		  const inp = document.getElementById('poruka');
    		  const txt = inp.value.trim();
    		  if (txt !== '' && ws.readyState === WebSocket.OPEN) {
    		    ws.send(txt);
    		    inp.value = '';
    		  }
    		}
  </script>
</body>
</html>