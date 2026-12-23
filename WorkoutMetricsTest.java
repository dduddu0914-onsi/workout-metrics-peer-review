package review.workout;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;

public final class WorkoutMetricsTest {
  private static int assertions;
  private static void check(boolean condition,String name){if(!condition)throw new AssertionError(name);assertions++;System.out.println("PASS "+name);}
  private static boolean eq(BigDecimal n,String expected){return n.compareTo(new BigDecimal(expected))==0;}
  public static void main(String[] args){
    WorkoutMetrics.Weekly empty=new WorkoutMetrics.Weekly();
    check(empty.count==0&&empty.activeDays()==0&&empty.runRecords==0&&empty.pace().equals("—"),"empty week");
    WorkoutMetrics.Weekly w=new WorkoutMetrics.Weekly();
    w.add("2024-12-23","러닝","이지런","2 km · 12분");
    w.add("2024-12-24","러닝","템포런","3 km · 15분");
    w.add("2024-12-23","하체","스쿼트","100 kg · 5회");
    w.add("2024-12-23","가슴","벤치프레스","80 kg · 8회");
    w.add("2024-12-25","코어","플랭크","30초 · 3세트");
    check(eq(w.km,"5")&&eq(w.minutes,"27")&&w.runRecords==2,"running sum");
    check(w.pace().equals("5:24 /km"),"weighted pace");
    check(w.weightSets==2&&eq(w.volumeKg,"1140"),"weight set and volume");
    check(w.plankSets==3&&eq(w.plankSeconds,"90"),"plank separate units");
    check(w.activeDays()==3&&w.count==5&&w.day("2024-12-23").count==3,"distinct days and date count");
    check(w.day("2024-12-23").typeLabel().equals("웨·런"),"mixed-day indicator");
    w.add("2024-12-25","코어","플랭크","30 kg · 3회");
    check(w.unparsed==1&&w.count==6&&w.plankSets==3&&eq(w.volumeKg,"1140"),"legacy plank retained/excluded");
    w.add("2024-12-26","가슴","푸시업","0 kg · 10회");
    check(w.weightSets==3&&eq(w.volumeKg,"1140")&&w.activeDays()==4,"bodyweight zero external load");
    w.add("2024-12-26","가슴","푸시업","0 kg · 10회");
    check(w.weightSets==4&&w.count==8,"duplicate same values separate recorded sets");
    w.add("2024-12-27","기타","미분류","100 kg · 10회");
    check(w.unparsed==2&&w.weightSets==4,"unknown category excluded");
    check(WorkoutMetrics.parse(WorkoutMetrics.RUN,"5 km · 28분x")==null,"trailing malformed run excluded");
    check(WorkoutMetrics.parse(WorkoutMetrics.PLANK,"1.5초 · 2세트")==null,"plank integer seconds only");
    check(WorkoutMetrics.parse(WorkoutMetrics.WEIGHT,"80 kg · 5.5회")==null,"weight integer reps only");
    check(WorkoutMetrics.parse(WorkoutMetrics.RUN,"0 km · 28분")==null,"zero-distance invalid");
    check(WorkoutMetrics.parse(WorkoutMetrics.RUN,"5.25 km · 28.5분")!=null,"fractional run supported");
    check(WorkoutMetrics.detail(WorkoutMetrics.WEIGHT,80,5).equals("80 kg · 5회"),"legacy-compatible stored format");
    Calendar c=Calendar.getInstance(TimeZone.getTimeZone("Asia/Seoul"));c.clear();c.set(2025,Calendar.JANUARY,1);
    Calendar monday=WorkoutMetrics.monday(c);
    check(monday.get(Calendar.YEAR)==2024&&monday.get(Calendar.MONTH)==Calendar.DECEMBER&&monday.get(Calendar.DAY_OF_MONTH)==30&&c.get(Calendar.DAY_OF_MONTH)==1,"week year boundary clone");
    System.out.println("TOTAL "+assertions+"/"+assertions+" PASS (host synthetic; Android UI not run)");
  }
}
