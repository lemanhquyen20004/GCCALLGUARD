package gc.callguard;
import java.nio.file.*;
import java.util.*;
public class ReportTest {
 public static void main(String[] args)throws Exception{
  String html="<a class=\"an-card an-phone\" href=\"/0900000000.html\"><span class=\"mono\">090 0000000</span><span class=\"badge badge-danger\">Lừa đảo</span><span>Nhận xét mới (7 ngày): </span><b>5</b></a>";
  String entry=Reports.parse(html,false).get("0900000000");
  assert "Lừa đảo|5".equals(entry);
  assert Reports.parse(html.replace("Nhận xét mới (7 ngày)","Lượt tìm kiếm"),false).isEmpty();
  assert Reports.parse(html.replace("090 0000000","090 0000001"),false).isEmpty();
  assert !Reports.decide(entry,true,false).startsWith(Reports.WARN);
  assert Reports.decide(entry,false,true).startsWith(Reports.WARN);
  assert Reports.decide("Lừa đảo|4",true,true).startsWith(Reports.WARN);
  assert Reports.decide("Quảng cáo|3",true,false).startsWith(Reports.WARN);
  assert !Reports.decide("Làm phiền|3",true,true).startsWith(Reports.WARN);
  assert Reports.decide("Đáng ngờ|20",true,true).startsWith(Reports.WARN);
  assert Reports.decide(null,true,true).isEmpty();
  Map<String,String> all=new HashMap<>();
  for(String file:args){
   Map<String,String> parsed=Reports.parse(Files.readString(Paths.get(file)),file.endsWith("nhan-xet-moi"));
   System.out.println(file+" "+parsed.size());
   assert !parsed.isEmpty();
   all.putAll(parsed);
  }
  System.out.println("Reports OK. Unique numbers: "+all.size());
 }
}
