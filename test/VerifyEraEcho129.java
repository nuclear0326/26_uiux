package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.*;
import javax.swing.SwingUtilities;
import timeescape.model.Era;
import timeescape.puzzle.EndingEchoPuzzle;
import timeescape.system.ImageAssets;

/** Soft initial future, joint stabilization, input and actual rendering. */
public final class VerifyEraEcho129 {
    static int checks;
    static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
    static BufferedImage solid(int rgb){BufferedImage im=new BufferedImage(160,90,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();g.setColor(new Color(rgb));g.fillRect(0,0,160,90);g.dispose();return im;}
    static void rules(){
        var m=new EndingEchoPuzzle();
        ok(m.clarity()==0&&m.weight(2)==.12,"initial future remains soft and faint");
        for(int n=0;n<=1000;n++){
            double progress=n/1000.;m.setControl(0,.22+.50*progress);m.setControl(1,.80-.34*progress);double total=0;
            double f=1-Math.min(1,Math.abs(m.control(0)-.72)/.50),p=1-Math.min(1,Math.abs(m.control(1)-.46)/.34),joint=f*p;
            ok(Math.abs(m.clarity()-joint*joint*(3-2*joint))<1e-9,"approved clarity formula still uses both resulting values");
            for(int i=0;i<3;i++){double weight=m.weight(i);ok(weight>=0&&weight<=1,"bounded blend");total+=weight;double[] xy=m.offset(i,progress*40);ok(Math.abs(xy[0])<=32&&Math.abs(xy[1])<=7.05,"motion inside overscan");}
            ok(Math.abs(total-1)<1e-9,"total contribution constant");
        }
        for(int n=0;n<30&&!m.aligned();n++)m.setControl(n%2,n%2==0?.72:.46);
        double near=m.clarity();m.setControl(0,.10);ok(m.clarity()<near,"moving away lowers clarity again");
        for(int n=0;n<30&&!m.aligned();n++)m.setControl(n%2,n%2==0?.72:.46);
        ok(m.freeze()&&m.weight(2)==1&&m.weight(0)==0&&m.weight(1)==0,"matched frozen result is one future room");
        for(int i=0;i<100;i++)ok(m.wave(0,i/99.,1)==m.wave(1,i/99.,1)&&m.wave(1,i/99.,1)==m.wave(2,i/99.,1),"frozen waves exactly coincide");
    }
    static void key(EndingEchoPanel p,int code){p.handleKey(new KeyEvent(p,KeyEvent.KEY_PRESSED,0,0,code,KeyEvent.CHAR_UNDEFINED));}
    static void panels(){
        BufferedImage[] images=EndingEchoPanel.loadImages();
        ok(images.length==3&&images[0]==ImageAssets.background(Era.PAST)&&images[1]==ImageAssets.background(Era.PRESENT)&&images[2]==ImageAssets.background(Era.FUTURE),"shared original era sources only");
        AtomicLong time=new AtomicLong();AtomicInteger done=new AtomicInteger();EndingEchoPanel p=new EndingEchoPanel(done::incrementAndGet,time::get);
        p.ready(new BufferedImage[]{solid(0xff0000),solid(0x00ff00),solid(0x0000ff)});
        BufferedImage initial=VerifyEnding128.paint(p,1280,720);Color pixel=new Color(initial.getRGB(640,300));
        ok(Math.abs(pixel.getRed()-112)<=2&&Math.abs(pixel.getGreen()-112)<=2&&Math.abs(pixel.getBlue()-31)<=2,"actual initial blend is44/44/12 percent");
        BufferedImage stripes=new BufferedImage(480,240,BufferedImage.TYPE_INT_RGB);Graphics2D sg=stripes.createGraphics();
        for(int x=0;x<480;x+=6){sg.setColor(x%12==0?Color.WHITE:Color.BLACK);sg.fillRect(x,0,6,240);}sg.dispose();
        BufferedImage soft=EndingEchoPanel.softenFuture(stripes);int min=255,max=0;
        for(int x=60;x<420;x++){int value=soft.getRGB(x,120)&255;min=Math.min(min,value);max=Math.max(max,value);}
        ok(max-min<40,"cached soft future removes fine high-contrast detail");
        Rectangle r=p.sliderBounds(0);p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_PRESSED,0,0,r.x+r.width,(int)r.getCenterY(),1,false,3));ok(p.model.control(0)==.22,"right click cannot alter control");
        VerifyEnding128.drag(p,0,.72,true);key(p,KeyEvent.VK_RIGHT);ok(!p.model.matched(0),"keyboard can leave snapped position");key(p,KeyEvent.VK_LEFT);ok(p.model.matched(0),"keyboard restores frequency");key(p,KeyEvent.VK_TAB);key(p,KeyEvent.VK_HOME);ok(p.model.control(1)==0,"Tab selects phase");
        VerifyEnding128.solve(p,time);ok(done.get()==1,"actual controls solve once");time.addAndGet(1_400_000_000L);p.advance();BufferedImage frozen=VerifyEnding128.paint(p,1280,720);ok((frozen.getRGB(640,300)&0xffffff)==0x0000ff,"final uses real future source only");p.cancel();
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"no game windows");rules();SwingUtilities.invokeAndWait(()->{GameFonts.installDefaults();panels();});
        System.out.println("PASS "+checks+" wave, era blend, actual mouse/keyboard and rendering checks; no game launch.");
    }
}
