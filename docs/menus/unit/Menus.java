package dev.couchcraft.context;
class Menus {
 public static void main(String[] args) {
  int trials=0;
  for(int n=1;n<=4;n++){
   Couch.all.add(new PlayerContext(n-1));
   for(int cap=1;cap<=32;cap++)for(int flags=0;flags<(1<<n);flags++){
    ViewWork.capacity(cap);
    for(var p:Couch.all){
     p.open=(flags&(1<<p.slot))!=0 && p.slot%2==0;
     p.modal=(flags&(1<<p.slot))!=0 && p.slot%2==1;
    }
    ViewWork.sample();
    int total=0;
    for(var p:Couch.all){
     Couch.current=p;
     int k=ViewWork.current().limit();
     assert k>=1; total+=k;
     if(flags!=(1<<n)-1 && (p.open||p.modal))assert k==1;
    }
    assert total==Math.max(cap,n):total+" "+cap+" "+n;
    trials++;
   }
  }
  ViewWork.capacity(10);
  var p=Couch.all.getFirst();Couch.current=p;
  p.hurtTime=3;
  ViewWork.sample();
  assert ViewWork.current().limit()==7;
  p.hurtTime=0;
  ViewWork.sample();
  assert ViewWork.current().limit()>=2;
  System.out.println(trials+" menu allocations + hurt OK");
 }
}
