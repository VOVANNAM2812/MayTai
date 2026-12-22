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
 volatile boolean cancel;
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
  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(mint));add(progress,12,14);
  status=label("Lưu vào Download/Mây Tải",15,dim);add(status,-2,6);
  stop=button("Hủy tải",v->{cancel=true;stop.setEnabled(false);status.setText("Đang hủy…");new Thread(()->YoutubeDL.getInstance().destroyProcessById("may")).start();});add(stop,48,10);stop.setVisibility(8);
  open=button("Mở tệp vừa tải",v->{try{startActivity(new Intent(Intent.ACTION_VIEW,file).addFlags(1));}catch(Exception e){status.setText("Hãy mở bằng ứng dụng Tệp trong Download/Mây Tải.");}});add(open,50,10);open.setVisibility(8);
  add(label("YouTube  ·  Facebook  ·  TikTok  ·  Instagram\nSoundCloud  ·  X  ·  Vimeo  ·  Link trực tiếp",14,dim),-2,26);
  add(label("Chỉ tải nội dung bạn có quyền lưu. Giữ ứng dụng mở trong khi tải.",13,0xff91a8bd),-2,14);
  if(Intent.ACTION_SEND.equals(getIntent().getAction()))fill(getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT));
 }
 void fill(CharSequence s){if(s!=null){Matcher m=Pattern.compile("https?://\\S+").matcher(s);input.setText(m.find()?m.group():s);}}
 void lock(boolean on){
  busy=on;root.setKeepScreenOn(on);
  for(View v:new View[]{input,paste,start,music,video,format})v.setEnabled(!on);
  start.setText(on?"Đang xử lý…":"↓   Tải xuống");refresh();stop.setVisibility(on?0:8);stop.setEnabled(on);
  progress.setIndeterminate(on);
 }
 void report(String msg,int percent){runOnUiThread(()->{if(!cancel){status.setText(msg);progress.setIndeterminate(percent<0);if(percent>=0)progress.setProgress(percent);}});}
 void check() throws IOException {if(cancel)throw new IOException("cancel");}
 void download(){
  String url=value(input);
  if(!url.matches("https?://\\S+")||Uri.parse(url).getHost()==null){input.setError("Dán một link http hoặc https");return;}
  String fmt=value(format).toLowerCase(Locale.ROOT), q=value(quality);
  cancel=false;lock(true);open.setVisibility(8);status.setText("Đang đọc liên kết…");
  new Thread(()->{
   File dir=new File(getCacheDir(),UUID.randomUUID().toString());dir.mkdir();
   try{
    YoutubeDL engine=YoutubeDL.getInstance();engine.init(this);FFmpeg.getInstance().init(this);check();
    YoutubeDLRequest r=new YoutubeDLRequest(url);
    r.addOption("--no-playlist");r.addOption("--playlist-items","1");r.addOption("--newline");r.addOption("--socket-timeout","20");
    r.addOption("-o",dir+"/%(title).60s.%(ext)s");
    if(audio){
     r.addOption("-f","ba/b");r.addOption("-x");r.addOption("--audio-format",fmt.equals("ogg")?"vorbis":fmt);
     if(q.contains("kbps"))r.addOption("--audio-quality",q.split(" ")[0]+"K");
    }else{
     r.addOption("-f","bv*+ba/b");
     r.addOption("-S",(q.endsWith("p")?"height:"+q.replace("p","")+",":"")+(fmt.equals("webm")?"ext:webm:webm":"ext:mp4:m4a"));
     if(!fmt.equals("gốc"))r.addOption("--recode-video",fmt);
    }
    engine.execute(r,"may",(p,eta,line)->{
     if(p>=0&&p<100)report("Đang tải   "+p.intValue()+"%"+(eta>0?"   ·   Còn khoảng "+eta+" giây":""),p.intValue());
     else if(p>=100||line.startsWith("[ExtractAudio]"))report("Đang xử lý tệp…",-1);
     return kotlin.Unit.INSTANCE;
    });
    check();
    File best=null;
    for(File f:dir.listFiles())if(f.isFile()&&!f.getName().endsWith(".part")&&(best==null||f.length()>best.length()))best=f;
    if(best==null||best.length()==0)throw new IOException("Không có dữ liệu");
    report("Đang lưu…",-1);file=save(best);
    report("Đã lưu vào Download/Mây Tải\n"+best.getName(),100);runOnUiThread(()->open.setVisibility(0));
   }catch(Exception e){
    String msg=String.valueOf(e.getMessage());if(msg.length()>330)msg=msg.substring(msg.length()-330);
    report("Không tải được. Kiểm tra link công khai hoặc thử định dạng khác.\n"+msg,0);
   }finally{
    File[] files=dir.listFiles();if(files!=null)for(File f:files)f.delete();dir.delete();
    runOnUiThread(()->{lock(false);if(cancel&&open.getVisibility()!=0){progress.setProgress(0);status.setText("Đã hủy tải.");}});
   }
  }).start();
 }
 Uri save(File f)throws Exception{
  ContentResolver cr=getContentResolver();ContentValues c=new ContentValues();
  c.put("_display_name",f.getName());c.put("relative_path","Download/Mây Tải");c.put("is_pending",1);
  String ext=f.getName().substring(f.getName().lastIndexOf('.')+1);
  String mime=android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
  if(mime!=null)c.put("mime_type",mime);
  Uri u=cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,c);if(u==null)throw new IOException("Không tạo được tệp");
  try{
   try(InputStream in=new FileInputStream(f);OutputStream out=cr.openOutputStream(u)){
    byte[] buf=new byte[131072];int n;while((n=in.read(buf))!=-1){check();out.write(buf,0,n);}
   }
   c.clear();c.put("is_pending",0);cr.update(u,c,null,null);return u;
  }catch(Exception e){cr.delete(u,null,null);throw e;}
 }
}
