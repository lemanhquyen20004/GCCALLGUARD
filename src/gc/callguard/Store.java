package gc.callguard;
import android.content.*;
import org.json.*;
import java.util.*;
import java.text.*;
final class Store {
 final SharedPreferences p;
 Store(Context c){p=c.getSharedPreferences("callguard",0);}
 JSONArray rules() throws JSONException{return new JSONArray(p.getString("rules","[[],[],[]]"));}
 JSONArray log() throws JSONException{return new JSONArray(p.getString("log","[]"));}
 boolean power(){return p.getBoolean("power",true);}
 boolean spam(){return p.getBoolean("spam",true);}
 List<String> list(JSONArray items) throws JSONException{
  List<String> result=new ArrayList<>();
  for(int i=0;i<items.length();i++)result.add(items.getString(i));
  return result;
 }
 boolean failed(){return p.getBoolean("failed",false);}
 JSONObject reports() throws JSONException{
  long age=System.currentTimeMillis()-p.getLong("updated",0);
  return age<0||age>7*Reports.DAY?new JSONObject():new JSONObject(p.getString("reports","{}"));
 }
 boolean daily(){return p.getBoolean("daily",true);}
 String check(String num) throws JSONException{
  JSONArray r=rules();
  String personal=Rules.match(num,power(),spam(),list(r.getJSONArray(0)),list(r.getJSONArray(1)),list(r.getJSONArray(2)));
  if(!personal.isEmpty()||!power()||!p.getBoolean("community",true))return personal;
  return Reports.decide(reports().optString(num,null),p.getBoolean("fraud",true),p.getBoolean("ads",false));
 }
 String load() throws JSONException{
  return new JSONObject().put("power",power()).put("spam",spam()).put("failed",failed()).put("rules",rules()).put("log",log())
   .put("daily",daily()).put("community",p.getBoolean("community",true)).put("fraud",p.getBoolean("fraud",true)).put("ads",p.getBoolean("ads",false))
   .put("reports",reports()).put("updated",p.getLong("updated",0)).put("status",p.getString("status","")).toString();
 }
 boolean save(String data) throws JSONException{
  JSONObject o=new JSONObject(data);
  JSONArray r=o.getJSONArray("rules");
  if(r.length()!=3)return false;
  for(int i=0;i<3;i++)for(String n:list(r.getJSONArray(i)))if(!n.matches(i==0?"[+]?\\d{2,14}":"[+]?\\d{7,15}"))return false;
  return p.edit().putBoolean("community",o.getBoolean("community")).putBoolean("daily",o.getBoolean("daily"))
   .putBoolean("fraud",o.getBoolean("fraud")).putBoolean("ads",o.getBoolean("ads")).putString("rules",r.toString()).putBoolean("power",o.getBoolean("power")).putBoolean("failed",o.getBoolean("failed")).putBoolean("spam",o.getBoolean("spam")).commit();
 }
 void record(String n,String why,boolean block)throws JSONException{
  JSONArray old=log(),entries=new JSONArray();
  entries.put(new JSONObject().put("n",n).put("blocked",block).put("why",why.isEmpty()?"Không khớp quy tắc":why)
   .put("time",new SimpleDateFormat("HH:mm dd/MM",Locale.ROOT).format(new Date())));
  for(int i=0;i<Math.min(199,old.length());i++)entries.put(old.get(i));
  p.edit().putString("log",entries.toString()).apply();
 }
}
