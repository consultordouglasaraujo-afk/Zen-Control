package br.com.zencontrol;
import android.app.Activity;
import android.os.Bundle;
import android.hardware.ConsumerIrManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
 private ConsumerIrManager ir; private TextView status; private LinearLayout panel; private int profile=0;
 private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private boolean ready(){return ir!=null && ir.hasIrEmitter();}
 @Override public void onCreate(Bundle b){super.onCreate(b); ir=(ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);
 getWindow().setStatusBarColor(0xff080d19); getWindow().setNavigationBarColor(0xff080d19);
 ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xff080d19);
 panel=new LinearLayout(this); panel.setOrientation(1); panel.setPadding(dp(18),dp(20),dp(18),dp(32)); scroll.addView(panel); setContentView(scroll);
 TextView title=label("ZEN CONTROL",28,0xff54c8ff); title.setTypeface(null,Typeface.BOLD); panel.addView(title);
 panel.addView(label("SMART REMOTE  /  LG",13,0xffb5c6dc));
 status=label(ready()?"Emissor IR detectado":"Celular sem emissor IR compatível",14,ready()?0xff7ee2aa:0xffffb080); panel.addView(status);
 Spinner s=new Spinner(this); s.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"LG padrão (NEC)","LG alternativo (experimental)"})); s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){profile=pos;}public void onNothingSelected(AdapterView<?> p){}}); panel.addView(s);
 row(new String[]{"⏻ Energia","Entrada","Mudo"},new int[]{8,11,9});
 row(new String[]{"VOL +","Home","CH +"},new int[]{2,124,0});
 row(new String[]{"VOL −","Menu","CH −"},new int[]{3,67,1});
 row(new String[]{"Info","▲","Config."},new int[]{170,64,67});
 row(new String[]{"◀","OK","▶"},new int[]{7,68,6});
 row(new String[]{"Voltar","▼","Sair"},new int[]{40,65,91});
 row(new String[]{"Lista","Info","Q.View"},new int[]{76,170,26});
 panel.addView(label("Aponte o emissor do celular para a TV.",12,0xff9aacc4)); TextView credit=label("Um produto Zen Time Pro\nDesenvolvido por Douglas Araujo",11,0xff8295ad); credit.setGravity(Gravity.CENTER); panel.addView(credit);}
 private TextView label(String t,int size,int color){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(6),0,dp(6));return v;}
 private void row(String[] names,int[] codes){LinearLayout r=new LinearLayout(this);panel.addView(r);for(int i=0;i<names.length;i++){final int code=codes[i]; final String name=names[i];Button v=new Button(this);v.setText(name);v.setAllCaps(false);v.setTextColor(Color.WHITE);v.setTextSize(16);GradientDrawable bg=new GradientDrawable();bg.setColor(code==8?0xffa62f43:code==68?0xff007bff:0xff142238);bg.setCornerRadius(dp(16));bg.setStroke(dp(1),0xff243c58);v.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(68),1);p.setMargins(dp(4),dp(5),dp(4),dp(5));r.addView(v,p);v.setOnClickListener(w->{w.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);send(code,name);});}}
 private void send(int cmd,String name){if(!ready()){status.setText("Emissor infravermelho indisponível");return;}try{int addr=profile==0?4:32;int[] bytes={addr,addr^255,cmd,cmd^255};int[] pattern=new int[67];pattern[0]=9000;pattern[1]=4500;int j=2;for(int x:bytes)for(int bit=0;bit<8;bit++){pattern[j++]=560;pattern[j++]=((x>>bit)&1)==1?1690:560;}pattern[j]=560;ir.transmit(38000,pattern);status.setText("Sinal enviado: "+name);}catch(RuntimeException e){status.setText("Falha ao transmitir sinal IR");}}
}