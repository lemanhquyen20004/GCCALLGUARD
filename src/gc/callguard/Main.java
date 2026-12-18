package gc.callguard;
import android.app.Activity;
import android.app.role.RoleManager;
import android.os.Bundle;
import android.webkit.*;
import android.view.*;
import android.widget.Toast;
public class Main extends Activity {
 private WebView web;
 private RoleManager roles;
 private Store db;
 private boolean ready;
 private static final String ROLE=RoleManager.ROLE_CALL_SCREENING;
 private static final String URL="file:///android_asset/index.html";
 public class Bridge{
  @JavascriptInterface public String state(){try{return db.load();}catch(Exception e){return "";}}
  @JavascriptInterface public boolean save(String data){try{
   boolean was=db.daily();
   if(!db.save(data))return false;
   if(was!=db.daily())Update.schedule(Main.this,db.daily());
   return true;
  }catch(Exception e){return false;}}
  @JavascriptInterface public void sync(){
   new Thread(()->{
    Update.sync(getApplicationContext());
    runOnUiThread(()->{if(!isDestroyed())web.evaluateJavascript("updated()",null);});
   }).start();
  }
  @JavascriptInterface public boolean alerts(){return getSystemService(android.app.NotificationManager.class).areNotificationsEnabled();}
  @JavascriptInterface public void notifyPermission(){
   runOnUiThread(()->{
    if(android.os.Build.VERSION.SDK_INT>=33&&!shouldShowRequestPermissionRationale("android.permission.POST_NOTIFICATIONS")&&!db.p.getBoolean("asked",false)){
     db.p.edit().putBoolean("asked",true).apply();
     requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},2);
    }else startActivity(new android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()));
   });
  }
  @JavascriptInterface public boolean active(){return roles!=null&&roles.isRoleHeld(ROLE);}
  @JavascriptInterface public void request(){
   runOnUiThread(()->{
    try{
     if(roles!=null&&roles.isRoleAvailable(ROLE))startActivityForResult(roles.createRequestRoleIntent(ROLE),1);
     else throw new IllegalStateException();
    }catch(Exception e){Toast.makeText(Main.this,"Hãy chọn GC CALLGUARD trong Cài đặt ứng dụng mặc định của Android",Toast.LENGTH_LONG).show();}
   });
  }
  @JavascriptInterface public String check(String number){
   try{return db.check(Rules.normalize(number));}catch(Exception e){return "Lỗi đọc quy tắc";}
  }
  @JavascriptInterface public void clearLog(){db.p.edit().remove("log").apply();}
 }
 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  roles=getSystemService(RoleManager.class); db=new Store(this);
  Update.schedule(this,db.daily());
  web=new WebView(this);web.setBackgroundColor(0xff07070b);
  if(android.os.Build.VERSION.SDK_INT>=35) web.setOnApplyWindowInsetsListener((v,in)->{
   android.graphics.Insets a=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
   ViewGroup.MarginLayoutParams lp=(ViewGroup.MarginLayoutParams)v.getLayoutParams();
   if(lp.leftMargin!=a.left||lp.rightMargin!=a.right||lp.topMargin!=a.top||lp.bottomMargin!=a.bottom){
    lp.setMargins(a.left,a.top,a.right,a.bottom);v.setLayoutParams(lp);
   }
   return WindowInsets.CONSUMED;
  });
  setContentView(web);
  WebSettings config=web.getSettings();
  config.setAllowFileAccess(false);config.setAllowContentAccess(false);
  config.setBlockNetworkLoads(true);config.setJavaScriptEnabled(true);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){return true;}
   @Override public void onPageFinished(WebView v,String url){ready=URL.equals(url);}
  });
  web.addJavascriptInterface(new Bridge(),"Guard");
  web.loadUrl(URL);
 }
 @Override public void onResume(){super.onResume();if(ready)web.evaluateJavascript("refresh()",null);}
 @Override public void onBackPressed(){web.evaluateJavascript("back()",res->{if(!"true".equals(res))finish();});}
 @Override public void onDestroy(){web.destroy();super.onDestroy();}
}
