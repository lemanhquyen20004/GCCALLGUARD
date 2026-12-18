import gc.callguard.Rules;
import java.util.*;
public class RuleTest {
 static String check(String input,boolean p,boolean sp){return Rules.match(Rules.normalize(input),p,sp,Arrays.asList("024","02488"),Arrays.asList("0912345678"),Arrays.asList("0987654321"));}
 public static void main(String[] a){
 assert check("+84 24 8812 3456",true,true).equals("Đầu số 02488");
 assert check("02499123456",true,true).equals("Đầu số 024");
 assert check("+84912345678",true,true).equals("Số cụ thể");
 assert check("0912345679",true,true).isEmpty();
 assert check("0987654321",true,false).isEmpty();
 assert check("0987654321",true,true).equals("Số rác");
 assert check("02488123456",false,true).isEmpty();
 assert check(null,true,true).isEmpty();
 System.out.println("Rule tests passed");
 }}
