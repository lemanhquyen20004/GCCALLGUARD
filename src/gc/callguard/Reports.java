package gc.callguard;
import java.util.*;
import java.util.regex.*;

final class Reports {
 static final long DAY=86400000L;
 static final Pattern CARD=Pattern.compile("<a class=\"(an-card an-phone|mini-card)\" href=\"/(0[235789][0-9]{8,9})\\.html\"[^>]*>(.{1,1800}?)</a>",Pattern.DOTALL);
 static final Pattern NUMBER=Pattern.compile("<span class=\"mono\">([0-9 ]{10,16})</span>");
 static final Pattern LABEL=Pattern.compile("<span class=\"badge badge-[a-z-]+\">(Lừa đảo|Quảng cáo|Làm phiền|Đáng ngờ)</span>");
 static final Pattern COUNT=Pattern.compile("Nhận xét(?: mới \\(7 ngày\\))?:\\s*</span><b>([1-9][0-9]{0,5})</b>");
 static final String WARN="Cảnh báo · ";
 static Map<String,String> parse(String html,boolean recent){
  Map<String,String> entries=new LinkedHashMap<>();
  Matcher card=CARD.matcher(html);
  while(card.find()){
   if(recent!=card.group(1).equals("mini-card"))continue;
   String body=card.group(3);
   Matcher label=LABEL.matcher(body),count=COUNT.matcher(body);
   if(!label.find()||(!recent&&!count.find()))continue;
   String number=card.group(2),kind=label.group(1);
   Matcher printed=NUMBER.matcher(body);
   if(!printed.find()||!Rules.normalize(printed.group(1)).equals(number))continue;
   String value=kind+"|"+(recent?"1":count.group(1));
   String old=entries.put(number,value);
   if(old!=null&&!old.equals(value))entries.put(number,"Đáng ngờ|1");
  }
  return entries;
 }
 static String decide(String entry,boolean fraud,boolean nuisance){
  if(entry==null)return "";
  String[] fields=entry.split("\\|");
  String label=fields[0];
  int count=Integer.parseInt(fields[1]);
  boolean blocked=label.equals("Lừa đảo")&&fraud&&count>=5
   ||(label.equals("Quảng cáo")||label.equals("Làm phiền"))&&nuisance&&count>=3;
  return (blocked?"":WARN)+"Trang Trắng · "+label+" ("+count+" nhận xét)";
 }
}
