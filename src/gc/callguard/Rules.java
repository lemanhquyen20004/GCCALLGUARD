package gc.callguard;
import java.util.List;
public final class Rules {
 public static String normalize(String input){
  if(input==null)return "";
  String raw=input.replaceAll("[\\s().-]","");
  if(!raw.matches("[+]?\\d{2,17}"))return "";
  return raw.replaceFirst("^\\+840?", "0");
 }
 public static String match(String n,boolean power,boolean spam,List<String> prefixes,List<String> exact,List<String> reported){
  if(!power||n.isEmpty())return "";
  if(exact.contains(n))return "Số cụ thể";
  String best="";
  for(String prefix:prefixes)if(n.startsWith(prefix)&&prefix.length()>best.length())best=prefix;
  if(!best.isEmpty())return "Đầu số "+best;
  if(spam&&reported.contains(n))return "Số rác";
  return "";
 }
}
