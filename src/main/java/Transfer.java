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


import android.os.*;
import android.media.MediaMetadataRetriever;

public class Transfer extends Service {
 static volatile boolean active;
 static volatile int down,encode;
 static volatile String message="Lưu vào Download/Mây Tải",bytes="",stage="Chờ",link="",fmt="",quality="";
 static volatile Uri file;
 static volatile boolean audio;
 volatile boolean cancel;
 volatile java.lang.Process converter;
 NotificationManager nm;
 Handler handler=new Handler(Looper.getMainLooper());
 long last;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  super.onCreate();nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("tasks","Tiến trình tải",NotificationManager.IMPORTANCE_LOW));
 }
 Notification note(boolean running){
  PendingIntent show=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=new Notification.Builder(this,"tasks").setSmallIcon(android.R.drawable.stat_sys_download)
   .setContentIntent(show).setContentTitle("Mây Tải  ·  "+fmt.toUpperCase(Locale.ROOT))
   .setContentText(message).setOnlyAlertOnce(true).setOngoing(running).setAutoCancel(!running);
  if(running){
   int p=down<100?down:encode;
   b.setProgress(100,Math.max(0,p),p<0).addAction(new Notification.Action.Builder(null,"Hủy",PendingIntent.getService(this,1,new Intent(this,Transfer.class).setAction("cancel"),PendingIntent.FLAG_IMMUTABLE)).build());
  }
  return b.build();
 }
 void report(String s){
  message=s;
  long now=SystemClock.elapsedRealtime();
  if(now-last>550){last=now;nm.notify(12,note(true));}
 }
 void abort(){
  cancel=true;message="Đang hủy…";
  new Thread(()->{java.lang.Process p=converter;if(p!=null)p.destroyForcibly();YoutubeDL.getInstance().destroyProcessById("may");}).start();
 }
 public void onTimeout(int id,int type){abort();stopSelf();}
 public int onStartCommand(Intent i,int flags,int id){
  if(i==null||"cancel".equals(i.getAction())){if(active)abort();else stopSelf();return START_NOT_STICKY;}
  if(active)return START_NOT_STICKY;
  active=true;cancel=false;down=-1;encode=0;stage="Chờ";bytes="";file=null;
  link=i.getStringExtra("url");fmt=i.getStringExtra("fmt");audio=i.getBooleanExtra("audio",false);quality=i.getStringExtra("quality");
  message="Đang đọc liên kết…";nm.cancel(13);startForeground(12,note(true));
  new Thread(this::work,"MayTransfer").start();return START_NOT_STICKY;
 }
 void check()throws IOException{if(cancel)throw new IOException("cancel");}
 static long num(String s){try{return Long.parseLong(s);}catch(Exception e){return 0;}}
 void tick(String line){
  if(cancel)return;
  String[] a=line.trim().split("\\|");
  if(a.length>=4&&a[0].equals("MAY")){
   long n=num(a[1]),total=num(a[2]);
   down=total>0?(int)Math.min(99,n*100/total):-1;
   bytes=android.text.format.Formatter.formatShortFileSize(this,n)+(total>0?" / "+android.text.format.Formatter.formatShortFileSize(this,total):"");
   if(num(a[3])>0)bytes+="  ·  "+android.text.format.Formatter.formatShortFileSize(this,num(a[3]))+"/s";
   report("Đang tải "+(down>=0?down+"%   ":"")+bytes);
  }else if(line.startsWith("[Merger]")){down=100;encode=-1;stage="Đang ghép";report("Đang ghép hình và tiếng…");}
 }
 void work(){
  PowerManager.WakeLock wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"May:transfer");
  File dir=new File(getCacheDir(),UUID.randomUUID().toString());
  try{
   wake.acquire(6*60*60*1000L);dir.mkdir();
   YoutubeDL engine=YoutubeDL.getInstance();engine.init(this);FFmpeg.getInstance().init(this);check();
   YoutubeDLRequest r=new YoutubeDLRequest(link);
   r.addOption("--no-playlist");r.addOption("--playlist-items","1");r.addOption("--newline");r.addOption("--socket-timeout","20");
   r.addOption("--progress-template","download:MAY|%(progress.downloaded_bytes)s|%(progress.total_bytes)s|%(progress.speed)d");
   r.addOption("-o",dir+"/%(title).60s.%(ext)s");
   r.addOption("-f",audio?"ba/b":"bv*+ba/b");
   if(!audio)r.addOption("-S",(quality.endsWith("p")?"height:"+quality.replace("p","")+",":"")+(fmt.equals("webm")?"ext:webm:webm":"ext:mp4:m4a"));
   engine.execute(r,"may",(p,eta,line)->{tick(line);return kotlin.Unit.INSTANCE;});
   check();down=100;
   File source=null;
   for(File f:dir.listFiles())if(f.isFile()&&!f.getName().endsWith(".part")&&(source==null||f.length()>source.length()))source=f;
   if(source==null||source.length()==0)throw new IOException("Không có dữ liệu");
   File result=source;
   if(audio||(!fmt.equals("gốc")&&!source.getName().toLowerCase(Locale.ROOT).endsWith("."+fmt)))result=convert(source);
   else {stage="Không cần";encode=0;}
   check();report("Đang lưu…");file=save(result);
   message="Đã lưu vào Download/Mây Tải\n"+(encode==100?result.getName().substring(4):result.getName());
  }catch(Exception e){
   String msg=String.valueOf(e.getMessage());if(msg.length()>300)msg=msg.substring(msg.length()-300);
   message=cancel?"Đã hủy tải.":"Không tải được. "+msg;
   if(down<0)down=0;if(encode<0)encode=0;stage="Đã dừng";
  }finally{
   if(wake.isHeld())wake.release();
   File[] items=dir.listFiles();if(items!=null)for(File f:items)f.delete();dir.delete();
   handler.post(()->{active=false;stopForeground(STOP_FOREGROUND_REMOVE);nm.notify(13,note(false));stopSelf();});
  }
 }
 File convert(File src)throws Exception{
  stage="Đang chuyển";encode=-1;report("Đang chuyển mã…");
  long duration=0;MediaMetadataRetriever meta=new MediaMetadataRetriever();
  try{meta.setDataSource(src.getPath());duration=num(meta.extractMetadata(9));}catch(Exception ignored){}finally{meta.release();}
  String name=src.getName().replaceFirst("\\.[^.]+$","")+"."+fmt;
  File out=new File(src.getParentFile(),"out-"+name);
  List<String> cmd=new ArrayList<>(Arrays.asList(getApplicationInfo().nativeLibraryDir+"/libffmpeg.so","-nostdin","-loglevel","error","-progress","pipe:1","-i",src.getPath()));
  if(audio){
   Collections.addAll(cmd,"-vn","-map","0:a:0");
   if(quality.contains("kbps"))Collections.addAll(cmd,"-b:a",quality.split(" ")[0]+"k");
   if(fmt.equals("ogg"))Collections.addAll(cmd,"-c:a","libvorbis");
  }else if(fmt.equals("mkv"))Collections.addAll(cmd,"-c","copy");
  cmd.add(out.getPath());ProcessBuilder pb=new ProcessBuilder(cmd).redirectErrorStream(true);
  String base=getNoBackupFilesDir()+"/youtubedl-android/packages/";
  pb.environment().put("LD_LIBRARY_PATH",base+"ffmpeg/usr/lib:"+base+"python/usr/lib");
  check();converter=pb.start();String err="";
  try(BufferedReader reader=new BufferedReader(new InputStreamReader(converter.getInputStream()))){
   String l;while((l=reader.readLine())!=null){
    check();
    if(l.startsWith("out_time_us=")){
     long ms=Math.max(0,num(l.substring(12))/1000);
     encode=duration>0?(int)Math.min(99,100*ms/duration):-1;
     stage=encode>=0?encode+"%":ms/1000+" giây";report("Đang chuyển mã  "+stage);
    }else if(!l.contains("="))err=l;
   }
   if(converter.waitFor()!=0||out.length()==0)throw new IOException("FFmpeg "+err);
  }finally{converter.destroy();converter=null;}
  encode=100;stage="100%";return out;
 }
 Uri save(File f)throws Exception{
  ContentResolver cr=getContentResolver();ContentValues c=new ContentValues();
  c.put("_display_name",encode==100?f.getName().substring(4):f.getName());c.put("relative_path","Download/Mây Tải");c.put("is_pending",1);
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

