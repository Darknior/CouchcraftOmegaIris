package dev.couchcraft.profile;

import static dev.couchcraft.profile.Wardrobe.*;

/** Additional colour channels are stored separately so existing avatar codes still work. */
public final class Details {
    private Details() {}
    public static final int SKIN3=14, SKIN4=15, HAIR2=16, HAIR3=17, HAIR4=18,
        TOP3=19, TOP4=20, LEG3=21, LEG4=22, BOOT3=23;
    private static final int[][] KEYS={{SKIN,SKIN_SHADE,SKIN3,SKIN4},{HAIR,HAIR2,HAIR3,HAIR4},
        {DYE,TRIM,TOP3,TOP4},{PANTS,PANTS_TRIM,LEG3,LEG4},{SHOES,SOLES,BOOT3}};
    // Alex through Zuri, then local cuts or outfits.
    private static final int[][] COUNTS={
        {4,3,4,3,4,4,4,4,4,2,2,2,2,2},
        {4,4,4,4,4,4,4,4,3,2,2,2,2,0},
        {4,3,4,4,3,3,2,4,4,4,4,4,4},
        {2,2,2,2,2,2,2,3,2,4,4,4,4},
        {2,2,3,3,2,2,2,2,2,2,2,2,2}
    };
    public static int count(long code,int group){
        return COUNTS[group][get(code,group<2?CUT:OUTFIT)];
    }
    public static int key(int group,int slot){return KEYS[group][slot];}
    public static int value(long code,long extra,int key){
        return key<SKIN3?get(code,key):get(extra,key-SKIN3);
    }
    public static long setExtra(long extra,int key,int value){
        if(key<SKIN3||key>BOOT3||value<0||value>15)throw new IllegalArgumentException();
        int shift=(key-SKIN3)*4;
        return (extra&~(15L<<shift))|((long)value<<shift);
    }
    public static int palette(int key){
        return key<SKIN3?paletteFor(key):key<=SKIN4?SKIN:key<=HAIR4?HAIR:DYE;
    }

    // Exact material swatches from both arm widths. Unrecognised resource packs
    // retain the original renderer and its relative brightness.
    public static int skin(int model,int rgb){
        return switch(model){
            case 0 -> switch(rgb){case 0xdfc4a2->SKIN_SHADE;case 0xebd0b0->SKIN3;case 0xd4b78f->SKIN4;default->-1;};
            case 1 -> switch(rgb){case 0xf1936e->SKIN_SHADE;case 0xe57f61,0xf1816e->SKIN3;default->-1;};
            case 2 -> switch(rgb){case 0x9a613b,0xa46840->SKIN_SHADE;case 0x6e452d->SKIN3;case 0xc18054->SKIN4;default->-1;};
            case 3 -> switch(rgb){case 0xce884e->SKIN_SHADE;case 0xb4723c,0xaa6730->SKIN3;default->-1;};
            case 4 -> switch(rgb){case 0x38281b->SKIN_SHADE;case 0x2a1e0f,0x20170b->SKIN3;case 0x5a4534,0x4e3c2d->SKIN4;default->-1;};
            case 5 -> switch(rgb){case 0xa75c43,0xa9563a->SKIN_SHADE;case 0x914731->SKIN3;case 0x823a24->SKIN4;default->-1;};
            case 6 -> switch(rgb){case 0x9b6349,0x90593f->SKIN_SHADE;case 0x815339,0x764b33,0x8f5e3e->SKIN3;case 0xb3795e,0xb7836b->SKIN4;default->-1;};
            case 7 -> switch(rgb){case 0xd8844b->SKIN_SHADE;case 0xc1723f->SKIN3;case 0xb06537->SKIN4;default->-1;};
            case 8 -> switch(rgb){case 0x6d4830->SKIN_SHADE;case 0x5f3e29->SKIN3;case 0x4a3121->SKIN4;default->-1;};
            default -> rgb==0xa98366?SKIN_SHADE:-1;
        };
    }
    public static int hair(int model,int rgb){
        return switch(model){
            case 0 -> switch(rgb){case 0xe58d3f->HAIR2;case 0xf3a858->HAIR3;case 0xde812e->HAIR4;default->-1;};
            case 1 -> switch(rgb){case 0x933f1e,0x9d4522->HAIR2;case 0xdb7050->HAIR3;case 0x803012->HAIR4;default->-1;};
            case 2 -> switch(rgb){case 0x865c8e,0x815889->HAIR2;case 0x956b9e,0x9c73a9->HAIR3;case 0x784f7e,0x663f69->HAIR4;default->-1;};
            case 3 -> switch(rgb){case 0xfbe28a->HAIR2;case 0xfcf4aa->HAIR3;case 0xf2cf88,0xf6d38d,0xf7d576->HAIR4;default->-1;};
            case 4 -> switch(rgb){case 0x261216->HAIR2;case 0x1e0e11->HAIR3;case 0x1f0a0e->HAIR4;default->-1;};
            case 5 -> switch(rgb){case 0x381e11->HAIR2;case 0x442515,0x593420->HAIR3;case 0x23120a->HAIR4;default->-1;};
            case 6 -> switch(rgb){case 0x332411->HAIR2;case 0x3f2a15->HAIR3;case 0x241808->HAIR4;default->-1;};
            case 7 -> switch(rgb){case 0x383838->HAIR2;case 0x494949->HAIR3;case 0x222222->HAIR4;default->-1;};
            case 8 -> switch(rgb){case 0x1b110d->HAIR2;case 0x221611->HAIR3;default->-1;};
            default -> rgb==0x44303d?HAIR2:-1;
        };
    }
    private static final int[] PANT_DETAIL={0x5c3b27,0x094552,0x301b2a,0x07050f,0x743533,
        0x0f3524,0x3a3189,0x6484b0,0xa17c67};
    public static int garment(int suit,int rgb,boolean leg,boolean boot){
        if(boot){
            if(suit==2)return switch(rgb){
                case 0xeade53,0xd79d34,0xf7f7b0->BOOT3;
                default->-1;};
            if(suit==3 && (rgb==0x8e3737||rgb==0x812e2e))return BOOT3;
            return -1;
        }
        if(leg){
            if(suit>=9)return switch(rgb){case 0x413331->LEG3;case 0xc69458->LEG4;default->-1;};
            if(suit==7 && rgb==0x5987ca)return LEG3;
            if(suit<9 && rgb==PANT_DETAIL[suit])return PANTS_TRIM;
            return -1;
        }
        return switch(suit){
            case 0 -> switch(rgb){case 0x183816,0x2b5428->TOP3;case 0x5c3b27,0x755038->TOP4;default->-1;};
            case 1 -> rgb==0xa34723?TOP3:-1;
            case 2 -> switch(rgb){case 0x101419,0x0b0f13,0x0d0f15->TOP3;case 0xeade53->TOP4;default->-1;};
            case 3 -> switch(rgb){case 0x6e446b,0x4c2d48,0x916090->TOP3;case 0x672d43,0x481c29->TOP4;default->-1;};
            case 4 -> rgb==0xe7aa39||rgb==0xe09f27?TOP3:-1;
            case 5 -> rgb==0x101419||rgb==0x06080a?TOP3:-1;
            case 7 -> switch(rgb){case 0x858585,0x575757,0x6a6a6a,0xa3a3a3->TOP3;case 0x7a9b32,0x85a937->TOP4;default->-1;};
            case 8 -> switch(rgb){case 0xb98e96,0xc8a6ac,0xfefdfd->TOP3;case 0x6c3e27,0x936d51->TOP4;default->-1;};
            case 9 -> switch(rgb){case 0x372b2c->TOP3;case 0xf2bc55,0xedc366->TOP4;default->-1;};
            case 10 -> switch(rgb){case 0xffeed5->TOP3;case 0xefbc59->TOP4;default->-1;};
            case 11 -> switch(rgb){case 0x254469->TOP3;case 0xba3238->TOP4;default->-1;};
            case 12 -> switch(rgb){case 0x482923,0x9d643e->TOP3;case 0xefbc59->TOP4;default->-1;};
            default -> -1;
        };
    }
}
