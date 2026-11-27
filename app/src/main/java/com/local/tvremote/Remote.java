package com.local.tvremote;
interface Remote extends AutoCloseable {
 interface Events { void status(String s); void ready(); void pin(); void error(String s); }
 void connect() throws Exception; default void pair(String pin)throws Exception{throw new Exception("PIN not supported");} void key(String k)throws Exception; void text(String t)throws Exception; void youtube()throws Exception;
 default void move(int x,int y)throws Exception{key(Math.abs(x)>Math.abs(y)?(x>0?"RIGHT":"LEFT"):(y>0?"DOWN":"UP"));} default void click()throws Exception{key("OK");} default void close(){}
}
