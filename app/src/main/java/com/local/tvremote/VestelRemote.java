package com.local.tvremote;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Toshiba/Vestel SmartCenter local HTTP remote. No cloud or credentials. */
final class VestelRemote implements Remote {
    private final URL endpoint;
    private final boolean virtual;
    private final String contentType;
    private final String host;
    private final Events events;
    private boolean ready;
    private static final Map<String,Integer> KEYS = new HashMap<>();
    static {
        String[] names={"BACK","POWER","MUTE","VOL+","VOL-","DOWN","UP","LEFT","RIGHT","PLAY","REW","FF","CH+","CH-","MENU","PAUSE","OK","INPUT","HOME","SETTINGS","YOUTUBE"};
        int[] codes={1010,1012,1013,1016,1017,1019,1020,1021,1022,1025,1027,1028,1032,1033,1048,1049,1053,1056,1063,1066,1062};
        for(int i=0;i<names.length;i++)KEYS.put(names[i],codes[i]);
        for(int i=0;i<10;i++)KEYS.put(String.valueOf(i),1000+i);
    }
    VestelRemote(String host, Events events) {this(host,56789,false,events);}
    VestelRemote(String host,int port,Events events) {this(host,port,false,events);}
    VestelRemote(String host,int port,boolean virtual,Events events) {
        this.host=host; this.virtual=virtual;
        this.contentType=virtual?(port==56791?"application/x-www-form-urlencoded":"application/xml"):"text/plain; charset=ISO-8859-1";
        try {endpoint=new URL("http",host,port,virtual?"/apps/vr/remote":"/apps/SmartCenter");}
        catch(MalformedURLException e){throw new IllegalArgumentException(e);}
        this.events=events;
    }
    private int request(URL url,String xml)throws IOException {
        HttpURLConnection c=(HttpURLConnection)url.openConnection(Proxy.NO_PROXY);
        c.setConnectTimeout(2200);c.setReadTimeout(2200);c.setInstanceFollowRedirects(false);
        c.setRequestProperty("application_name","vestel smart center");
        try {
            if(xml!=null){
                byte[] bytes=(xml.isEmpty()?"":"<?xml version=\"1.0\" ?>"+xml).getBytes(StandardCharsets.ISO_8859_1);
                c.setRequestMethod("POST");c.setDoOutput(true);
                c.setRequestProperty("Content-Type",contentType);
                c.setFixedLengthStreamingMode(bytes.length);
                try(OutputStream out=c.getOutputStream()){out.write(bytes);}
            }
            return c.getResponseCode();
        }finally{c.disconnect();}
    }
    private String route(){return endpoint.getPort()+endpoint.getPath();}
    public void connect()throws Exception {
        // The companion descriptor may initialize the TV's local service. Optional.
        try{request(new URL("http",host,endpoint.getPort()==56791?56792:56790,"/dd.xml"),null);}catch(IOException ignored){}
        int status;
        try{status=request(endpoint,null);}catch(IOException e){throw new IOException(route()+": "+e.getMessage(),e);}
        // VR may be POST-only. GET is not proof that a key will work.
        if(!(status>=200&&status<300)&&!(virtual&&(status==404||status==405)))throw new IOException(route()+" HTTP "+status+" — check Sanal Kumanda");
        ready=true;events.ready();events.status("Reachable: "+route()+" • GET "+status+" • test VOL −");
    }
    private void send(URL url,String xml)throws Exception {
        if(!ready)throw new IOException("TV not connected");
        int status=request(url,xml);
        events.status("POST "+url.getPort()+url.getPath()+" → HTTP "+status+" • check TV response");
        if(status<200||status>=300)throw new IOException(url.getPath()+" HTTP "+status);
    }
    private void send(String xml)throws Exception {send(endpoint,xml);}
    public void key(String key)throws Exception {
        if(key.matches("HDMI[1-4]")) {key("INPUT");events.status("Select "+key+" using arrows and OK on the TV");return;}
        Integer n=KEYS.get(key);
        if(n==null)throw new IOException("Unsupported Toshiba key: "+key);
        send(virtual?"<remote><key code=\""+n+"\"/></remote>":"<remote><key code='"+n+"'/></remote>");
    }
    public void youtube()throws Exception{if(virtual)send(new URL("http",host,endpoint.getPort(),"/apps/YouTube"),"");else key("YOUTUBE");}
    public void text(String value)throws Exception {
        for(int i=0;i<value.length();){int cp=value.codePointAt(i);i+=Character.charCount(cp);send("<keyboard><key value='"+cp+"'/></keyboard>");}
    }
    public void move(int x,int y)throws Exception{mouse(x,y,0);}
    private void mouse(int x,int y,int b)throws Exception{send("<mouseevent><event_data dx='"+x+"' dy='"+y+"' button='"+b+"'/></mouseevent>");}
    public void click()throws Exception{mouse(0,0,1);mouse(0,0,0);}
    public void close(){ready=false;}
}
