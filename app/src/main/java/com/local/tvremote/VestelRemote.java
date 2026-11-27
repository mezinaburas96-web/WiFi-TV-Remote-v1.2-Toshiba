package com.local.tvremote;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Toshiba/Vestel SmartCenter local HTTP remote. No cloud or credentials. */
final class VestelRemote implements Remote {
    private final URL endpoint;
    private final Events events;
    private boolean ready;
    private static final Map<String,Integer> KEYS = new HashMap<>();
    static {
        String[] names={"BACK","POWER","MUTE","VOL+","VOL-","DOWN","UP","LEFT","RIGHT","PLAY","REW","FF","CH+","CH-","MENU","PAUSE","OK","INPUT","HOME","SETTINGS","YOUTUBE"};
        int[] codes={1010,1012,1013,1016,1017,1019,1020,1021,1022,1025,1027,1028,1032,1033,1048,1049,1053,1056,1063,1066,1062};
        for(int i=0;i<names.length;i++)KEYS.put(names[i],codes[i]);
        for(int i=0;i<10;i++)KEYS.put(String.valueOf(i),1000+i);
    }
    VestelRemote(String host, Events events) {this(host,56789,events);}
    VestelRemote(String host,int port,Events events) {
        try {endpoint=new URL("http",host,port,"/apps/SmartCenter");}
        catch(MalformedURLException e){throw new IllegalArgumentException(e);}
        this.events=events;
    }
    private int request(String xml)throws IOException {
        HttpURLConnection c=(HttpURLConnection)endpoint.openConnection(Proxy.NO_PROXY);
        c.setConnectTimeout(2200);c.setReadTimeout(2200);c.setInstanceFollowRedirects(false);
        c.setRequestProperty("application_name","vestel smart center");
        try {
            if(xml!=null){
                byte[] bytes=("<?xml version='1.0' ?>"+xml).getBytes(StandardCharsets.ISO_8859_1);
                c.setRequestMethod("POST");c.setDoOutput(true);
                c.setRequestProperty("Content-Type","text/plain; charset=ISO-8859-1");
                c.setFixedLengthStreamingMode(bytes.length);
                try(OutputStream out=c.getOutputStream()){out.write(bytes);}
            }
            return c.getResponseCode();
        }finally{c.disconnect();}
    }
    public void connect()throws Exception {
        // Read-only DIAL app-status request: do not send an unsolicited key.
        int status=request(null);
        if(status<200||status>=300)throw new IOException("SmartCenter HTTP "+status+" — enable Sanal Kumanda on TV");
        ready=true;events.ready();
    }
    private void send(String xml)throws Exception {
        if(!ready)throw new IOException("TV not connected");
        int status=request(xml);
        if(status<200||status>=300)throw new IOException("SmartCenter HTTP "+status);
    }
    public void key(String key)throws Exception {
        if(key.matches("HDMI[1-4]")) {key("INPUT");events.status("Select "+key+" using arrows and OK on the TV");return;}
        Integer n=KEYS.get(key);
        if(n==null)throw new IOException("Unsupported Toshiba key: "+key);
        send("<remote><key code='"+n+"'/></remote>");
    }
    public void youtube()throws Exception{key("YOUTUBE");}
    public void text(String value)throws Exception {
        for(int i=0;i<value.length();){int cp=value.codePointAt(i);i+=Character.charCount(cp);send("<keyboard><key value='"+cp+"'/></keyboard>");}
    }
    public void move(int x,int y)throws Exception{mouse(x,y,0);}
    private void mouse(int x,int y,int b)throws Exception{send("<mouseevent><event_data dx='"+x+"' dy='"+y+"' button='"+b+"'/></mouseevent>");}
    public void click()throws Exception{mouse(0,0,1);mouse(0,0,0);}
    public void close(){ready=false;}
}
