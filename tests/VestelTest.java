package com.local.tvremote;
import com.sun.net.httpserver.HttpServer;
import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;
public class VestelTest {
 public static void main(String[] args)throws Exception{
  List<String> messages=new ArrayList<>();
  HttpServer srv=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  srv.createContext("/apps/SmartCenter",e->{try{
   if(!"vestel smart center".equals(e.getRequestHeaders().getFirst("application_name"))){e.sendResponseHeaders(400,-1);return;}
   if(e.getRequestMethod().equals("GET")){e.sendResponseHeaders(200,-1);return;}
   messages.add(new String(e.getRequestBody().readAllBytes(),StandardCharsets.ISO_8859_1));e.sendResponseHeaders(201,-1);
  }finally{e.close();}});srv.start();
  try{
   boolean[] ready={false};VestelRemote r=new VestelRemote("127.0.0.1",srv.getAddress().getPort(),new Remote.Events(){public void status(String s){}public void ready(){ready[0]=true;}public void pin(){}public void error(String s){}});
   r.connect();r.key("VOL+");r.key("CH-");r.youtube();r.text("Aع");r.move(3,-5);r.click();r.key("HDMI2");
   String[] expected={"code='1016'","code='1033'","code='1062'","value='65'","value='1593'","dx='3' dy='-5' button='0'","button='1'","button='0'","code='1056'"};
   if(!ready[0]||messages.size()!=expected.length)throw new AssertionError(messages);
   for(int i=0;i<expected.length;i++)if(!messages.get(i).contains(expected[i]))throw new AssertionError(messages.get(i));
   System.out.println("Vestel HTTP mock test passed (9 requests)");
  }finally{srv.stop(0);}
 }
}
