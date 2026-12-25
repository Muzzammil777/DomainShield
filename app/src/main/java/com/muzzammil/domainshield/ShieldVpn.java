package com.muzzammil.domainshield;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.*;
import android.os.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class ShieldVpn extends VpnService {
    public static final String PREFS="shield", RULES="rules", COUNT="count", ERROR="error";
    public static final String STOP="com.muzzammil.domainshield.STOP";
    public static volatile boolean active=false;
    private static final String CHANNEL="domainshield_protection";
    private volatile Session session;
    private SharedPreferences prefs;
    private ConnectivityManager cm;
    private final ExecutorService callbacks=Executors.newFixedThreadPool(2);
    private final Semaphore pending=new Semaphore(96);
    private static class Session {
        final ParcelFileDescriptor tun;
        final FileInputStream input;
        final FileOutputStream output;
        volatile boolean closed;
        Session(ParcelFileDescriptor t){tun=t;input=new FileInputStream(t.getFileDescriptor());output=new FileOutputStream(t.getFileDescriptor());}
        synchronized void send(IpUdp packet, byte[] bytes) {
            if(closed)return;
            try{output.write(packet.response(bytes));}catch(IOException ignored){}
        }
        void close(){closed=true;try{tun.close();}catch(IOException ignored){}}
    }
    @Override public void onCreate(){
        super.onCreate();
        prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
        cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Website protection",NotificationManager.IMPORTANCE_LOW));
    }
    private Notification notification(){
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,ShieldVpn.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(com.muzzammil.domainshield.R.drawable.shield_icon)
            .setContentTitle("DomainShield is active").setContentText("Filtering website DNS requests on this phone")
            .setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop",stop).build()).build();
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null||STOP.equals(intent.getAction())){shutdown();stopSelf();return START_NOT_STICKY;}
        if(active && session!=null)return START_NOT_STICKY;
        try {
            if(Build.VERSION.SDK_INT>=34)startForeground(1,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else startForeground(1,notification());
            ParcelFileDescriptor t=new Builder().setSession("DomainShield")
                .setMtu(32768).setBlocking(true)
                .addAddress("10.111.0.1",32).addDnsServer("10.111.0.2").addRoute("10.111.0.2",32)
                .addAddress("fd42::1",128).addDnsServer("fd42::2").addRoute("fd42::2",128)
                .establish();
            if(t==null)throw new IOException("VPN permission not granted.");
            Session s=new Session(t);
            session=s;active=true;prefs.edit().remove(ERROR).apply();
            new Thread(()->run(s),"DomainShield DNS").start();
        }catch(Exception e){
            prefs.edit().putString(ERROR,"Could not start protection. Check VPN permission and close any other active VPN.").apply();
            shutdown();stopSelf();
        }
        return START_NOT_STICKY;
    }
    private Network network(){
        Network n=cm.getActiveNetwork();NetworkCapabilities caps=n==null?null:cm.getNetworkCapabilities(n);
        if(caps!=null&&caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN))return n;
        Network best=null;
        for(Network candidate:cm.getAllNetworks()){
            NetworkCapabilities c=cm.getNetworkCapabilities(candidate);
            if(c!=null&&c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)&&
                c.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)){
                if(c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)){
                    if(c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)||c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))return candidate;
                    best=candidate;
                }else if(best==null)best=candidate;
            }
        }
        return best;
    }
    private void run(Session s){
        byte[] buf=new byte[65535];
        try{
            while(!s.closed){
                int n=s.input.read(buf);
                if(n<0)break;
                IpUdp ip=IpUdp.parse(buf,n);
                if(ip==null||!ip.isShieldDns())continue;
                DnsPacket q=DnsPacket.parse(ip.payload);
                if(q==null)continue;
                Set<String> rules=prefs.getStringSet(RULES,Collections.emptySet());
                if(DomainRules.blocked(q.name,rules)){
                    prefs.edit().putLong(COUNT,prefs.getLong(COUNT,0)+1).apply();
                    s.send(ip,q.error(3)); continue;
                }
                Network upstream=network();
                if(upstream==null||!pending.tryAcquire()){s.send(ip,q.error(2));continue;}
                try{
                    DnsResolver.getInstance().rawQuery(upstream,q.query,
                        DnsResolver.FLAG_NO_CACHE_LOOKUP|DnsResolver.FLAG_NO_CACHE_STORE,
                        callbacks,null,new DnsResolver.Callback<byte[]>(){
                            @Override public void onAnswer(byte[] answer,int rcode){try{s.send(ip,q.validateAnswer(answer));}finally{pending.release();}}
                            @Override public void onError(DnsResolver.DnsException e){try{s.send(ip,q.error(2));}finally{pending.release();}}
                        });
                }catch(RuntimeException e){pending.release();s.send(ip,q.error(2));}
            }
        }catch(IOException ignored){}finally{
            if(!s.closed)new Handler(Looper.getMainLooper()).post(()->{
                if(session==s){
                    prefs.edit().putString(ERROR,"Protection stopped. You can start it again.").apply();
                    shutdown();stopSelf();
                }
            });
        }
    }
    private void shutdown(){
        Session s=session;session=null;active=false;if(s!=null)s.close();
        stopForeground(STOP_FOREGROUND_REMOVE);
    }
    @Override public void onRevoke(){shutdown();stopSelf();super.onRevoke();}
    @Override public void onDestroy(){shutdown();callbacks.shutdownNow();super.onDestroy();}
}
