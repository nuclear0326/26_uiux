package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.puzzle.BookshelfPuzzle;
import timeescape.scene.HotspotCatalog;
import timeescape.model.Era;

/** Real button actions and constrained layouts, no game window or user saves. */
public final class VerifyBookshelf124 {
    static int checks;
    static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
    static JButton button(Container c,String name){return VerifyExpanded123.button(c,name);}
    static void click(Container c,String name){JButton b=button(c,name);ok(b!=null&&b.isEnabled(),"button available: "+name);b.doClick(0);}
    static void layout(Container c){c.doLayout();for(Component x:c.getComponents())if(x instanceof Container child)layout(child);}
    static void image(BookshelfPuzzlePanel p,int w,int h,String name)throws Exception{
        p.setSize(w,h);layout(p);layout(p);
        for(String id:BookshelfPuzzle.books())checkBounds(p,button(p,"book-"+id),w,h);
        for(int i=1;i<=4;i++)checkBounds(p,button(p,"bookshelf-slot-"+i),w,h);
        BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();p.printAll(g);g.dispose();
        Path out=timeescape.testutil.ArtifactPaths.output("v124-bookshelf");Files.createDirectories(out);ImageIO.write(im,"png",out.resolve(name+".png").toFile());
    }
    static void checkBounds(JComponent root,JButton b,int w,int h){Rectangle r=SwingUtilities.convertRectangle(b.getParent(),b.getBounds(),root);ok(r.width>=40&&r.height>=100&&r.x>=0&&r.y>=0&&r.x+r.width<=w&&r.y+r.height<=h,"visible usable book/slot bounds: "+b.getName());}
    static void run()throws Exception{
        GameFonts.installDefaults();
        for(int[] size:new int[][]{{1000,820},{900,760}}){
            int[] done={0};BookshelfPuzzlePanel p=new BookshelfPuzzlePanel(()->done[0]++,()->{});
            image(p,size[0],size[1],"empty-"+size[0]);
            click(p,"book-"+BookshelfPuzzle.GARDEN_GUIDE);click(p,"bookshelf-slot-1");
            click(p,"book-"+BookshelfPuzzle.OBSERVATION);click(p,"bookshelf-slot-2");
            click(p,"book-"+BookshelfPuzzle.TIME_EXPERIMENT);click(p,"bookshelf-slot-3");
            click(p,"book-"+BookshelfPuzzle.INCIDENT_REPORT);click(p,"bookshelf-slot-4");
            click(p,"bookshelf-confirm");ok(done[0]==0,"wrong book never completes");
            click(p,"bookshelf-slot-2");click(p,"bookshelf-slot-1");
            click(p,"bookshelf-slot-1");click(p,"bookshelf-slot-2");
            click(p,"book-"+BookshelfPuzzle.SCHEMATIC);click(p,"bookshelf-slot-1");
            image(p,size[0],size[1],"placed-"+size[0]);
            click(p,"bookshelf-confirm");button(p,"bookshelf-confirm").doClick(0);p.developerSkip();ok(done[0]==1,"normal completion remains one-shot after moving and replacing books");
        }
        var h=HotspotCatalog.of(Era.PAST).stream().filter(x->x.id().equals("PAST_BOOKSHELF")).findFirst().orElseThrow();
        ok(h.contains(762,270)&&h.contains(823,260),"upright target books clickable");
        ok(!h.contains(900,280)&&!h.contains(800,370)&&!h.contains(650,270),"horizontal pile, lower shelf and globe excluded");
        ok(!h.contains(771,270)&&!h.contains(800,218),"gaps and space above books excluded");
    }
    public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception ex){throw new RuntimeException(ex);}});System.out.println("PASS "+checks+" bookshelf UI, rules and silhouette checks");}
}
