package dev.couchcraft.profile;

import java.util.concurrent.ThreadLocalRandom;

/** Each field uses four bits. Zero colour means the original material. */
public final class Wardrobe {
    private Wardrobe(){}
    public static final String[] NAMES={"Alex","Ari","Efe","Kai","Makena","Noor","Steve","Sunny","Zuri"};
    public static final int SKIN=0, HAIR=1, EYES=2, DYE=3, OUTFIT=4, CUT=5, BUILD=6;
    public static final int TRIM=8, PANTS=9, SKIN_SHADE=10, PANTS_TRIM=11, SHOES=12, SOLES=13;
    private static final int VERSION=1<<28;
    private static final int[] COUNT={16,16,16,16,13,14,2,2,16,16,16,16,16,16};
    public static final int[][] COLORS={
        {0,0xf2bc92,0xc78356,0x85513c,0x523128,0xffe6d5,0xf4d8bc,0xe7a888,0xb96d52,0x975734,0x68402d,0x321f19,0xa4dcc9,0x85beeb,0xb49ed7,0x9aca70},
        {0,0x30222b,0x80412c,0xe6b653,0xc3c8d6,0xf2772a,0xb62032,0xffe7a5,0xffffff,0x17141c,0xfb73ac,0x8750cc,0x3965db,0x28c4bf,0x49a361,0x885336},
        {0,0x388db7,0x51865f,0x673c25,0x81548f,0xf22131,0x11151c,0xa0adbb,0x6fdcff,0x00bca3,0x77cd43,0xffc235,0xff7629,0xfe65a4,0x6439df,0xffffff},
        {0,0x2764b7,0xc73943,0x25866b,0xd18c28,0x734498,0x344454,0x23633d,0x151821,0xf1efe3,0x884a32,0xea7834,0xe868a0,0x15a9b2,0x8abc46,0x93c6f4}
    };
    // First boot row within each 16x16 leg UV. The bottom face is the sole.
    private static final int[] BOOT_TOP={10,13,10,13,13,12,14,14,14,13,13,13,13};
    public static int footwear(int suit,int x,int y){
        if(y<16 || !(x<16 || (y>=48 && x<32)))return -1;
        int v=y%16;
        if(v<4)return x%16>=8 && x%16<12?SOLES:-1;
        if(v<BOOT_TOP[suit])return -1;
        return v==15?SOLES:SHOES;
    }
    public static int paletteFor(int field){
        return switch(field){
            case SKIN_SHADE -> SKIN;
            case TRIM, PANTS, PANTS_TRIM, SHOES, SOLES -> DYE;
            default -> field;
        };
    }
    public static int get(long code,int field){return (int)(code>>>(4*field))&15;}
    public static long set(long code,int field,int value){
        if(field==7||value<0||value>=COUNT[field])throw new IllegalArgumentException();
        return (code&~(15L<<(4*field)))|((long)value<<(4*field));
    }
    public static long cycle(long code,int field,int amount){
        return set(code,field,Math.floorMod(get(code,field)+amount,COUNT[field]));
    }
    public static int preset(int index,boolean slim){
        return (int)set(set(set(VERSION,CUT,index),OUTFIT,index),BUILD,slim?1:0);
    }
    public static boolean valid(long code){
        if(get(code,7)!=1 || code>>>56!=0)return false;
        for(int i=0;i<COUNT.length;i++)if(get(code,i)>=COUNT[i])return false;
        return true;
    }
    public static long legacy(int n){
        long code=set(preset(0,false),CUT,9);
        code=set(code,OUTFIT,9+n/384);
        code=set(code,DYE,1+n/64%6);
        for(int i=0;i<3;i++)code=set(code,i,1+(n>>2*i&3));
        return code;
    }
    /** Pick one complete outfit, including Steve, once at profile creation. */
    public static int starter(){
        return starter(ThreadLocalRandom.current());
    }
    static int starter(java.util.random.RandomGenerator rng){
        int i=rng.nextInt(NAMES.length);
        return preset(i,rng.nextBoolean());
    }
    /** Per editor, so players never consume one another's choices. */
    public static final class Variants {
        private final java.util.ArrayList<Integer> remaining=new java.util.ArrayList<>();
        public int next(long current){
            if(remaining.isEmpty()){
                for(int i=0;i<NAMES.length;i++)remaining.add(i);
                java.util.Collections.shuffle(remaining);
                if(remaining.getLast()==get(current,CUT))
                    java.util.Collections.swap(remaining,0,remaining.size()-1);
            }
            return preset(remaining.removeLast(),ThreadLocalRandom.current().nextBoolean());
        }
    }
}
