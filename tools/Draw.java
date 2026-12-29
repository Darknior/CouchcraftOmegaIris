import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Build original classic wide-model skins and radial UI masks. Run from repository root.
class Draw {
    static File root=new File("src/main/resources/assets/couchcraft/textures");
    static BufferedImage img;
    static void rect(int x,int y,int w,int h,int rgb){
        for(int i=x;i<x+w;i++)for(int j=y;j<y+h;j++)img.setRGB(i,j,0xff000000|rgb);
    }
    static int dark(int c){return new Color(c).darker().getRGB();}
    static void skin(int n)throws Exception{
        int face=new int[]{0xf2bc92,0xc78356,0x85513c,0x523128}[n%4];
        int hair=new int[]{0x30222b,0x80412c,0xe6b653,0xc3c8d6}[n/4%4];
        int eye=new int[]{0x388db7,0x51865f,0x673c25,0x81548f}[n/16%4];
        int coat=new int[]{0x2764b7,0xc73943,0x25866b,0xd18c28,0x734498,0x344454}[n/64%6];
        img=new BufferedImage(64,64,2);
        rect(0,0,32,16,hair);
        rect(0,12,24,4,face);
        rect(8,10,8,6,face);
        rect(8,10,2,1,hair);rect(14,10,2,1,hair);rect(11,10,1,1,hair);
        for(int x:new int[]{9,13}){rect(x,12,2,1,0xffffff);rect(x==9?10:13,12,1,1,eye);}
        rect(11,14,2,1,dark(face));rect(24,12,8,3,hair);
        rect(16,16,24,16,coat);rect(20,20,8,2,dark(coat));rect(22,20,4,1,face);
        rect(23,22,2,9,0xeff1df);rect(20,24,2,2,dark(coat));rect(20,24,2,1,0xedc366);
        rect(16,30,24,2,0x372b2c);rect(23,30,2,2,0xf2bc55);
        for(int[] pos:new int[][]{{40,16},{32,48}}){
            int x=pos[0],y=pos[1];rect(x,y,16,16,coat);rect(x,y+6,16,1,dark(coat));
            rect(x,y+11,16,2,dark(coat));rect(x,y+13,16,3,face);rect(x+8,y,4,4,face);
        }
        for(int[] pos:new int[][]{{0,16},{16,48}}){
            int x=pos[0],y=pos[1];rect(x,y,16,16,0x28364c);rect(x,y+11,16,1,dark(coat));
            rect(x,y+13,16,3,0x271f26);rect(x,y+15,16,1,0x654734);
        }
        int style=n/384;
        if(style!=0){
            int linen=0xffeed5, leather=0x613a28, denim=0x254469, gold=0xefbc59;
            rect(16,16,24,16,coat);
            rect(22,20,4,1,face);
            for(int[] pos:new int[][]{{40,16},{32,48}}){
                int x=pos[0],y=pos[1];
                rect(x,y,16,13,coat);
                rect(x+8,y,4,4,face);
                if(style==1){rect(x,y+9,16,4,face);rect(x,y+8,16,1,linen);}
                if(style==2)for(int j=5;j<13;j+=2)rect(x,y+j,16,1,linen);
                if(style==3){rect(x,y+4,16,2,leather);rect(x,y+10,16,3,leather);rect(x,y+11,16,1,gold);}
            }
            if(style==1){
                rect(16,27,24,5,denim);
                for(int x:new int[]{21,26,33,38}){rect(x,20,1,7,denim);rect(x,24,1,1,gold);}
                rect(21,25,6,5,denim);rect(22,26,4,2,0x457096);
                rect(20,29,8,1,0x152840);rect(32,29,8,1,0x152840);
                for(int x:new int[]{21,26})rect(x,16,1,4,denim);
            }else if(style==2){
                for(int i=23;i<31;i+=2)rect(16,i,24,1,linen);
                rect(16,31,24,1,denim);rect(22,21,4,1,denim);
                rect(23,22,2,3,0xba3238);
            }else{
                rect(16,29,24,2,leather);rect(23,29,2,2,gold);
                for(int i=0;i<8;i++){rect(20+i,21+i,2,1,leather);rect(38-i,21+i,2,1,leather);}
                rect(24,25,1,1,gold);rect(32,22,8,6,0x482923);
                rect(33,22,6,3,0x9d643e);rect(35,24,2,2,gold);
                for(int[] pos:new int[][]{{0,16},{16,48}})rect(pos[0],pos[1]+10,16,5,leather);
            }
        }
        // Keep a complete outfit underneath each removable second skin layer.
        rect(32,8,32,2,hair);
        rect(40,10,2,1,hair);
        rect(46,10,2,1,hair);
        rect(41,8,4,1,new Color(hair).brighter().getRGB());
        for(int x=16;x<40;x++) for(int y=16;y<32;y++){
            if(img.getRGB(x,y)!=(coat|0xff000000) && img.getRGB(x,y)!=(face|0xff000000)){
                img.setRGB(x,y+16,img.getRGB(x,y));
                rect(x,y,1,1,coat);
            }
        }
        for(int x:new int[]{40,48}){
            int y=x==40?32:48;
            int cuff=style==1?7:11;
            rect(x,y+cuff,16,2,dark(coat));
            rect(x+4,y+cuff,1,1,0xefbc59);
        }
        for(int y:new int[]{32,48}){
            rect(0,y+11,16,3,0x413331);
            rect(0,y+11,16,1,dark(coat));
            rect(5,y+12,2,1,0xc69458);
        }
        ImageIO.write(img,"png",new File(root,"looks/p"+n+".png"));
    }
    public static void main(String[] args)throws Exception{
        new File(root,"looks").mkdirs();
        for(int i=0;i<1536;i++)skin(i);
        for(int count:new int[]{8,9})for(int i=-1;i<count;i++){
            img=new BufferedImage(512,512,2);
            Graphics2D g=img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            for(int j=0;j<count;j++){
                g.setColor(new Color(j==i?0xf3259085:0xcf0d1520,true));
                g.fillArc(2,2,508,508,count==8?69-45*j:72-40*j,360/count-3);
            }
            g.setComposite(AlphaComposite.Clear);g.fillOval(129,129,254,254);
            g.setComposite(AlphaComposite.SrcOver);g.setColor(new Color(0xe10c121c,true));g.fillOval(135,135,242,242);
            g.setColor(new Color(0x99a6c1d5,true));g.setStroke(new BasicStroke(2));g.drawOval(135,135,242,242);g.dispose();
            ImageIO.write(img,"png",new File(root,(count==8?"gui/wheel":"gui/belt")+(i+1)+".png"));
        }
    }
}
