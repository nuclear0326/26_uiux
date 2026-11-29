package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.puzzle.BookshelfPuzzle;

/** Render actual UI and exercise fixed furniture hit regions, without creating a window. */
public final class VerifyBookshelf146 {
 static int checks;
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
 static BufferedImage render(JComponent c,int w,int h){return VerifyBookshelf145.render(c,w,h);}
 static void dropAt(JButton from,JPanel shelf,Point point){
  Point end=SwingUtilities.convertPoint(shelf,point,from);
  VerifyBookshelf145.mouse(from,MouseEvent.MOUSE_PRESSED,new Point(from.getWidth()/2,from.getHeight()/2));
  VerifyBookshelf145.mouse(from,MouseEvent.MOUSE_DRAGGED,end);
  VerifyBookshelf145.mouse(from,MouseEvent.MOUSE_RELEASED,end);
 }
 static BufferedImage paintShelf(JPanel shelf){BufferedImage image=new BufferedImage(shelf.getWidth(),shelf.getHeight(),BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();shelf.printAll(g);g.dispose();return image;}
 static void fixed(BufferedImage before,BufferedImage after,Rectangle active){
  for(int y=48;y<before.getHeight()-20;y++)for(int x=12;x<before.getWidth()-12;x++)
   if(x<active.x-4||x>active.x+active.width+4)if(before.getRGB(x,y)!=after.getRGB(x,y))throw new AssertionError("decorative books moved or changed");
  checks++;
 }
 static void labels(Container c){for(Component child:c.getComponents()){
  if(child instanceof JLabel label&&!label.getText().isBlank())ok(label.getFontMetrics(label.getFont()).stringWidth(label.getText())<=label.getWidth(),"footer copy fits: "+label.getText());
  if(child instanceof Container nested)labels(nested);
 }}
 public static void main(String[] args)throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v146-preview");Files.createDirectories(out);
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();
   for(int[] size:new int[][]{{900,760},{1000,820},{1200,900}}){
    int[] done={0};BookshelfPuzzlePanel p=new BookshelfPuzzlePanel(()->done[0]++,()->{});
    BufferedImage initial=render(p,size[0],size[1]);ImageIO.write(initial,"png",out.resolve("01-shelf-"+size[0]+".png").toFile());
    ok(p.slots.getComponentCount()==4&&p.books.getComponentCount()==5,"only puzzle volumes are components");
    ok(p.slots.getWidth()>size[0]*.90,"shelves fill the panel width");
    for(JPanel row:new JPanel[]{p.slots,p.books}){
     Rectangle area=BookShelfStyle.activeArea(row);
     ok(area.x>60&&area.x+area.width<row.getWidth()-60,"decorative books on both sides");
     for(int i=1;i<row.getComponentCount();i++)ok(row.getComponent(i).getX()==row.getComponent(i-1).getX()+row.getComponent(i-1).getWidth(),"no spaced-out interactive cells");
    }
    labels(p);
    BufferedImage upper=paintShelf(p.slots),lower=paintShelf(p.books);Rectangle upperArea=BookShelfStyle.activeArea(p.slots),lowerArea=BookShelfStyle.activeArea(p.books);
    JButton book=p.bookButtons.get(BookshelfPuzzle.SCHEMATIC);
    dropAt(book,p.slots,new Point(30,p.slots.getHeight()/2));ok(!p.puzzle.contains(BookshelfPuzzle.SCHEMATIC),"cannot insert into fixed upper books");
    p.slots.dispatchEvent(new MouseEvent(p.slots,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,30,100,1,false,MouseEvent.BUTTON1));
    p.slots.dispatchEvent(new MouseEvent(p.slots,MouseEvent.MOUSE_RELEASED,System.currentTimeMillis(),0,30,100,1,false,MouseEvent.BUTTON1));
    ok(!p.puzzle.full(),"clicking decoration cannot populate a slot");
    VerifyBookshelf145.drag(book,p.slotButtons[0]);
    dropAt(p.slotButtons[0],p.books,new Point(30,p.books.getHeight()/2));ok(BookshelfPuzzle.SCHEMATIC.equals(p.puzzle.at(0)),"lower decoration is not a return target");
    fixed(upper,paintShelf(p.slots),upperArea);fixed(lower,paintShelf(p.books),lowerArea);
    VerifyBookshelf145.drag(p.slotButtons[0],p.books);ok(!p.puzzle.contains(BookshelfPuzzle.SCHEMATIC),"central tray still accepts returned book");
    for(int i=0;i<4;i++)VerifyBookshelf145.drag(p.bookButtons.get(BookshelfPuzzle.solution().get(i)),p.slotButtons[i]);
    ok(p.puzzle.solved()&&done[0]==0,"same solution and explicit confirmation required");
    ImageIO.write(render(p,size[0],size[1]),"png",out.resolve("02-arranged-"+size[0]+".png").toFile());
    fixed(upper,paintShelf(p.slots),upperArea);fixed(lower,paintShelf(p.books),lowerArea);
    p.memoButton.doClick(0);ImageIO.write(render(p,size[0],size[1]),"png",out.resolve("03-memo-"+size[0]+".png").toFile());p.memo.close.doClick(0);
    ok(p.puzzle.solved(),"reference close preserves arrangement");p.action.doClick(0);p.developerSkip();ok(done[0]==1,"one completion callback only");
   }
   System.out.println("PASS "+checks+" fixed decoration, central drop targets, compact layouts and real-panel preview checks; no game windows.");
  }catch(Exception e){throw new RuntimeException(e);}});
 }
}
