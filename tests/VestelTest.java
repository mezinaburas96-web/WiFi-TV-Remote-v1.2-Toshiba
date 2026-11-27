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
  }finally{e.close();}});srv.createContext("/apps/vr/remote",e->{try{
   if(e.getRequestMethod().equals("GET")){e.sendResponseHeaders(405,-1);return;}
   String xml=new String(e.getRequestBody().readAllBytes(),StandardCharsets.ISO_8859_1);
   if(!"application/xml".equals(e.getRequestHeaders().getFirst("Content-Type")))throw new AssertionError("VR content type");
   messages.add(xml);e.sendResponseHeaders(xml.contains("1013")?403:201,-1);
  }finally{e.close();}});
  srv.createContext("/apps/YouTube",e->{try{if(!e.getRequestMethod().equals("POST")||e.getRequestBody().readAllBytes().length!=0)throw new AssertionError("YouTube POST");messages.add("YouTube");e.sendResponseHeaders(201,-1);}finally{e.close();}});
  srv.start();
  try{
   boolean[] ready={false};VestelRemote r=new VestelRemote("127.0.0.1",srv.getAddress().getPort(),new Remote.Events(){public void status(String s){}public void ready(){ready[0]=true;}public void pin(){}public void error(String s){}});
   r.connect();r.key("VOL+");r.key("CH-");r.youtube();r.text("Aع");r.move(3,-5);r.click();r.key("HDMI2");
   String[] expected={"code='1016'","code='1033'","code='1062'","value='65'","value='1593'","dx='3' dy='-5' button='0'","button='1'","button='0'","code='1056'"};
   if(!ready[0]||messages.size()!=expected.length)throw new AssertionError(messages);
   for(int i=0;i<expected.length;i++)if(!messages.get(i).contains(expected[i]))throw new AssertionError(messages.get(i));
   System.out.println("Vestel HTTP mock test passed (9 requests)");
   messages.clear();ready[0]=false;List<String> statuses=new ArrayList<>();
   VestelRemote vr=new VestelRemote("127.0.0.1",srv.getAddress().getPort(),true,new Remote.Events(){public void status(String s){statuses.add(s);}public void ready(){ready[0]=true;}public void pin(){}public void error(String s){}});
   vr.connect();vr.key("VOL-");vr.youtube();
   if(!ready[0]||!messages.get(0).contains("code=\"1017\"")||!messages.get(1).equals("YouTube")||!statuses.get(1).contains("HTTP 201"))throw new AssertionError(messages+" "+statuses);
   try{vr.key("MUTE");throw new AssertionError("Expected HTTP 403");}catch(java.io.IOException expectedError){if(!expectedError.getMessage().contains("403"))throw expectedError;}
   System.out.println("Vestel VR mock test passed (POST-only, keys, YouTube, HTTP error)");
  }finally{srv.stop(0);}
 }
}
