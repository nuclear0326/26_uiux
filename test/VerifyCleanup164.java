package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.*;
import javax.swing.*;
import timeescape.puzzle.FutureAssemblyPuzzle;

/** Headless safety checks for caches shared across independent puzzle sessions. */
public final class VerifyCleanup164 {
 static void ok(boolean value,String message){if(!value)throw new AssertionError(message);}
 static Font base(String name)throws Exception{Field field=GameFonts.class.getDeclaredField(name);field.setAccessible(true);return (Font)field.get(null);}
 static long pixels(BufferedImage image){long hash=1;for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)hash=31*hash+image.getRGB(x,y);return hash;}
 public static void main(String[] args)throws Exception {
  ok(GraphicsEnvironment.isHeadless(),"headless only");
  for(float size:new float[]{0,12,14,17.25f,29.5f,256,300.125f}){
   ok(GameFonts.title(size).equals(base("TITLE").deriveFont(size)),"title preserves original font and exact size");
   ok(GameFonts.body(size).equals(base("BODY").deriveFont(Math.max(14,size))),"body preserves minimum size");
   ok(GameFonts.button(size).equals(base("BUTTON").deriveFont(size)),"button preserves original font and exact size");
  }
  for(int i=0;i<2000;i++)GameFonts.body(14.125f+i/7f);
  Field cache=GameFonts.class.getDeclaredField("BODIES");cache.setAccessible(true);Object c=cache.get(null);
  Field sizes=c.getClass().getDeclaredField("sizes");sizes.setAccessible(true);ok(((Map<?,?>)sizes.get(c)).size()<=128,"fractional resize cache is bounded");
  try(var pool=Executors.newFixedThreadPool(4)){
   var tasks=new java.util.ArrayList<Future<Font>>();for(int i=0;i<32;i++)tasks.add(pool.submit(()->GameFonts.button(73)));
   Font first=tasks.get(0).get();for(var task:tasks)ok(task.get()==first,"concurrent requests share same immutable font");
  }
  BufferedImage shared=ModuleHousing.image();long before=pixels(shared);
  SwingUtilities.invokeAndWait(()->{
   GameFonts.installDefaults();
   var assembly=new FutureAssemblyBoard(new FutureAssemblyPuzzle(),()->false,()->{});
   VerifyAccident94.paint(assembly,900,650);
   var links=new TimeLinkPanel(()->{},()->{});VerifyAccident94.paint(links,900,650);
   ok(TimeLinkPanel.metal==shared,"two puzzles share decoded module art");
  });
  ok(pixels(shared)==before,"rendering never mutates shared artwork");
  System.out.println("PASS exact fonts, bounded resizing, concurrent reuse and immutable shared artwork; no windows/audio.");
 }
}
