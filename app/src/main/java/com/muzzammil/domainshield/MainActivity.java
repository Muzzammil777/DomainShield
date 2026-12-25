package com.muzzammil.domainshield;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.VpnService;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(16,25,37),CARD=Color.rgb(26,39,54),INK=Color.rgb(237,246,248),MUTED=Color.rgb(149,170,185),ACCENT=Color.rgb(89,228,205);
    private TextView protection, metric, warning, listHeading;
    private Button toggle;
    private EditText entry;
    private LinearLayout list;
    private SharedPreferences prefs;
    private final Handler h=new Handler(Looper.getMainLooper());
    private final Runnable tick=new Runnable(){public void run(){refreshStatus();h.postDelayed(this,700);}};
    int dp(float n){return (int)(getResources().getDisplayMetrics().density*n+0.5f);}
    GradientDrawable background(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void gap(LinearLayout l,int n){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
    void label(LinearLayout l,String s,int size,int color,boolean bold){l.addView(text(s,size,color,bold),new LinearLayout.LayoutParams(-1,-2));}
    Button button(String title,boolean primary){
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setTextColor(primary?BG:INK);b.setBackground(background(primary?ACCENT:CARD,12));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(14),dp(8),dp(14),dp(8));return b;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences(ShieldVpn.PREFS,MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        LinearLayout page=col();page.setPadding(dp(20),dp(20),dp(20),dp(36));scroll.addView(page);
        // Android 15 enforces edge-to-edge for target 35.
        scroll.setOnApplyWindowInsetsListener((view,insets)->{
            scroll.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        label(page,"D O M A I N S H I E L D",13,ACCENT,true);gap(page,8);
        label(page,"Your web. Your rules.",29,INK,true);gap(page,6);
        label(page,"Private, on-device website blocking",15,MUTED,false);gap(page,24);
        LinearLayout card=col();card.setBackground(background(CARD,20));card.setPadding(dp(18),dp(18),dp(18),dp(18));page.addView(card);
        protection=text("PROTECTION OFF",15,MUTED,true);card.addView(protection);gap(card,10);
        metric=text("0",36,INK,true);card.addView(metric);
        label(card,"Blocked DNS requests",13,MUTED,false);gap(card,16);
        toggle=button("Enable protection",true);card.addView(toggle,new LinearLayout.LayoutParams(-1,dp(50)));toggle.setOnClickListener(v->toggle());
        warning=text("",13,Color.rgb(255,193,123),false);card.addView(warning);warning.setVisibility(View.GONE);
        gap(page,24);
        label(page,"Block a website",20,INK,true);gap(page,6);
        label(page,"Enter a domain or paste a URL. Subdomains are included.",14,MUTED,false);gap(page,10);
        LinearLayout input=row();entry=new EditText(this);entry.setSingleLine(true);entry.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        entry.setTextSize(16);entry.setTextColor(INK);entry.setHintTextColor(MUTED);entry.setHint("example.com");
        entry.setBackground(background(CARD,12));entry.setPadding(dp(12),0,dp(10),0);
        input.addView(entry,new LinearLayout.LayoutParams(0,dp(52),1));Button add=button("Add",true);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-2,dp(52));ap.leftMargin=dp(8);input.addView(add,ap);
        add.setOnClickListener(v->add());entry.setOnEditorActionListener((t,a,event)->{add();return true;});page.addView(input);
        gap(page,10);Button importList=button("Import domains",false);page.addView(importList,new LinearLayout.LayoutParams(-1,dp(46)));importList.setOnClickListener(v->importRules());
        gap(page,24);
        listHeading=text("Blocked domains",20,INK,true);page.addView(listHeading);gap(page,10);
        list=col();page.addView(list);
        gap(page,20);
        label(page,"How it works",17,INK,true);gap(page,6);
        label(page,"DomainShield creates a local VPN for DNS only. Allowed queries go through the selected network's Android DNS resolver. No browsing history is saved. Only one VPN can run at a time. Cached DNS, encrypted DNS inside browsers and direct IP connections can bypass domain filters. You can stop protection any time.",13,MUTED,false);
        setContentView(scroll);refreshList();refreshStatus();
    }
    private Set<String> rules(){return new TreeSet<>(prefs.getStringSet(ShieldVpn.RULES,Collections.emptySet()));}
    private void save(Set<String> values){prefs.edit().putStringSet(ShieldVpn.RULES,new HashSet<>(values)).apply();refreshList();}
    private void add(){
        try{String domain=DomainRules.normalize(entry.getText().toString());Set<String> s=rules();
            if(!s.add(domain)){Toast.makeText(this,"Already blocked",Toast.LENGTH_SHORT).show();return;}
            save(s);entry.setText("");((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(entry.getWindowToken(),0);
            Toast.makeText(this,"Added "+domain,Toast.LENGTH_SHORT).show();
        }catch(IllegalArgumentException e){entry.setError(e.getMessage());}
    }
    private void importRules(){
        EditText t=new EditText(this);t.setHint("example.com\nexample.org");t.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        t.setMinLines(4);t.setGravity(Gravity.TOP);
        new AlertDialog.Builder(this).setTitle("Import custom domains").setMessage("One domain or URL per line, up to 2,000 in a batch.").setView(t)
            .setNegativeButton("Cancel",null).setPositiveButton("Import",(d,w)->{
                Set<String> s=rules();int before=s.size(),invalid=0,lines=0;
                for(String line:t.getText().toString().split("\\r?\\n")){
                    if(line.trim().isEmpty()||line.trim().startsWith("#"))continue;
                    if(++lines>2000)break;
                    try{s.add(DomainRules.normalize(line));}catch(IllegalArgumentException e){invalid++;}
                }
                save(s);Toast.makeText(this,(s.size()-before)+" added · "+invalid+" invalid",Toast.LENGTH_LONG).show();
            }).show();
    }
    private void refreshList(){
        list.removeAllViews();Set<String> values=rules();listHeading.setText("Blocked domains · "+values.size());
        if(values.isEmpty()){label(list,"No domains yet. Add your first website above.",14,MUTED,false);return;}
        for(String domain:values){
            LinearLayout line=row();line.setBackground(background(CARD,12));line.setPadding(dp(13),dp(8),dp(9),dp(8));
            TextView name=text(domain,15,INK,true);name.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
            line.addView(name,new LinearLayout.LayoutParams(0,-2,1));Button remove=button("Remove",false);remove.setTextColor(MUTED);
            remove.setContentDescription("Remove "+domain);line.addView(remove,new LinearLayout.LayoutParams(-2,dp(44)));
            remove.setOnClickListener(v->{Set<String> s=rules();s.remove(domain);save(s);});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(6);list.addView(line,lp);
        }
    }
    private void refreshStatus(){
        if(protection==null)return;
        boolean on=ShieldVpn.active;
        protection.setText(on?"●  PROTECTION ON":"○  PROTECTION OFF");
        protection.setTextColor(on?ACCENT:MUTED);
        metric.setText(Long.toString(prefs.getLong(ShieldVpn.COUNT,0)));
        toggle.setText(on?"Pause protection":"Enable protection");
        String error=prefs.getString(ShieldVpn.ERROR,"");warning.setText(error);warning.setVisibility(error.isEmpty()?View.GONE:View.VISIBLE);
    }
    private void toggle(){
        if(ShieldVpn.active){startService(new Intent(this,ShieldVpn.class).setAction(ShieldVpn.STOP));return;}
        Intent confirm=VpnService.prepare(this);
        if(confirm!=null)startActivityForResult(confirm,21);else startProtection();
    }
    private void startProtection(){
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},22);
        startForegroundService(new Intent(this,ShieldVpn.class).setAction("START"));
    }
    @Override protected void onActivityResult(int req,int result,Intent data){
        super.onActivityResult(req,result,data);if(req==21&&result==RESULT_OK)startProtection();
    }
    @Override protected void onResume(){super.onResume();refreshStatus();h.removeCallbacks(tick);h.post(tick);}
    @Override protected void onPause(){h.removeCallbacks(tick);super.onPause();}
}
