package com.local.tvremote;
import java.io.*;import java.util.*;import java.nio.charset.StandardCharsets;
final class Wire {
 static byte[] cat(byte[]... a){ByteArrayOutputStream b=new ByteArrayOutputStream();for(byte[] x:a)b.write(x,0,x.length);return b.toByteArray();}
 static byte[] v(long n){ByteArrayOutputStream b=new ByteArrayOutputStream();while((n&~127L)!=0){b.write((int)n&127|128);n>>>=7;}b.write((int)n);return b.toByteArray();}
 static byte[] i(int f,int n){return cat(v(f*8L),v(n));} static byte[] b(int f,byte[] d){return cat(v(f*8L+2),v(d.length),d);} static byte[] s(int f,String s){return b(f,s.getBytes(StandardCharsets.UTF_8));}
 static long readV(InputStream in)throws IOException{long n=0;for(int sh=0;sh<64;sh+=7){int c=in.read();if(c<0)throw new EOFException();n|=(long)(c&127)<<sh;if((c&128)==0)return n;}throw new IOException("Bad varint");}
 static byte[] exact(InputStream in,int n)throws IOException{if(n<0||n>1048576)throw new IOException("Invalid message length");byte[] a=new byte[n];new DataInputStream(in).readFully(a);return a;}
 static byte[] frame(InputStream in)throws IOException{return exact(in,(int)readV(in));} static void send(OutputStream out,byte[] a)throws IOException{out.write(v(a.length));out.write(a);out.flush();}
 static Map<Integer,Object> parse(byte[] a)throws IOException{Map<Integer,Object> m=new HashMap<>();if(a==null)return m;ByteArrayInputStream in=new ByteArrayInputStream(a);while(in.available()>0){int t=(int)readV(in), f=t>>>3;switch(t&7){case 0:m.put(f,(int)readV(in));break;case 2:m.put(f,exact(in,(int)readV(in)));break;case 1:exact(in,8);break;case 5:exact(in,4);break;default:throw new IOException("Unsupported wire type");}}return m;}
 static int num(Map<Integer,Object> m,int k){Object o=m.get(k);return o instanceof Integer?(Integer)o:0;} static Map<Integer,Object> sub(Map<Integer,Object> m,int k)throws IOException{Object o=m.get(k);return parse(o instanceof byte[]?(byte[])o:null);}
}
