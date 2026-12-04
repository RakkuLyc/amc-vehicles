package com.abandonedmoderncity.core;
import java.util.*;
public class Meas2 {
  public static void main(String[] a){
    long[] seeds={20261104L,-3297019724594858492L,42L,20261027L,7L};
    Map<String,List<Double>> hw=new TreeMap<>(), road=new TreeMap<>();
    Map<String,Integer> types=new TreeMap<>(); int cities=0;
    for(TestTerrain.Kind k:TestTerrain.Kind.values()) for(long s:seeds){
      WorldPlan p=new WorldPlan(s,Params.DEFAULT,new TestTerrain(s,k));
      NetworkStats n=NetworkStats.of(p,-6,-6,6,6);
      for(Highway h:n.highways){
        double[] ea=h.a.exitWorld(h.exitA), eb=h.b.exitWorld(h.exitB);
        double legA=Math.abs(ea[0]-h.a.cx)+Math.abs(ea[1]-h.a.cz), legB=Math.abs(eb[0]-h.b.cx)+Math.abs(eb[1]-h.b.cz);
        hw.computeIfAbsent(k.name(),x->new ArrayList<>()).add((double)h.length);
        road.computeIfAbsent(k.name(),x->new ArrayList<>()).add(h.length+legA+legB);
      }
      if(k==TestTerrain.Kind.FLAT) for(City c:n.cityList){ cities++; int g=c.gridHalf();
        for(int bj=-g;bj<=g;bj++)for(int bi=-g;bi<=g;bi++)for(Lot l:c.lots(bi,bj)){
          if(l.building!=null&&l.building.group()!=null&&l.building.group().equals("gas_station")) types.merge(l.building.type(),1,Integer::sum);}}
    }
    List<Double> allH=new ArrayList<>(), allR=new ArrayList<>();
    for(String k:hw.keySet()){ allH.addAll(hw.get(k)); allR.addAll(road.get(k)); stat(k+" highway",hw.get(k)); stat(k+" road",road.get(k)); }
    stat("ALL highway",allH); stat("ALL road(city centre to centre)",allR);
    System.out.println("FLAT cities "+cities+" gas station types per city: "); final int nc=cities; types.forEach((t,c)->System.out.printf("  %s %.2f%n",t,(double)c/nc));
  }
  static void stat(String n,List<Double> l){ Collections.sort(l); double m=l.stream().mapToDouble(x->x).average().orElse(0);
    System.out.printf("%-34s n=%d mean %.0f median %.0f p10 %.0f p90 %.0f%n",n,l.size(),m,l.get(l.size()/2),l.get((int)(l.size()*.1)),l.get((int)(l.size()*.9))); }
}
