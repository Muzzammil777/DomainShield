package com.muzzammil.domainshield;
import java.util.Arrays;

public final class IpUdp {
    public final int version;
    public final byte[] source,dest,payload;
    public final int srcPort,dstPort;
    private IpUdp(int v, byte[] s,byte[] d,int sp,int dp,byte[] b){version=v;source=s;dest=d;srcPort=sp;dstPort=dp;payload=b;}
    public static IpUdp parse(byte[] a,int n){
        if(n<28||n>a.length)return null;
        int v=(a[0]&255)>>>4,h,total,sp,dp;
        byte[] src,dst;
        if(v==4){
            h=(a[0]&15)*4;total=DnsPacket.u16(a,2);
            if(h<20||n<h+8||total<h+8||total>n||(a[9]&255)!=17||(DnsPacket.u16(a,6)&0x3fff)!=0)return null;
            src=Arrays.copyOfRange(a,12,16);dst=Arrays.copyOfRange(a,16,20);
        }else if(v==6){
            if(n<48||(a[6]&255)!=17)return null;
            h=40;total=40+DnsPacket.u16(a,4);
            if(total<48||total>n)return null;
            src=Arrays.copyOfRange(a,8,24);dst=Arrays.copyOfRange(a,24,40);
        }else return null;
        sp=DnsPacket.u16(a,h);dp=DnsPacket.u16(a,h+2);
        int len=DnsPacket.u16(a,h+4);
        if(dp!=53||len<8||h+len>total)return null;
        return new IpUdp(v,src,dst,sp,dp,Arrays.copyOfRange(a,h+8,h+len));
    }
    public boolean isShieldDns(){
        if(version==4)return Arrays.equals(dest,new byte[]{10,111,0,2});
        byte[] d=new byte[16];d[0]=(byte)0xfd;d[1]=0x42;d[15]=2;return Arrays.equals(dest,d);
    }
    static int sum(byte[] b,int off,int len,int seed){
        int s=seed;
        for(int i=0;i<len;i+=2){
            s+=(b[off+i]&255)<<8;
            if(i+1<len)s+=b[off+i+1]&255;
            s=(s&0xffff)+(s>>>16);
        }
        return s;
    }
    static int finish(int s){while((s>>>16)!=0)s=(s&65535)+(s>>>16);return (~s)&65535;}
    public byte[] response(byte[] dns){
        int h=version==4?20:40,len=8+dns.length;
        byte[] p=new byte[h+len];p[0]=(byte)(version==4?0x45:0x60);
        int seed;
        if(version==4){
            DnsPacket.put16(p,2,p.length);p[8]=64;p[9]=17;
            System.arraycopy(dest,0,p,12,4);System.arraycopy(source,0,p,16,4);
            DnsPacket.put16(p,10,finish(sum(p,0,20,0)));
            seed=sum(p,12,8,17+len);
        }else{
            DnsPacket.put16(p,4,len);p[6]=17;p[7]=64;
            System.arraycopy(dest,0,p,8,16);System.arraycopy(source,0,p,24,16);
            seed=sum(p,8,32,17+len);
        }
        DnsPacket.put16(p,h,dstPort);DnsPacket.put16(p,h+2,srcPort);
        DnsPacket.put16(p,h+4,len);System.arraycopy(dns,0,p,h+8,dns.length);
        int check=finish(sum(p,h,len,seed));
        DnsPacket.put16(p,h+6,check==0?0xffff:check);
        return p;
    }
}
