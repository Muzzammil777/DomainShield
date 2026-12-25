package com.muzzammil.domainshield;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

public final class DnsPacket {
    public final String name;
    public final byte[] query;
    private final int questionEnd;
    private DnsPacket(String n,byte[] q,int e){name=n;query=q;questionEnd=e;}
    static int u16(byte[] b,int i){return ((b[i]&255)<<8)|(b[i+1]&255);}
    static void put16(byte[] b,int i,int v){b[i]=(byte)(v>>>8);b[i+1]=(byte)v;}
    public static DnsPacket parse(byte[] q) {
        if(q.length<17 || (q[2]&128)!=0 || (q[2]&120)!=0 || u16(q,4)!=1)return null;
        int i=12;
        StringBuilder name=new StringBuilder();
        while(i<q.length){
            int n=q[i++]&255;
            if(n==0){
                if(i+4>q.length || name.length()==0)return null;
                return new DnsPacket(name.toString(),q,i+4);
            }
            if(n>63||i+n>q.length||name.length()+n+1>253)return null;
            if(name.length()>0)name.append('.');
            for(int j=0;j<n;j++){int c=q[i+j]&255;if(c<33||c>126||c=='.')return null;}
            name.append(new String(q,i,n,StandardCharsets.US_ASCII));
            i+=n;
        }
        return null;
    }
    public byte[] error(int rcode){
        byte[] p=Arrays.copyOf(query,questionEnd);
        p[2]=(byte)(0x80|(query[2]&1));p[3]=(byte)(0x80|(rcode&15));
        put16(p,6,0);put16(p,8,0);put16(p,10,0);return p;
    }
    public byte[] validateAnswer(byte[] response){
        if(response==null||response.length<12||response.length>32000||(response[2]&128)==0)return error(2);
        byte[] r=response.clone();r[0]=query[0];r[1]=query[1];return r;
    }
}
