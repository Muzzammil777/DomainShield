package com.muzzammil.domainshield;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class CoreTests {
    static int tests=0;
    static void check(boolean ok,String why){tests++;if(!ok)throw new AssertionError(why);}
    static byte[] query(String domain) throws Exception {
        ByteArrayOutputStream o=new ByteArrayOutputStream();o.write(new byte[]{0x12,0x34,1,0,0,1,0,0,0,0,0,0});
        for(String label:domain.split("\\.")){byte[] b=label.getBytes(StandardCharsets.US_ASCII);o.write(b.length);o.write(b);}
        o.write(new byte[]{0,0,1,0,1});return o.toByteArray();
    }
    static byte[] packet(int v,byte[] q){
        int h=v==4?20:40;byte[] p=new byte[h+8+q.length];p[0]=(byte)(v==4?0x45:0x60);
        if(v==4){DnsPacket.put16(p,2,p.length);p[9]=17;p[12]=10;p[13]=111;p[15]=1;p[16]=10;p[17]=111;p[19]=2;}
        else{DnsPacket.put16(p,4,p.length-40);p[6]=17;p[8]=(byte)0xfd;p[9]=0x42;p[23]=1;p[24]=(byte)0xfd;p[25]=0x42;p[39]=2;}
        DnsPacket.put16(p,h,52000);DnsPacket.put16(p,h+2,53);DnsPacket.put16(p,h+4,q.length+8);System.arraycopy(q,0,p,h+8,q.length);return p;
    }
    public static void main(String[] args)throws Exception{
        check(DomainRules.normalize("HTTPS://Example.COM/path?x=1").equals("example.com"),"URL");
        check(DomainRules.normalize("*.example.com.").equals("example.com"),"wildcard");
        check(DomainRules.normalize("bücher.de").equals("xn--bcher-kva.de"),"IDN");
        for(String x:Arrays.asList("not a site","https://user@bad.com","https://","1.2.3.4","*.","bad..com","x","ftp://example.com","example.com%20")) {
            boolean invalid=false;try{DomainRules.normalize(x);}catch(IllegalArgumentException e){invalid=true;}check(invalid,"invalid "+x);
        }
        Set<String> rules=new HashSet<>(Arrays.asList("example.com","test.org"));
        check(DomainRules.blocked("Example.COM.",rules),"exact");
        check(DomainRules.blocked("www.a.example.com",rules),"subdomain");
        check(!DomainRules.blocked("notexample.com",rules),"boundary");
        check(!DomainRules.blocked("example.com.bad.org",rules),"suffix boundary");
        byte[] data=query("www.example.com");
        DnsPacket dns=DnsPacket.parse(data);check(dns!=null && dns.name.equals("www.example.com"),"DNS parse");
        byte[] reply=dns.error(3);check((reply[2]&128)!=0&&(reply[3]&15)==3,"NXDOMAIN");
        check(reply[0]==data[0]&&reply[1]==data[1],"transaction ID");
        check(DnsPacket.parse(Arrays.copyOf(data,14))==null,"truncated");
        byte[] compressed=data.clone();compressed[12]=(byte)192;check(DnsPacket.parse(compressed)==null,"reject compressed query");
        check((dns.validateAnswer(null)[3]&15)==2,"SERVFAIL");
        for(int version:new int[]{4,6}){
            byte[] p=packet(version,data);
            IpUdp ip=IpUdp.parse(p,p.length);check(ip!=null&&ip.isShieldDns(),"parse "+version);
            check(Arrays.equals(ip.payload,data),"payload "+version);
            byte[] r=ip.response(reply);int h=version==4?20:40;
            check(DnsPacket.u16(r,h)==53&&DnsPacket.u16(r,h+2)==52000,"reverse ports "+version);
            check(Arrays.equals(Arrays.copyOfRange(r,h+8,r.length),reply),"reply data "+version);
            int seed=IpUdp.sum(r,version==4?12:8,version==4?8:32,17+r.length-h);
            check(IpUdp.finish(IpUdp.sum(r,h,r.length-h,seed))==0,"UDP checksum "+version);
            if(version==4)check(IpUdp.finish(IpUdp.sum(r,0,20,0))==0,"IP checksum");
            check(IpUdp.parse(p,p.length-1)==null,"truncated IP "+version);
        }
        System.out.println("PASS: "+tests+" core assertions");
    }
}
