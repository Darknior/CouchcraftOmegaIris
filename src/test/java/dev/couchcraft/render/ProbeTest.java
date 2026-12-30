package dev.couchcraft.render;
class ProbeTest {
    static final SkyProbe.Cell AIR=SkyProbe.Cell.OPEN, WALL=SkyProbe.Cell.WALL;
    static final SkyProbe p = new SkyProbe();
    static void check(String name, boolean expected, SkyProbe.Grid grid) {
        for(int i=0;i<300;i++) if (p.enclosed(grid,0,0,0)!=expected) throw new AssertionError(name);
        System.out.println("OK "+name);
    }
    static SkyProbe.Cell room(int x,int y,int z) {
        return Math.max(Math.abs(x),Math.abs(z))<4 && Math.abs(y)<3 ? AIR : WALL;
    }
    public static void main(String[] args) {
        check("sealed chamber",true,ProbeTest::room);
        check("surface",false,(x,y,z)->SkyProbe.Cell.SKY);
        check("shaft",false,(x,y,z)->x==0 && z==0 && y>=3 ? AIR : room(x,y,z));
        check("unlit long tunnel",false,(x,y,z)->x>=4 && y==0 && z==0 ? AIR : room(x,y,z));
        check("skylight near corner",false,(x,y,z)->x==3 && z==3 ? SkyProbe.Cell.SKY : room(x,y,z));
        check("unknown chunk",false,(x,y,z)->x==4 ? SkyProbe.Cell.UNKNOWN : room(x,y,z));
        check("large cavern",false,(x,y,z)->AIR);
        check("camera inside wall",false,(x,y,z)->WALL);
        check("closed again",true,ProbeTest::room);
        for(int i=0;i<500;i++) {
            if(!p.enclosed((x,y,z)->room(x,y,z),0,0,0) || p.enclosed(ProbeTest::room,5,0,0))
                throw new AssertionError();
        }
        System.out.println("OK alternating cameras");
    }
}
