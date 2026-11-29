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
 ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(0xff080d19);
 panel=new LinearLayout(this); panel.setOrientation(1); panel.setPadding(dp(18),dp(20),dp(18),dp(32)); scroll.addView(panel); setContentView(scroll);
 TextView title=label("ZEN CONTROL",28,0xff54c8ff); title.setTypeface(null,Typeface.BOLD); panel.addView(title);
 panel.addView(label("SMART REMOTE  /  LG",13,0xffb5c6dc));
 status=label(ready()?"Emissor IR detectado":"Celular sem emissor IR compatível",14,ready()?0xff7ee2aa:0xffffb080); panel.addView(status);
 Spinner s=new Spinner(this); s.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"LG padrão (NEC)","LG alternativo (experimental)"})); s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){profile=pos;}public void onNothingSelected(AdapterView<?> p){}}); panel.addView(s);
 LinearLayout modes=new LinearLayout(this); panel.addView(modes);
 Button irMode=new Button(this), wifiMode=new Button(this); irMode.setText("Infravermelho"); wifiMode.setText("Wi-Fi"); modes.addView(irMode,new LinearLayout.LayoutParams(0,dp(52),1)); modes.addView(wifiMode,new LinearLayout.LayoutParams(0,dp(52),1));
 irMode.setOnClickListener(v->{wifi=false;getPreferences(0).edit().putBoolean("wifi",false).apply();s.setVisibility(View.VISIBLE);status.setText(ready()?"Infravermelho ativo":"Emissor indisponível");});
 wifiMode.setOnClickListener(v->{wifi=true;getPreferences(0).edit().putBoolean("wifi",true).apply();s.setVisibility(View.GONE);chooseTv();});
 if(getPreferences(0).getBoolean("wifi",false)){wifi=true;s.setVisibility(View.GONE);status.setText("Wi-Fi: toque para conectar");}

 row(new String[]{"⏻ Energia","Entrada","Mudo"},new int[]{8,11,9});
 row(new String[]{"VOL +","▲","CH +"},new int[]{2,64,0});
 row(new String[]{"◀","OK","▶"},new int[]{7,68,6});
 row(new String[]{"VOL −","▼","CH −"},new int[]{3,65,1});
 row(new String[]{"Voltar","Home","Config."},new int[]{40,124,67});
 row(new String[]{"Lista","Info","Q.View"},new int[]{76,170,26});
 panel.addView(label("Aponte o emissor do celular para a TV.",12,0xff9aacc4)); TextView credit=label("Um produto Zen Time Pro\nDesenvolvido por Douglas Araujo",11,0xff8295ad); credit.setGravity(Gravity.CENTER); panel.addView(credit);}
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
 private void sendWifi(int code,String name){if(!paired){chooseTv();return;}String key=null;switch(code){case 2:request("audio/volumeUp",null);return;case 3:request("audio/volumeDown",null);return;case 0:request("tv/channelUp",null);return;case 1:request("tv/channelDown",null);return;case 8:request("system/turnOff",null);return;case 9:key="MUTE";break;case 64:key="UP";break;case 65:key="DOWN";break;case 7:key="LEFT";break;case 6:key="RIGHT";break;case 68:key="ENTER";break;case 40:key="BACK";break;case 124:key="HOME";break;case 67:key="MENU";break;case 11:key="INPUT";break;case 170:key="INFO";break;case 91:key="EXIT";break;case 76:key="LIST";break;case 26:key="QVIEW";break;}if(key!=null&&pointer!=null){pointer.send("type:button\nname:"+key+"\n\n");}else msg("Comando indisponível neste modo");}
 @Override protected void onDestroy(){if(socket!=null)socket.cancel();if(pointer!=null)pointer.cancel();client.dispatcher().executorService().shutdown();super.onDestroy();}
}
