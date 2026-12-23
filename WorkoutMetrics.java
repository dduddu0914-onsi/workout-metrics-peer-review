package review.workout;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure calculations for existing journal rows; no UI, Android or database dependency. */
public final class WorkoutMetrics {
  public static final int UNKNOWN=-1, WEIGHT=0, RUN=1, PLANK=2;
  private static final String N="([0-9]+(?:\\.[0-9]+)?)";
  private static final Pattern WEIGHT_DETAIL=Pattern.compile(N+" kg · "+N+"회");
  private static final Pattern RUN_DETAIL=Pattern.compile(N+" km · "+N+"분");
  private static final Pattern PLANK_DETAIL=Pattern.compile(N+"초 · "+N+"세트");
  private WorkoutMetrics() {}
  public static int mode(String category,String exercise){
    if(category==null||exercise==null||exercise.trim().isEmpty())return UNKNOWN;
    if("러닝".equals(category))return ("이지런".equals(exercise)||"템포런".equals(exercise)||"인터벌".equals(exercise))?RUN:UNKNOWN;
    if("플랭크".equals(exercise))return "코어".equals(category)?PLANK:UNKNOWN;
    if("이지런".equals(exercise)||"템포런".equals(exercise)||"인터벌".equals(exercise))return UNKNOWN;
    return ("하체".equals(category)||"등".equals(category)||"가슴".equals(category)||"어깨".equals(category)||"팔".equals(category)||"코어".equals(category))?WEIGHT:UNKNOWN;
  }
  public static Calendar monday(Calendar selected){Calendar day=(Calendar)selected.clone();day.add(Calendar.DAY_OF_MONTH,-((day.get(Calendar.DAY_OF_WEEK)-Calendar.MONDAY+7)%7));return day;}
  public static String firstHint(int mode){return mode==RUN?"거리 (km)":mode==PLANK?"유지 시간 (초)":"중량 (kg, 맨몸은 0)";}
  public static String secondHint(int mode){return mode==RUN?"걸린 시간 (분)":mode==PLANK?"세트 수":"반복 횟수";}
  public static String firstError(int mode){return mode==RUN?"0.01~500 km를 입력하세요.":mode==PLANK?"1~3,600 사이 정수 초를 입력하세요.":"0~1,500 kg를 입력하세요.";}
  public static String secondError(int mode){return mode==RUN?"0.1~2,880분을 입력하세요.":mode==PLANK?"1~1,000 사이 정수 세트를 입력하세요.":"1~1,000 사이 정수 횟수를 입력하세요.";}
  public static double number(String value){String s=value.trim().replace(',','.');if(!s.matches("[0-9]+(\\.[0-9]+)?"))throw new NumberFormatException();double n=Double.parseDouble(s);if(Double.isInfinite(n)||Double.isNaN(n))throw new NumberFormatException();return n;}
  public static boolean validFirst(int m,double a){return m>=WEIGHT&&m<=PLANK&&a>=(m==RUN?0.01:m==PLANK?1:0)&&a<=(m==RUN?500:m==PLANK?3600:1500)&&(m!=PLANK||a==Math.rint(a));}
  public static boolean validSecond(int m,double b){return m>=WEIGHT&&m<=PLANK&&b>=(m==RUN?0.1:1)&&b<=(m==RUN?2880:1000)&&(m==RUN||b==Math.rint(b));}
  public static String fmt(BigDecimal n){return n.stripTrailingZeros().toPlainString();}
  public static String fmt(double n){return fmt(BigDecimal.valueOf(n));}
  public static String detail(int m,double a,double b){if(!validFirst(m,a)||!validSecond(m,b))throw new IllegalArgumentException("invalid workout");return m==RUN?fmt(a)+" km · "+fmt(b)+"분":m==PLANK?fmt(a)+"초 · "+fmt(b)+"세트":fmt(a)+" kg · "+fmt(b)+"회";}
  public static final class Pair {public final double a,b;Pair(double a,double b){this.a=a;this.b=b;}}
  /** Only exact valid details contribute to totals; malformed legacy rows remain visible. */
  public static Pair parse(int m,String detail){
    if(detail==null||m<WEIGHT||m>PLANK)return null;
    Matcher match=(m==RUN?RUN_DETAIL:m==PLANK?PLANK_DETAIL:WEIGHT_DETAIL).matcher(detail);
    if(!match.matches())return null;
    try{double a=number(match.group(1)),b=number(match.group(2));return validFirst(m,a)&&validSecond(m,b)?new Pair(a,b):null;}catch(NumberFormatException ex){return null;}
  }
  public static final class Day {
    public int count,weight,run,plank;
    public String typeLabel(){String s="";if(weight>0)s+="웨";if(run>0)s+=(s.isEmpty()?"":"·")+"런";if(plank>0)s+=(s.isEmpty()?"":"·")+"코";return s;}
  }
  public static final class Weekly {
    private final Map<String,Day> days=new HashMap<>();
    public int count,weightSets,runRecords,plankRecords,plankSets,unparsed;
    public BigDecimal km=BigDecimal.ZERO,minutes=BigDecimal.ZERO,volumeKg=BigDecimal.ZERO,plankSeconds=BigDecimal.ZERO;
    public void add(String date,String category,String exercise,String detail){
      Day d=days.get(date);if(d==null){d=new Day();days.put(date,d);}
      count++;d.count++;int m=mode(category,exercise);
      if(m==RUN)d.run++;else if(m==PLANK)d.plank++;else if(m==WEIGHT)d.weight++;
      Pair p=parse(m,detail);if(p==null){unparsed++;return;}
      BigDecimal a=BigDecimal.valueOf(p.a),b=BigDecimal.valueOf(p.b);
      if(m==RUN){runRecords++;km=km.add(a);minutes=minutes.add(b);}
      else if(m==PLANK){plankRecords++;plankSets+=(int)p.b;plankSeconds=plankSeconds.add(a.multiply(b));}
      else {weightSets++;volumeKg=volumeKg.add(a.multiply(b));}
    }
    public Day day(String date){Day d=days.get(date);return d==null?new Day():d;}
    public int activeDays(){return days.size();}
    public String pace(){if(km.signum()==0)return "—";long seconds=Math.round(minutes.doubleValue()*60.0/km.doubleValue());return String.format(Locale.ROOT,"%d:%02d /km",seconds/60,seconds%60);}
  }
}
