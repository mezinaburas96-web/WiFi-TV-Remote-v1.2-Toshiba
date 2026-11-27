package com.local.tvremote;
import java.io.*;import java.util.*;import static com.local.tvremote.Wire.*;
public class WireTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
   for(int x:new int[]{0,1,127,128,255,256,16384,65536,1048576})check(readV(new ByteArrayInputStream(v(x)))==x);
   byte[] a=b(10,cat(i(1,23),i(2,3)));check(Arrays.equals(a,new byte[]{82,4,8,23,16,3}));
   check(num(sub(parse(a),10),1)==23);check(num(sub(parse(a),10),2)==3);
   byte[] payload=new byte[4096];new Random(17).nextBytes(payload);ByteArrayOutputStream out=new ByteArrayOutputStream();send(out,payload);send(out,a);ByteArrayInputStream in=new ByteArrayInputStream(out.toByteArray());check(Arrays.equals(frame(in),payload));check(Arrays.equals(frame(in),a));check(in.available()==0);
   try{frame(new ByteArrayInputStream(new byte[]{5,1}));throw new AssertionError();}catch(EOFException expected){}
   try{exact(new ByteArrayInputStream(new byte[0]),1048577);throw new AssertionError();}catch(IOException expected){}
   System.out.println("PASS: varint, key encoding, nested decode, multiple frames, truncation and bounds");
 }
}
