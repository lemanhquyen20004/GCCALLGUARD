package gc.callguard;
import android.app.job.*;
import android.content.*;
import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

public class Update extends JobService {
 private static final int JOB=29;
 private static final AtomicBoolean busy=new AtomicBoolean();
 static void schedule(Context c,boolean enable){
  JobScheduler jobs=c.getSystemService(JobScheduler.class);
  if(!enable){jobs.cancel(JOB);return;}
  if(jobs.getPendingJob(JOB)==null)jobs.schedule(new JobInfo.Builder(JOB,new ComponentName(c,Update.class))
   .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).setPeriodic(Reports.DAY).build());
 }
 static Map<String,String> fetch(String path) throws IOException{
  HttpURLConnection con=(HttpURLConnection)new URL("https://www.trangtrang.com/phan-tich/"+path).openConnection();
  con.setInstanceFollowRedirects(false);
  con.setConnectTimeout(8000);con.setReadTimeout(10000);
  con.setRequestProperty("User-Agent","GC-CallGuard/1.1 (Android)");
  try{
   if(con.getResponseCode()!=200)throw new IOException("HTTP "+con.getResponseCode());
   try(InputStream in=con.getInputStream()){
    ByteArrayOutputStream out=new ByteArrayOutputStream();
    byte[] bytes=new byte[8192];
    int size;
    while((size=in.read(bytes))!=-1){
     if(out.size()+size>512000)throw new IOException("Page too large");
     out.write(bytes,0,size);
    }
    return Reports.parse(out.toString("UTF-8"),path.equals("nhan-xet-moi"));
   }
  }finally{con.disconnect();}
 }
 static String sync(Context c){
  if(!busy.compareAndSet(false,true))return "Đang tải dữ liệu";
  Store db=new Store(c);
  try{
   String month=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).format(DateTimeFormatter.ofPattern("yyyy/MM",Locale.ROOT));
   Map<String,String> week=fetch("moi-cap-nhat");
   if(week.isEmpty())throw new IOException("No entries");
   Map<String,String> all=fetch("nhan-xet-moi");
   if(all.isEmpty())throw new IOException("No recent entries");
   all.putAll(week);
   String status="Đã cập nhật";
   try{
    Map<String,String> top=fetch("bao-cao/"+month);
    if(top.isEmpty())throw new IOException("Empty report");
    for(Map.Entry<String,String> item:top.entrySet()){
     String old=week.get(item.getKey());
     if(old==null||old.split("\\|")[0].equals(item.getValue().split("\\|")[0]))all.put(item.getKey(),item.getValue());
     else all.put(item.getKey(),"Đáng ngờ|1");
    }
   }catch(IOException missing){status="Chỉ tải được dữ liệu gần đây";}
   if(!db.p.edit().putString("reports",new JSONObject(all).toString()).putLong("updated",System.currentTimeMillis()).putString("status",status).commit())throw new IOException("Cache write failed");
   return status;
  }catch(Exception ex){
   String status="Cập nhật lỗi. Giữ dữ liệu cũ nếu còn hạn.";
   db.p.edit().putString("status",status).apply();
   return status;
  }finally{busy.set(false);}
 }
 private Thread worker;
 @Override public boolean onStartJob(JobParameters params){
  worker=new Thread(()->{
   Store db=new Store(this);
   if(db.p.getBoolean("daily",true)&&System.currentTimeMillis()-db.p.getLong("updated",0)>Reports.DAY/2)sync(this);
   if(!Thread.currentThread().isInterrupted())jobFinished(params,false);
  });
  worker.start();return true;
 }
 @Override public boolean onStopJob(JobParameters params){worker.interrupt();return true;}
}
