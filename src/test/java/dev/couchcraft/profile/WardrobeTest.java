package dev.couchcraft.profile;

import static dev.couchcraft.profile.Wardrobe.*;
import java.util.HashSet;

public final class WardrobeTest {
    public static void main(String[] args) {
        var migrated=new HashSet<Integer>();
        for(int i=0;i<1536;i++){
            int next=legacy(i);
            if(!valid(next)||!migrated.add(next)||get(next,OUTFIT)!=9+i/384)
                throw new AssertionError("Legacy outfit "+i);
        }
        for(int i=0;i<NAMES.length;i++)for(boolean slim:new boolean[]{false,true}){
            int base=preset(i,slim);
            int red=set(base,EYES,5);
            if(COLORS[EYES][get(red,EYES)]!=0xf22131 || set(red,EYES,0)!=base)
                throw new AssertionError("Eyes must be independent");
            for(int key=0;key<=BUILD;key++){
                int next=cycle(red,key,-1);
                if(!valid(next)||cycle(next,key,1)!=red)throw new AssertionError(key);
            }
        }
        var rng=new java.util.Random(23);
        var starts=new HashSet<Integer>();
        for(int i=0;i<500;i++){
            int start=starter(rng);starts.add(start);
            if(!valid(start)||get(start,CUT)!=get(start,OUTFIT))
                throw new AssertionError("Invalid starter");
        }
        if(starts.size()!=18)throw new AssertionError("Missing starting models");
        if(valid(-1)||valid(0)||valid(Integer.MAX_VALUE))throw new AssertionError();
    }
}
