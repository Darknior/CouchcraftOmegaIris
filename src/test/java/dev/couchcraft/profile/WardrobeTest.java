package dev.couchcraft.profile;

import static dev.couchcraft.profile.Wardrobe.*;
import java.util.HashSet;

public final class WardrobeTest {
    public static void main(String[] args) {
        var migrated=new HashSet<Long>();
        for(int i=0;i<1536;i++){
            long next=legacy(i);
            if(!valid(next)||!migrated.add(next)||get(next,OUTFIT)!=9+i/384)
                throw new AssertionError("Legacy outfit "+i);
        }
        for(int i=0;i<NAMES.length;i++)for(boolean slim:new boolean[]{false,true}){
            int base=preset(i,slim);
            long red=set(base,EYES,5);
            if(COLORS[EYES][get(red,EYES)]!=0xf22131 || set(red,EYES,0)!=base)
                throw new AssertionError("Eyes must be independent");
            long multi=set(set(set(red,TRIM,15),PANTS,10),SKIN_SHADE,12);
            if(!valid(multi)||get(multi,TRIM)!=15||get(multi,PANTS)!=10||get(multi,SKIN_SHADE)!=12
                || (int)multi!=red)throw new AssertionError("Independent colours");
            long decorated=set(multi,PANTS_TRIM,14);
            if(!valid(decorated)||get(decorated,PANTS_TRIM)!=14||set(decorated,PANTS_TRIM,0)!=multi
                ||paletteFor(PANTS_TRIM)!=DYE||valid(1L<<56|decorated))
                throw new AssertionError("Independent trouser details");
            long shoes=set(set(decorated,SHOES,13),SOLES,15);
            if(!valid(shoes)||get(shoes,SHOES)!=13||get(shoes,SOLES)!=15
                ||set(set(shoes,SHOES,0),SOLES,0)!=decorated)throw new AssertionError("Footwear");
            for(int key=0;key<=SOLES;key++){
                if(key==7)continue;
                long next=cycle(red,key,-1);
                if(!valid(next)||cycle(next,key,1)!=red)throw new AssertionError(key);
            }
        }
        for(int suit=0;suit<13;suit++){
            for(int[] uv:new int[][]{{0,16},{0,32},{0,48},{16,48}}){
                int x=uv[0],y=uv[1];
                if(footwear(suit,x+5,y+14)!=SHOES || footwear(suit,x+5,y+15)!=SOLES
                    || footwear(suit,x+9,y+1)!=SOLES || footwear(suit,x+5,y+6)!=-1)
                    throw new AssertionError("Leg UV "+suit);
            }
            if(footwear(suit,20,30)!=-1 || footwear(suit,45,62)!=-1)
                throw new AssertionError("Body or sleeve");
        }
        for(int cut=0;cut<14;cut++)for(int suit=0;suit<13;suit++){
            long code=set(set(preset(0,false),CUT,cut),OUTFIT,suit), extra=0;
            var keys=new HashSet<Integer>();
            for(int group=0;group<5;group++){
                int count=Details.count(code,group);
                if(group==1 && cut==13 ? count!=0 : count<2 || count>4)
                    throw new AssertionError("Invalid channel count");
                for(int slot=0;slot<count;slot++){
                    int key=Details.key(group,slot);
                    if(!keys.add(key) || Details.palette(key)!=(group<2?group:DYE))
                        throw new AssertionError("Channel overlap");
                    if(key>=Details.SKIN3)extra=Details.setExtra(extra,key,15);
                    else code=set(code,key,15);
                }
            }
            long saved=Long.parseLong(Long.toString(extra));
            for(int key:keys)if(Details.value(code,saved,key)!=15)
                throw new AssertionError("Lost channel "+key);
            if(!valid(code))throw new AssertionError("Invalid base after channel selection");
        }
        var rng=new java.util.Random(23);
        var starts=new HashSet<Integer>();
        for(int i=0;i<500;i++){
            int start=starter(rng);starts.add(start);
            if(!valid(start)||get(start,CUT)!=get(start,OUTFIT))
                throw new AssertionError("Invalid starter");
        }
        if(starts.size()!=18)throw new AssertionError("Missing starting models");
        var deck=new Variants();
        int current=preset(6,false);
        for(int round=0;round<100;round++){
            var seen=new HashSet<Integer>();
            for(int j=0;j<NAMES.length;j++){
                int next=deck.next(current);
                int i=get(next,CUT);
                if(i==get(current,CUT)||!seen.add(i)||next!=preset(i,get(next,BUILD)==1))
                    throw new AssertionError("Repeated or incomplete outfit");
                current=next;
            }
        }
        if(valid(-1)||valid(0)||valid(Integer.MAX_VALUE))throw new AssertionError();
    }
}
