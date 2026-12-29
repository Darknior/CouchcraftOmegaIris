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
        int coat=new int[]{0x2764b7,0xc73943,0x25866b,0xd18c28,0x734498,0x344454}[n/64];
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
        ImageIO.write(img,"png",new File(root,"looks/p"+n+".png"));
    }
    public static void main(String[] args)throws Exception{
        new File(root,"looks").mkdirs();
        for(int i=0;i<384;i++)skin(i);
        for(int i=-1;i<8;i++){
            img=new BufferedImage(512,512,2);
            Graphics2D g=img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            for(int j=0;j<8;j++){
                g.setColor(new Color(j==i?0xf3259085:0xcf0d1520,true));
                g.fillArc(2,2,508,508,69-45*j,42);
            }
            g.setComposite(AlphaComposite.Clear);g.fillOval(129,129,254,254);
            g.setComposite(AlphaComposite.SrcOver);g.setColor(new Color(0xe10c121c,true));g.fillOval(135,135,242,242);
            g.setColor(new Color(0x99a6c1d5,true));g.setStroke(new BasicStroke(2));g.drawOval(135,135,242,242);g.dispose();
            ImageIO.write(img,"png",new File(root,"gui/wheel"+(i+1)+".png"));
        }
    }
}
