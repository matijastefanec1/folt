package edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.ws;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import edu.unizg.foi.nwtis.mstefanec20.vjezba_08_dz_3.GlobalniPodaci;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/ws/tvrtka")
public class WebSocketTvrtka {

  private static final Queue<Session> sessions = new ConcurrentLinkedQueue<>();
  private static String internaPoruka = "";

  public static void send(String poruka) {
    internaPoruka = poruka;
    posaljiPorukuSvima();
  }

  private static void posaljiPorukuSvima() {
    String msg = izgradiJsonPoruku();
    for (Session s : sessions) {
      if (s.isOpen()) {
        try {
          s.getBasicRemote().sendText(msg);
        } catch (IOException ignored) {
        }
      }
    }
  }

  private static String izgradiJsonPoruku() {
    String status = provjeriStatusTvrtke();
    int broj = dohvatiBrojObracuna();
    String poruka = internaPoruka == null ? "" : internaPoruka.replace(";", ",");
    return status + ";" + broj + ";" + poruka;
  }

  @OnOpen
  public void onOpen(Session sess, EndpointConfig cfg) {
    sessions.add(sess);
    try {
      sess.getBasicRemote().sendText(izgradiJsonPoruku());
    } catch (IOException ignored) {
    }
  }

  @OnMessage
  public void onMessage(String poruka, Session sess) {
    if ("OBRAČUN++".equals(poruka)) {
      CDI.current().select(GlobalniPodaci.class).get().incBrojObracuna();
    }
    internaPoruka = poruka;
    posaljiPorukuSvima();
  }

  @OnClose
  public void onClose(Session sess, CloseReason r) {
    sessions.remove(sess);
  }

  @OnError
  public void onError(Session sess, Throwable t) {
    sessions.remove(sess);
  }

  private static String provjeriStatusTvrtke() {
    try {
      HttpRequest req =
          HttpRequest.newBuilder().uri(URI.create("http://20.24.5.20:8080/nwtis/v1/api/tvrtka"))
              .method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
      HttpResponse<Void> res =
          HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.discarding());
      return res.statusCode() == 200 ? "RADI" : "NE RADI";
    } catch (Exception e) {
      return "NE RADI";
    }
  }

  private static int dohvatiBrojObracuna() {
    try {
      GlobalniPodaci gp = CDI.current().select(GlobalniPodaci.class).get();
      return gp.getBrojObracuna();
    } catch (Exception e) {
      return -1;
    }
  }
}
