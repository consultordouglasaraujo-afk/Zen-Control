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
 private boolean wifi=false, paired=false; private okhttp3.WebSocket socket, pointer; private final okhttp3.OkHttpClient client=new okhttp3.OkHttpClient(); private String host=""; private int seq=0; private ConsumerIrManager ir; private TextView status; private LinearLayout panel; private int profile=0;
 private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private boolean ready(){return ir!=null && ir.hasIrEmitter();}
 @Override public void onCreate(Bundle b){super.onCreate(b); ir=(ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);
 getWindow().setStatusBarColor(0xff080d19); getWindow().setNavigationBarColor(0xff080d19);
 getWindow().setStatusBarColor(0xff080c15);getWindow().setNavigationBarColor(0xff080c15);
 setContentView(new RemoteView());}
 private class RemoteView extends View {
 android.graphics.Canvas c; android.graphics.Paint p=new android.graphics.Paint(3); float scale,ox,oy; java.util.ArrayList<android.graphics.RectF> zones=new java.util.ArrayList<>();java.util.ArrayList<Runnable> actions=new java.util.ArrayList<>();
 RemoteView(){super(MainActivity.this);setBackgroundColor(0xff080c15);wifi=getPreferences(0).getBoolean("wifi",false);status=new TextView(MainActivity.this){@Override public void setText(CharSequence t,BufferType b){super.setText(t,b);RemoteView.this.postInvalidate();}};status.setText(wifi?"Wi-Fi: toque para conectar":ready()?"✓  Controle LG":"Emissor IR indisponível");}
 void rect(float x,float y,float w,float h,float r,int color){p.setColor(color);p.setStyle(android.graphics.Paint.Style.FILL);c.drawRoundRect(x,y,x+w,y+h,r,r,p);}
 void txt(String t,float x,float y,float size,int color,boolean bold){p.setColor(color);p.setTextSize(size);p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextAlign(android.graphics.Paint.Align.CENTER);c.drawText(t,x,y,p);}
 void hit(float x,float y,float w,float h,Runnable r){zones.add(new android.graphics.RectF(x,y,x+w,y+h));actions.add(r);}
 void key(float x,float y,float w,float h,String t,int code){rect(x,y,w,h,15,0xff142238);txt(t,x+w/2,y+h/2+6,15,0xffe1e9f5,false);hit(x,y,w,h,()->send(code,t));}
 void arrow(float x,float y,String t,int code){txt(t,x,y+10,34,0xffe1e9f5,false);hit(x-24,y-24,48,48,()->send(code,t));}
 @Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);c=canvas;scale=Math.min(getWidth()/360f,getHeight()/610f);ox=(getWidth()-360*scale)/2;oy=(getHeight()-610*scale)/2;c.save();c.translate(ox,oy);c.scale(scale,scale);zones.clear();actions.clear();
 txt("ZEN CONTROL",100,39,24,0xff00c8ff,true);txt("Smart Remote • LG",82,62,14,0xffaab2bf,false);txt("⏻",330,49,30,0xffef535b,false);hit(300,12,60,55,()->send(8,"Energia"));
 rect(16,80,328,50,14,0xff111e2e);txt("◉  Infravermelho",110,111,17,wifi?0xffe1e9f5:0xff00c8ff,true);txt("Wi-Fi",300,111,17,wifi?0xff00c8ff:0xffe1e9f5,true);hit(16,80,220,50,()->{wifi=false;getPreferences(0).edit().putBoolean("wifi",false).apply();status.setText(ready()?"✓  Controle LG":"Emissor IR indisponível");invalidate();});hit(236,80,108,50,()->{wifi=true;getPreferences(0).edit().putBoolean("wifi",true).apply();invalidate();chooseTv();});
 txt(status.getText().toString(),180,157,12,0xffaab2bf,false);
 rect(25,186,60,150,30,0xff142238);rect(275,186,60,150,30,0xff142238);txt("VOL",55,265,12,0xff9aacc4,false);txt("CH",305,265,12,0xff9aacc4,false);
 arrow(55,211,"+",2);arrow(55,307,"−",3);arrow(305,211,"+",0);arrow(305,307,"−",1);
 p.setColor(0xff007bff);c.drawCircle(180,261,81,p);p.setColor(0xff111e2e);c.drawCircle(180,261,79,p);p.setColor(0xff007bff);c.drawCircle(180,261,35,p);txt("OK",180,267,19,0xffffffff,true);hit(145,226,70,70,()->send(68,"OK"));
 arrow(180,199,"⌃",64);arrow(180,323,"⌄",65);arrow(118,261,"‹",7);arrow(242,261,"›",6);
 key(25,359,96,44,"Voltar",40);key(132,359,96,44,"Home",124);key(239,359,96,44,"Mudo",9);key(25,413,96,44,"Entrada",11);key(132,413,96,44,"Config.",67);key(239,413,96,44,"Menu",67);
 int[] colors={0xffef4444,0xff22c55e,0xffeab308,0xff3b82f6};int[] codes={114,113,99,97};String[] names={"Vermelho","Verde","Amarelo","Azul"};for(int i=0;i<4;i++){final int n=i;rect(30+i*78,478,64,10,5,colors[i]);hit(25+i*78,465,74,35,()->send(codes[n],names[n]));}
 rect(16,532,328,1,0,0xff26394d);txt("Um produto Zen Time Pro",180,564,12,0xffaab2bf,false);txt("Desenvolvido por Douglas Araujo • v2.0",180,592,11,0xff8295ad,false);c.restore();}
 @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_UP){float x=(e.getX()-ox)/scale,y=(e.getY()-oy)/scale;for(int i=0;i<zones.size();i++)if(zones.get(i).contains(x,y)){performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);actions.get(i).run();invalidate();break;}performClick();}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
 }
 private TextView label(String t,int size,int color){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(6),0,dp(6));return v;}
 private void row(String[] names,int[] codes){LinearLayout r=new LinearLayout(this);panel.addView(r);for(int i=0;i<names.length;i++){final int code=codes[i]; final String name=names[i];Button v=new Button(this);v.setText(name);v.setAllCaps(false);v.setTextColor(Color.WHITE);v.setTextSize(16);GradientDrawable bg=new GradientDrawable();bg.setColor(code==8?0xffa62f43:code==68?0xff007bff:0xff142238);bg.setCornerRadius(dp(16));bg.setStroke(dp(1),0xff243c58);v.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(68),1);p.setMargins(dp(4),dp(5),dp(4),dp(5));r.addView(v,p);v.setOnClickListener(w->{w.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);send(code,name);});}}
 private void send(int cmd,String name){if(wifi){sendWifi(cmd,name);return;}if(!ready()){status.setText("Emissor infravermelho indisponível");return;}try{int addr=profile==0?4:32;int[] bytes={addr,addr^255,cmd,cmd^255};int[] pattern=new int[67];pattern[0]=9000;pattern[1]=4500;int j=2;for(int x:bytes)for(int bit=0;bit<8;bit++){pattern[j++]=560;pattern[j++]=((x>>bit)&1)==1?1690:560;}pattern[j]=560;ir.transmit(38000,pattern);status.setText("Sinal enviado: "+name);}catch(RuntimeException e){status.setText("Falha ao transmitir sinal IR");}}

 private void msg(String t){runOnUiThread(()->status.setText(t));}
 private void chooseTv(){
 final EditText input=new EditText(this);input.setSingleLine(true);input.setHint("192.168.1.100");input.setText(getPreferences(0).getString("host",""));
 new android.app.AlertDialog.Builder(this).setTitle("Conectar TV LG").setMessage("Celular e TV devem estar na mesma rede.").setView(input).setPositiveButton("Conectar",(d,w)->connect(input.getText().toString().trim())).setNeutralButton("Buscar TVs",(d,w)->discover()).setNegativeButton("Cancelar",null).show();}
 private void discover(){msg("Buscando TVs na rede...");new Thread(()->{
 java.util.LinkedHashSet<String> found=new java.util.LinkedHashSet<>();
 android.net.wifi.WifiManager wm=(android.net.wifi.WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);android.net.wifi.WifiManager.MulticastLock lock=wm==null?null:wm.createMulticastLock("zen-discovery");
 try{if(lock!=null)lock.acquire();try(java.net.DatagramSocket ds=new java.net.DatagramSocket()){ds.setSoTimeout(500);String q="M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: urn:lge-com:service:webos-second-screen:1\r\n\r\n";byte[] b=q.getBytes(java.nio.charset.StandardCharsets.UTF_8);ds.send(new java.net.DatagramPacket(b,b.length,java.net.InetAddress.getByName("239.255.255.250"),1900));long end=System.currentTimeMillis()+3500;while(System.currentTimeMillis()<end){try{java.net.DatagramPacket p=new java.net.DatagramPacket(new byte[4096],4096);ds.receive(p);found.add(p.getAddress().getHostAddress());}catch(java.net.SocketTimeoutException ignored){}}}}catch(Exception ignored){}finally{if(lock!=null&&lock.isHeld())lock.release();}
 runOnUiThread(()->{if(found.isEmpty()){status.setText("Nenhuma TV encontrada");chooseTv();}else{String[] ips=found.toArray(new String[0]);new android.app.AlertDialog.Builder(this).setTitle("TVs encontradas").setItems(ips,(d,i)->connect(ips[i])).setNegativeButton("Cancelar",null).show();}});}).start();}
 private void connect(String ip){if(!ip.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")){msg("Informe um IPv4 válido");return;}for(String part:ip.split("\\.")){if(Integer.parseInt(part)>255){msg("IP inválido");return;}} if(socket!=null)socket.cancel();if(pointer!=null)pointer.cancel();pointer=null;paired=false;host=ip;msg("Conectando... autorize na TV");
 socket=client.newWebSocket(new okhttp3.Request.Builder().url("ws://"+ip+":3000").build(),new okhttp3.WebSocketListener(){
 public void onOpen(okhttp3.WebSocket ws,okhttp3.Response r){try{org.json.JSONObject payload=new org.json.JSONObject();payload.put("pairingType","PROMPT");payload.put("forcePairing",false);String key=getPreferences(0).getString("key_"+ip,"");if(!key.isEmpty())payload.put("client-key",key);payload.put("manifest",new org.json.JSONObject("{\"manifestVersion\":1,\"appVersion\":\"2.0\",\"permissions\":[\"CONTROL_AUDIO\",\"CONTROL_INPUT_TV\",\"CONTROL_POWER\",\"CONTROL_INPUT_JOYSTICK\",\"CONTROL_INPUT_MEDIA_PLAYBACK\",\"CONTROL_INPUT_MEDIA_RECORDING\",\"CONTROL_INPUT_TEXT\",\"CONTROL_MOUSE_AND_KEYBOARD\",\"LAUNCH\",\"READ_INPUT_DEVICE_LIST\"]}"));ws.send(new org.json.JSONObject().put("id","register").put("type","register").put("payload",payload).toString());}catch(Exception e){msg("Falha no pareamento");}}
 public void onMessage(okhttp3.WebSocket ws,String raw){if(ws!=socket)return;try{org.json.JSONObject j=new org.json.JSONObject(raw);org.json.JSONObject p=j.optJSONObject("payload");if("registered".equals(j.optString("type"))){paired=true;getPreferences(0).edit().putString("host",ip).putString("key_"+ip,p.optString("client-key")).apply();msg("TV conectada por Wi-Fi");request("com.webos.service.networkinput/getPointerInputSocket",null);}else if(p!=null&&p.has("socketPath")){pointer=client.newWebSocket(new okhttp3.Request.Builder().url(p.getString("socketPath")).build(),new okhttp3.WebSocketListener(){public void onFailure(okhttp3.WebSocket w,Throwable t,okhttp3.Response r){msg("Canal de navegação indisponível");}});}else if("error".equals(j.optString("type"))){msg("TV recusou o comando: "+j.optString("error"));}}catch(Exception ignored){}}
 public void onFailure(okhttp3.WebSocket ws,Throwable t,okhttp3.Response r){if(ws==socket){paired=false;msg("Falha Wi-Fi. Verifique a rede e a TV.");}}
 public void onClosed(okhttp3.WebSocket ws,int c,String reason){if(ws==socket){paired=false;msg("TV desconectada");}}
 });}
 private void request(String uri,org.json.JSONObject payload){try{org.json.JSONObject j=new org.json.JSONObject().put("id","cmd"+(++seq)).put("type","request").put("uri","ssap://"+uri);if(payload!=null)j.put("payload",payload);socket.send(j.toString());}catch(Exception e){msg("Falha no comando Wi-Fi");}}
 private void sendWifi(int code,String name){if(!paired){chooseTv();return;}String key=null;switch(code){case 2:request("audio/volumeUp",null);return;case 3:request("audio/volumeDown",null);return;case 0:request("tv/channelUp",null);return;case 1:request("tv/channelDown",null);return;case 8:request("system/turnOff",null);return;case 114:key="RED";break;case 113:key="GREEN";break;case 99:key="YELLOW";break;case 97:key="BLUE";break;case 9:key="MUTE";break;case 64:key="UP";break;case 65:key="DOWN";break;case 7:key="LEFT";break;case 6:key="RIGHT";break;case 68:key="ENTER";break;case 40:key="BACK";break;case 124:key="HOME";break;case 67:key="MENU";break;case 11:key="INPUT";break;case 170:key="INFO";break;case 91:key="EXIT";break;case 76:key="LIST";break;case 26:key="QVIEW";break;}if(key!=null&&pointer!=null){pointer.send("type:button\nname:"+key+"\n\n");}else msg("Comando indisponível neste modo");}
 @Override protected void onDestroy(){if(socket!=null)socket.cancel();if(pointer!=null)pointer.cancel();client.dispatcher().executorService().shutdown();super.onDestroy();}
}
