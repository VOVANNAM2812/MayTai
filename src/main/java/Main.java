package vn.may.linkmedia;

import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.*;

public class Main extends Activity {
 final int mint=0xff72f1c9, ink=0xff0b1623, panel=0xff192a3b, dim=0xffafc2d6, white=0xfff6faff;
 LinearLayout root;
 EditText input;
 TextView status,video,music,format,quality,start,stop,open,paste;
 ProgressBar progress;
 boolean audio,busy;
 TextView dl,enc; ProgressBar encoding;
 Uri file;
 String[] movies={"MP4","MKV","WEBM","MOV","AVI","Gốc"}, songs={"MP3","M4A","FLAC","WAV","OPUS","AAC","OGG"};
 String[] heights={"Tốt nhất","2160p","1440p","1080p","720p","480p","360p","240p","144p"},rates={"192 kbps","320 kbps","256 kbps","128 kbps","96 kbps"};
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(16));return b;}
 TextView label(String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER_VERTICAL);v.setLineSpacing(dp(2),1);return v;
 }
 void add(View v,int h,int gap){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,h<0?h:dp(h));p.topMargin=dp(gap);root.addView(v,p);
 }
 TextView button(String s,View.OnClickListener click){
  TextView t=label(s,16,white);t.setGravity(Gravity.CENTER);t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
  t.setBackground(bg(panel));t.setOnClickListener(click);return t;
 }
 void pair(View l,View r,int top,float weight){
  LinearLayout row=new LinearLayout(this);row.addView(l,new LinearLayout.LayoutParams(0,-1,weight));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.leftMargin=dp(10);row.addView(r,p);add(row,54,top);
 }
 void choose(TextView target,String[] list,String title){
  new AlertDialog.Builder(this).setTitle(title).setItems(list,(d,i)->{target.setText(list[i]+"   ▾");refresh();}).show();
 }
 void refresh(){
  boolean lossless=audio&&value(format).matches("FLAC|WAV");
  quality.setEnabled(!lossless&&!busy);quality.setAlpha(lossless?.45f:1);
  if(lossless)quality.setText("Giữ nguyên");
  else if(value(quality).equals("Giữ nguyên"))quality.setText(rates[0]+"   ▾");
 }
 String value(TextView v){return v.getText().toString().replace("▾","").trim();}
 void mode(boolean a){
  audio=a;
  for(TextView t:new TextView[]{music,video}){
   boolean on=(t==music)==audio;t.setBackground(bg(on?0xff214844:panel));t.setTextColor(on?mint:dim);
  }
  format.setText((a?songs:movies)[0]+"   ▾");quality.setText((a?rates:heights)[0]+"   ▾");refresh();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(ink);
  scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;});
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(24),dp(22),dp(28));scroll.addView(root);
  setContentView(scroll);
  TextView brand=label("Mây Tải",27,white);brand.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);brand.setCompoundDrawablesWithIntrinsicBounds(R.drawable.cloud,0,0,0);brand.setCompoundDrawablePadding(dp(14));add(brand,56,0);
  add(label("Liên kết nhạc hoặc video",15,dim),-2,26);
  input=new EditText(this);input.setSingleLine();input.setInputType(17);input.setHint("https://…");input.setHintTextColor(dim);input.setTextSize(16);input.setBackground(bg(panel));input.setPadding(dp(15),0,dp(12),0);
  paste=button("Dán",v->{ClipData clip=getSystemService(ClipboardManager.class).getPrimaryClip();if(clip!=null&&clip.getItemCount()>0)fill(clip.getItemAt(0).getText());});paste.setTextColor(mint);pair(input,paste,9,3);
  video=button("▶   Video",v->mode(false));music=button("♫   Âm thanh",v->mode(true));pair(video,music,22,1);
  add(label("Định dạng và chất lượng",15,dim),-2,22);
  format=button("",v->choose(format,audio?songs:movies,"Định dạng"));
  quality=button("",v->choose(quality,audio?rates:heights,audio?"Tốc độ bit":"Độ cao ưu tiên"));
  pair(format,quality,9,1);mode(false);
  start=button("↓   Tải xuống",v->download());start.setBackground(bg(mint));start.setTextColor(ink);add(start,58,24);
  dl=label("Tải xuống",14,mint);add(dl,-2,16);progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(mint));add(progress,12,2);enc=label("Chuyển mã",14,dim);add(enc,-2,8);encoding=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);encoding.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff9dbaff));add(encoding,12,2);
  status=label("Lưu vào Download/Mây Tải",15,dim);add(status,-2,6);
  stop=button("Hủy tải",v->{startService(new Intent(this,Transfer.class).setAction("cancel"));});add(stop,48,10);stop.setVisibility(8);
  open=button("Mở tệp vừa tải",v->{try{startActivity(new Intent(Intent.ACTION_VIEW,file).addFlags(1));}catch(Exception e){status.setText("Hãy mở bằng ứng dụng Tệp trong Download/Mây Tải.");}});add(open,50,10);open.setVisibility(8);
  add(label("YouTube  ·  Facebook  ·  TikTok  ·  Instagram\nSoundCloud  ·  X  ·  Vimeo  ·  Link trực tiếp",14,dim),-2,26);
  add(label("Chỉ tải nội dung bạn có quyền lưu. Có thể chuyển ứng dụng khi tải.",13,0xff91a8bd),-2,14);
  if(Intent.ACTION_SEND.equals(getIntent().getAction()))fill(getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT));
 }
 void fill(CharSequence s){if(s!=null){Matcher m=Pattern.compile("https?://\\S+").matcher(s);input.setText(m.find()?m.group():s);}}
 void lock(boolean on){
  busy=on;
  for(View v:new View[]{input,paste,start,music,video,format})v.setEnabled(!on);
  start.setText(on?"Đang xử lý…":"↓   Tải xuống");refresh();stop.setVisibility(on?0:8);stop.setEnabled(on);
  
 }
 final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 final Runnable update=new Runnable(){
  public void run(){
   if(busy!=Transfer.active)lock(Transfer.active);
   file=Transfer.file;open.setVisibility(file!=null&&!busy?0:8);status.setText(Transfer.message);
   int n=Transfer.down,c=Transfer.encode;
   progress.setIndeterminate(n<0);progress.setProgress(Math.max(0,n));
   encoding.setIndeterminate(c<0);encoding.setProgress(Math.max(0,c));
   dl.setText("Tải xuống   "+(n<0?"":n+"%  ")+Transfer.bytes);
   enc.setText("Chuyển mã   "+Transfer.stage);
   handler.postDelayed(this,busy?200:700);
  }
 };
 protected void onStart(){
  super.onStart();
  if(Transfer.active){
   input.setText(Transfer.link);mode(Transfer.audio);format.setText(Transfer.fmt.toUpperCase(Locale.ROOT)+"   ▾");quality.setText(Transfer.quality+"   ▾");
  }
  update.run();
 }
 protected void onStop(){handler.removeCallbacks(update);super.onStop();}
 protected void onNewIntent(Intent i){super.onNewIntent(i);if(!Transfer.active&&Intent.ACTION_SEND.equals(i.getAction()))fill(i.getCharSequenceExtra(Intent.EXTRA_TEXT));}
 void download(){
  String url=value(input);
  if(!url.matches("https?://\\S+")||Uri.parse(url).getHost()==null){input.setError("Dán một link http hoặc https");return;}
  if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!getPreferences(0).getBoolean("asked",false)){
   getPreferences(0).edit().putBoolean("asked",true).apply();
   requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);return;
  }
  lock(true);
  startForegroundService(new Intent(this,Transfer.class).putExtra("url",url).putExtra("audio",audio).putExtra("fmt",value(format).toLowerCase(Locale.ROOT)).putExtra("quality",value(quality)));
 }
 public void onRequestPermissionsResult(int code,String[] keys,int[] results){super.onRequestPermissionsResult(code,keys,results);if(code==1)download();}
}
