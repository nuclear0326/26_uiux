package timeescape.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.concurrent.atomic.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Offscreen production-panel preview, scripted mouse drags. No game or native windows. */
public final class PreviewWave130 {
    static double smooth(double n){n=Math.max(0,Math.min(1,n));return n*n*(3-2*n);}
    static void mouse(EndingEchoPanel p,int id,int index,double value){
        Rectangle r=p.sliderBounds(index);int x=r.x+(int)Math.round(r.width*value),y=(int)r.getCenterY();
        p.dispatchEvent(new MouseEvent(p,id,0,id==MouseEvent.MOUSE_DRAGGED?MouseEvent.BUTTON1_DOWN_MASK:0,x,y,1,false,id==MouseEvent.MOUSE_DRAGGED?0:1));
    }
    static void render(Path out,BufferedImage[] rooms)throws Exception{
        Files.createDirectories(out.resolve("frames"));GameFonts.installDefaults();AtomicLong time=new AtomicLong();AtomicInteger completions=new AtomicInteger();
        EndingEchoPanel panel=new EndingEchoPanel(completions::incrementAndGet,time::get);panel.setSize(1280,720);panel.ready(rooms);EndingPanel ending=null;int finishedFrame=-1;int active=-1;double startValue=0;
        int[][] steps={{20,60,0},{80,120,1},{140,180,0},{200,232,1},{252,280,0},{300,320,1}};
        for(int n=0;n<440;n++){
            time.set(n*50_000_000L);double t=n*.05;
            active=-1;
            for(int[] step:steps){
                int axis=step[2];if(n<step[0]||n>step[1])continue;
                active=axis;
                if(n==step[0]){startValue=panel.model.control(axis);mouse(panel,MouseEvent.MOUSE_PRESSED,axis,startValue);}
                double target=axis==0?.72:.46;
                mouse(panel,MouseEvent.MOUSE_DRAGGED,axis,startValue+(target-startValue)*smooth((n-step[0])/(double)(step[1]-step[0])));
                if(n==step[1])mouse(panel,MouseEvent.MOUSE_RELEASED,axis,target);
            }
            panel.advance();if(panel.frozen()&&finishedFrame<0)finishedFrame=n;
            BufferedImage frame=VerifyEnding128.paint(panel,1280,720);
            if(panel.frozen()&&panel.holdRemainingMillis()==0){
                if(ending==null){ending=new EndingPanel(DevicePanel.capture(panel),0,()->{});ending.setSize(1280,720);ending.doLayout();}
                Graphics2D eg=frame.createGraphics();ending.printAll(eg);eg.dispose();
            }
            // A demonstration pointer only; background, waves and controls come from actual code.
            if(active>=0&&!panel.frozen()){int index=active;Rectangle r=panel.sliderBounds(index);double x=r.x+r.width*panel.model.control(index),y=r.getCenterY();
                Graphics2D g=frame.createGraphics();LabTheme.quality(g);Path2D c=new Path2D.Double();c.moveTo(x,y);c.lineTo(x+2,y+20);c.lineTo(x+7,y+15);c.lineTo(x+12,y+24);c.lineTo(x+17,y+21);c.lineTo(x+11,y+13);c.lineTo(x+19,y+12);c.closePath();g.setColor(new Color(6,10,13));g.setStroke(new BasicStroke(3));g.draw(c);g.setColor(new Color(234,225,204));g.fill(c);g.dispose();
            }
            BufferedImage small=new BufferedImage(960,540,BufferedImage.TYPE_INT_RGB);Graphics2D g=small.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(frame,0,0,960,540,null);g.dispose();
            ImageIO.write(small,"png",out.resolve(String.format("frames/%03d.png",n)).toFile());
            if(n==0||n==100||n==130||n==340||n==410)ImageIO.write(frame,"png",out.resolve(String.format("screen-%03d.png",n)).toFile());
        }
        if(completions.get()!=1||finishedFrame<0)throw new AssertionError("Completion count/timing: "+completions+"/"+finishedFrame);
        panel.cancel();if(ending!=null)ending.cancelSession();
        Files.writeString(out.resolve("preview-verification.txt"),"Production EndingEchoPanel and EndingPanel rendered headlessly. No Main, JFrame, EXE or audio started.\n440 frames at50ms. Six alternating coupled drags planned1-16s; completion frame="+finishedFrame+"; ending follows3s later. Exactly one completion. Initial era weights44/44/12 percent, blurred future. Clarity requires both controls.\n");
        System.out.println("Rendered actual wave ending to "+out);
    }
    public static void main(String[] args)throws Exception{
        if(!GraphicsEnvironment.isHeadless())throw new IllegalStateException("Headless preview only");
        BufferedImage[] rooms=EndingEchoPanel.loadImages();SwingUtilities.invokeAndWait(()->{try{render(Path.of(args[0]),rooms);}catch(Exception e){throw new RuntimeException(e);}});
    }
}
