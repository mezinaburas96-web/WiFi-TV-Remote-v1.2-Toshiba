package com.local.tvremote;
import android.content.Context;import android.net.wifi.WifiManager;import android.net.nsd.*;import java.net.*;import java.util.*;import java.util.concurrent.*;import java.nio.charset.StandardCharsets;
final class Discovery {
 interface Found{void add(String host,String type,String name);}
 static void scan(Context c,Found f)throws Exception{WifiManager wifi=(WifiManager)c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);WifiManager.MulticastLock lock=wifi.createMulticastLock("tv-discovery");lock.setReferenceCounted(false);lock.acquire();NsdManager nsd=(NsdManager)c.getSystemService(Context.NSD_SERVICE);NsdManager.DiscoveryListener listener=new NsdManager.DiscoveryListener(){public void onDiscoveryStarted(String s){}public void onDiscoveryStopped(String s){}public void onStartDiscoveryFailed(String s,int e){}public void onStopDiscoveryFailed(String s,int e){}public void onServiceLost(NsdServiceInfo s){}public void onServiceFound(NsdServiceInfo s){try{nsd.resolveService(s,new NsdManager.ResolveListener(){public void onResolveFailed(NsdServiceInfo i,int e){}public void onServiceResolved(NsdServiceInfo i){if(i.getHost() instanceof Inet4Address)f.add(i.getHost().getHostAddress(),"Android TV",i.getServiceName());}});}catch(Exception ignored){}}};boolean started=false;try{nsd.discoverServices("_androidtvremote2._tcp.",NsdManager.PROTOCOL_DNS_SD,listener);started=true;try(DatagramSocket sock=new DatagramSocket()){sock.setSoTimeout(700);String query="M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: ssdp:all\r\n\r\n";byte[] data=query.getBytes(StandardCharsets.US_ASCII);sock.send(new DatagramPacket(data,data.length,InetAddress.getByName("239.255.255.250"),1900));long end=System.currentTimeMillis()+4500;Set<String> checked=new HashSet<>();ExecutorService pool=Executors.newFixedThreadPool(8);try{while(System.currentTimeMillis()<end){try{byte[] b=new byte[8192];DatagramPacket packet=new DatagramPacket(b,b.length);sock.receive(packet);String h=packet.getAddress().getHostAddress();if(checked.add(h))pool.submit(()->probe(h,f));}catch(SocketTimeoutException ignored){}}}finally{pool.shutdown();pool.awaitTermination(5,TimeUnit.SECONDS);pool.shutdownNow();}}scanVestel(c,f);}finally{if(started)try{nsd.stopServiceDiscovery(listener);}catch(Exception ignored){}if(lock.isHeld())lock.release();}}
 static void scanVestel(Context c,Found f)throws Exception {
  android.net.ConnectivityManager cm=(android.net.ConnectivityManager)c.getSystemService(Context.CONNECTIVITY_SERVICE);
  android.net.Network n=cm.getActiveNetwork(); if(n==null)return;
  android.net.NetworkCapabilities caps=cm.getNetworkCapabilities(n);if(caps==null||!caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI))return;
  android.net.LinkProperties lp=cm.getLinkProperties(n);if(lp==null)return;
  for(android.net.LinkAddress la:lp.getLinkAddresses()){
   if(!(la.getAddress() instanceof Inet4Address))continue;
   byte[] b=la.getAddress().getAddress();int ip=((b[0]&255)<<24)|((b[1]&255)<<16)|((b[2]&255)<<8)|(b[3]&255);
   int prefix=Math.max(24,la.getPrefixLength());if(prefix>30)continue;
   int mask=-1<<(32-prefix),base=ip&mask,count=1<<(32-prefix);
   ExecutorService workers=Executors.newFixedThreadPool(24);
   try{for(int i=1;i<count-1;i++){int a=base+i;if(a==ip)continue;String h=((a>>>24)&255)+"."+((a>>>16)&255)+"."+((a>>>8)&255)+"."+(a&255);workers.submit(()->{if(port(h,56789))f.add(h,"Toshiba / Vestel","Toshiba / Vestel Smart TV");});}}
   finally{workers.shutdown();workers.awaitTermination(7,TimeUnit.SECONDS);workers.shutdownNow();}
  }
 }
 static boolean port(String host,int port){try(Socket s=new Socket()){s.connect(new InetSocketAddress(host,port),400);return true;}catch(Exception e){return false;}}
 static void probe(String h,Found f){if(port(h,56789))f.add(h,"Toshiba / Vestel","Toshiba / Vestel Smart TV");else if(port(h,6466)||port(h,6467))f.add(h,"Android TV","Android / Google TV");else if(port(h,8002)||port(h,8001))f.add(h,"Samsung","Samsung TV");else if(port(h,3001)||port(h,3000))f.add(h,"LG","LG webOS");else if(port(h,8060))f.add(h,"Roku","Roku TV");}
 static void wake(String mac)throws Exception{String m=mac.replace(":","").replace("-","");if(!m.matches("[0-9a-fA-F]{12}"))throw new IllegalArgumentException("Enter a valid TV MAC address");byte[] a=new byte[6];for(int i=0;i<6;i++)a[i]=(byte)Integer.parseInt(m.substring(i*2,i*2+2),16);byte[] b=new byte[102];Arrays.fill(b,0,6,(byte)255);for(int i=6;i<b.length;i+=6)System.arraycopy(a,0,b,i,6);try(DatagramSocket s=new DatagramSocket()){s.setBroadcast(true);s.send(new DatagramPacket(b,b.length,InetAddress.getByName("255.255.255.255"),9));}}
}
