package gc.callguard;
import android.telecom.*;
import android.app.*;
public class Screen extends CallScreeningService {
 @Override public void onScreenCall(Call.Details call){
  if(call.getCallDirection()!=Call.Details.DIRECTION_INCOMING)return;
  Store db=new Store(this);
  String n="",why="";
  try{
   if(db.power()&&call.getHandle()!=null&&"tel".equals(call.getHandle().getScheme())){
    n=Rules.normalize(call.getHandle().getSchemeSpecificPart());
    if(!n.isEmpty())why=db.check(n);
    if(!n.isEmpty()&&(why.isEmpty()||why.startsWith(Reports.WARN))&&db.failed()&&android.os.Build.VERSION.SDK_INT>=30&&call.getCallerNumberVerificationStatus()==Connection.VERIFICATION_STATUS_FAILED)why="Xác minh thất bại";
   }
  }catch(Exception ignored){why="";}
  boolean warn=why.startsWith(Reports.WARN);
  boolean block=!warn&&!why.isEmpty();
  respondToCall(call,new CallResponse.Builder().setDisallowCall(block).setRejectCall(block).build());
  if(!n.isEmpty())try{db.record(n,why,block);
   if(warn){
    NotificationManager nm=getSystemService(NotificationManager.class);
    if(nm.areNotificationsEnabled()){
     nm.createNotificationChannel(new NotificationChannel("warning","Cảnh báo cuộc gọi",NotificationManager.IMPORTANCE_HIGH));
     nm.notify(10,new Notification.Builder(this,"warning").setSmallIcon(android.R.drawable.stat_notify_error)
      .setContentTitle("Số có nhận xét cộng đồng").setContentText(n+" · "+why)
      .setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).setTimeoutAfter(60000).build());
    }
   }}catch(Exception ignored){}
 }
}
