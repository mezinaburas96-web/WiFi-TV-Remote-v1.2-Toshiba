package com.local.tvremote;
import static com.local.tvremote.HardwareVolumeKeys.Result.*;
public class HardwareVolumeKeysTest {
    private static void check(HardwareVolumeKeys.Result expected, HardwareVolumeKeys.Result actual){
        if(expected!=actual)throw new AssertionError(expected+" != "+actual);
    }
    public static void main(String[] args){
        HardwareVolumeKeys k=new HardwareVolumeKeys();
        check(PASS,k.handle(true,true,false,false,false,0));
        check(PASS,k.handle(true,true,true,false,true,200)); // connection mid-press
        check(PASS,k.handle(true,false,false,false,true,210));
        check(SEND,k.handle(true,true,false,false,true,300));
        check(CONSUME,k.handle(true,true,true,false,true,400));
        check(SEND,k.handle(true,true,true,false,true,480));
        check(SEND,k.handle(false,true,false,false,true,490));
        check(CONSUME,k.handle(true,true,true,false,false,700));
        check(CONSUME,k.handle(true,false,false,false,false,710));
        check(CONSUME,k.handle(false,false,false,true,false,720));
        check(PASS,k.handle(false,true,false,false,false,730));
        check(PASS,k.handle(false,false,false,false,false,740));
        check(SEND,k.handle(false,true,false,false,true,750));
        k.reset();
        check(PASS,k.handle(false,true,true,false,false,950));
        check(PASS,k.handle(false,false,false,false,false,960));
        check(PASS,k.handle(true,true,false,true,true,970));
        System.out.println("Hardware volume routing tests passed");
    }
}
