package dev.couchcraft.context;
class Allocation {
 public static void main(String[] args) throws Exception {
 var next=ViewWork.class.getDeclaredField("nextSample"); next.setAccessible(true);
 int cases=0;
 for(int n=1;n<=4;n++){
  Couch.all.add(new PlayerContext(n-1));
  for(int cap=1;cap<=32;cap++)for(int target=0;target<n;target++){
   ViewWork.capacity(cap);
   for(int i=0;i<20;i++){
    Couch.current=Couch.all.get(target);
    ViewWork.current().backlog(18000000);
    next.setLong(null,0); ViewWork.sample();
    int total=0;
    for(var player:Couch.all){
     Couch.current=player;
     int k=ViewWork.current().limit();
     assert k>=1; total+=k;
     assert ViewWork.upload(5000000,true)<=5000000;
     if(i==19 && cap>n && player.slot==target)assert k>=2;
    }
    assert total==Math.max(cap,n);
    cases++;
   }
  }
 }
 JoinLoad.ms=34; for(int i=0;i<50;i++){next.setLong(null,0);ViewWork.sample();} int sum=0; for(var p:Couch.all){Couch.current=p;sum+=ViewWork.current().limit();} assert sum==5; JoinLoad.ms=16;
 Couch.all.subList(1,4).clear();Couch.current=Couch.all.getFirst();ViewWork.sample();
 assert ViewWork.current().limit()==32;
 System.out.println(cases+" allocations OK; restored single view");
 }
}
