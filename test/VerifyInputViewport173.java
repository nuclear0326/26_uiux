package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import timeescape.core.GameState;
import timeescape.model.Era;
import timeescape.scene.*;

/** Actual key filter, HUD actions, scene hit tests and offline painting. No native windows/audio. */
public final class VerifyInputViewport173 {
    static int checks;
    static void ok(boolean b,String message){if(!b)throw new AssertionError(message);checks++;}
    static KeyEvent key(Component source,int type,int code,int modifiers){return new KeyEvent(source,type,1,modifiers,code,KeyEvent.CHAR_UNDEFINED);}
    static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    static void tick(GameScenePanel scene)throws Exception{Timer timer=(Timer)field(scene,"hoverTimer");for(var l:timer.getActionListeners())l.actionPerformed(new ActionEvent(timer,0,"test"));}
    static void esc(GameInputPolicy policy,GameHud hud,int type){
        KeyEvent event=key(hud,type,KeyEvent.VK_ESCAPE,0);
        if(!policy.dispatchKeyEvent(event)&&type==KeyEvent.KEY_PRESSED){
            if(hud.gameMenu.isVisible())hud.gameMenu.getActionMap().get("back").actionPerformed(null);
            else hud.getActionMap().get("closeNotebook").actionPerformed(null);
        }
    }
    static void input()throws Exception{
        var scene=new GameScenePanel(id->{});
        var sounds=new ArrayList<String>();
        var hud=new GameHud(scene,new MissionPanel(),new InventoryPanel(id->{}),()->{},()->{},()->{},sounds::add);
        hud.setSize(1440,810);VerifySettings92.layout(hud);
        var policy=new GameInputPolicy(c->c==hud||SwingUtilities.isDescendingFrom(c,hud),e->scene.handleShiftKey(e,true));
        try{
            for(int i=0;i<1000;i++)esc(policy,hud,KeyEvent.KEY_PRESSED);
            ok(hud.gameMenu.isVisible()&&sounds.equals(java.util.List.of("ui_click")),"held Escape opens once and sounds once");
            esc(policy,hud,KeyEvent.KEY_RELEASED);ok(hud.gameMenu.isVisible(),"release does not toggle menu");
            for(int i=0;i<1000;i++)esc(policy,hud,KeyEvent.KEY_PRESSED);
            ok(!hud.gameMenu.isVisible()&&sounds.size()==2,"second physical press closes once");esc(policy,hud,KeyEvent.KEY_RELEASED);
            hud.openGameMenu();hud.gameMenu.showPage("settings");
            for(int i=0;i<50;i++)esc(policy,hud,KeyEvent.KEY_PRESSED);
            ok(hud.gameMenu.isVisible()&&!hud.gameMenu.audioSettings.isVisible(),"held Escape leaves one submenu only");
            esc(policy,hud,KeyEvent.KEY_RELEASED);hud.closeGameMenu();hud.openNotebook("records");
            for(int i=0;i<50;i++)esc(policy,hud,KeyEvent.KEY_PRESSED);
            ok(!hud.notebook.isVisible()&&!hud.gameMenu.isVisible(),"notebook closes without reopening menu");esc(policy,hud,KeyEvent.KEY_RELEASED);

            int[] modifiers={InputEvent.CTRL_DOWN_MASK,InputEvent.ALT_DOWN_MASK,InputEvent.META_DOWN_MASK,InputEvent.ALT_GRAPH_DOWN_MASK};
            for(int mask=0;mask<16;mask++){
                int held=0;for(int i=0;i<4;i++)if((mask&(1<<i))!=0)held|=modifiers[i];
                policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_PRESSED,KeyEvent.VK_SHIFT,InputEvent.SHIFT_DOWN_MASK));
                for(int i=0;i<5;i++)tick(scene);
                ok((boolean)field(scene,"revealHeld")&&(float)field(scene,"revealContrast")==1f,"Shift highlights");
                policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_PRESSED,KeyEvent.VK_CONTROL,held|InputEvent.SHIFT_DOWN_MASK));
                policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_RELEASED,KeyEvent.VK_SHIFT,held));
                ok(!(boolean)field(scene,"revealHeld"),"Shift release works with modifiers "+mask);
                tick(scene);float fade=(float)field(scene,"revealContrast");ok(fade>0&&fade<1,"release preserves smooth fade");
                for(int i=0;i<5;i++)tick(scene);
                ok((float)field(scene,"revealContrast")==0f,"fade reaches zero");
                policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_RELEASED,KeyEvent.VK_CONTROL,0));
                ok(!(boolean)field(scene,"revealHeld"),"later Ctrl release cannot latch highlight");
            }
            // Other release order and the independent wheel hold remain valid.
            policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_PRESSED,KeyEvent.VK_SHIFT,InputEvent.SHIFT_DOWN_MASK|InputEvent.CTRL_DOWN_MASK));
            policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_RELEASED,KeyEvent.VK_CONTROL,InputEvent.SHIFT_DOWN_MASK));
            ok((boolean)field(scene,"revealHeld"),"Ctrl release first preserves held Shift");
            scene.dispatchEvent(new MouseEvent(scene,MouseEvent.MOUSE_PRESSED,1,InputEvent.BUTTON2_DOWN_MASK,300,300,1,false,MouseEvent.BUTTON2));
            policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_RELEASED,KeyEvent.VK_SHIFT,0));
            ok((boolean)field(scene,"revealHeld"),"middle button still holds reveal");
            scene.dispatchEvent(new MouseEvent(scene,MouseEvent.MOUSE_RELEASED,1,0,300,300,1,false,MouseEvent.BUTTON2));
            ok(!(boolean)field(scene,"revealHeld"),"both released clears reveal");
            scene.setInputBlocked(true);policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_PRESSED,KeyEvent.VK_SHIFT,InputEvent.SHIFT_DOWN_MASK));
            ok(!(boolean)field(scene,"revealHeld"),"blocked scene never highlights");scene.setInputBlocked(false);
            scene.handleShiftKey(key(scene,KeyEvent.KEY_PRESSED,KeyEvent.VK_SHIFT,InputEvent.SHIFT_DOWN_MASK),false);
            ok(!(boolean)field(scene,"revealHeld"),"puzzle window cannot highlight background");

            JButton button=hud.noteButton;
            for(int code:new int[]{KeyEvent.VK_TAB,KeyEvent.VK_SPACE})for(int type:new int[]{KeyEvent.KEY_PRESSED,KeyEvent.KEY_RELEASED}){
                KeyEvent e=key(button,type,code,0);ok(policy.dispatchKeyEvent(e)&&e.isConsumed(),"navigation/button key consumed");
            }
            ok(policy.dispatchKeyEvent(key(button,KeyEvent.KEY_PRESSED,KeyEvent.VK_TAB,InputEvent.SHIFT_DOWN_MASK)),"reverse tab also blocked");
            ok(!policy.dispatchKeyEvent(key(hud.dialogue,KeyEvent.KEY_RELEASED,KeyEvent.VK_SPACE,0)),"dialogue Space remains available");
            ok(!policy.dispatchKeyEvent(key(button,KeyEvent.KEY_PRESSED,KeyEvent.VK_ENTER,0)),"explicit Enter unchanged");
            for(int code:new int[]{KeyEvent.VK_8,KeyEvent.VK_9,KeyEvent.VK_0,KeyEvent.VK_LEFT})ok(!policy.dispatchKeyEvent(key(scene,KeyEvent.KEY_PRESSED,code,InputEvent.SHIFT_DOWN_MASK)),"puzzle hotkeys pass through");
            JPanel explicit=new JPanel();explicit.putClientProperty("explicitTabControl",true);hud.add(explicit);
            ok(!policy.dispatchKeyEvent(key(explicit,KeyEvent.KEY_PRESSED,KeyEvent.VK_TAB,0)),"explicit wave control Tab retained");hud.remove(explicit);
            JButton outside=new JButton();ok(!policy.dispatchKeyEvent(key(outside,KeyEvent.KEY_PRESSED,KeyEvent.VK_SPACE,0)),"unrelated UI untouched");
            button.doClick(0);ok(hud.notebook.isVisible(),"mouse button action still opens notebook");
            hud.closeNotebook();policy.reset();esc(policy,hud,KeyEvent.KEY_PRESSED);ok(hud.gameMenu.isVisible(),"focus reset permits next press");
        }finally{policy.close();hud.removeNotify();}
    }
    static void viewport()throws Exception{
        Path out=timeescape.testutil.ArtifactPaths.output("v173-preview");Files.createDirectories(out);
        var hits=new ArrayList<String>();var scene=new GameScenePanel(hits::add);scene.restorePowered(true);
        var hitTest=GameScenePanel.class.getDeclaredMethod("hitTest",Point.class);hitTest.setAccessible(true);
        var display=GameScenePanel.class.getDeclaredMethod("displayRect");display.setAccessible(true);
        try{
            for(int[] size:new int[][]{{1020,900},{1020,580},{1280,720},{1440,900},{1920,1080},{2560,1080}}){
                scene.setSize(size[0],size[1]);Rectangle r;
                for(Era era:Era.values()){
                    scene.setEra(era);
                    r=SceneViewport.safeZoom(size[0],size[1],era);
                    ok(r.equals(display.invoke(scene)),"render and input share safe viewport");
                    ok(Math.abs(r.width*1080.-r.height*1920.)<=1920,"aspect ratio retained within one pixel");
                    for(Hotspot h:HotspotCatalog.of(era)){
                        Rectangle b=h.bounds();
                        Rectangle screen=new Rectangle(r.x+(int)Math.floor(b.x*r.width/1920.),r.y+(int)Math.floor(b.y*r.height/1080.),(int)Math.ceil(b.width*r.width/1920.),(int)Math.ceil(b.height*r.height/1080.));
                        ok(new Rectangle(0,0,size[0]+1,size[1]+1).contains(screen),"entire hotspot visible: "+era+" "+h.id());
                    }
                }
                scene.setEra(Era.PRESENT);
                r=SceneViewport.safeZoom(size[0],size[1],Era.PRESENT);
                Hotspot box=HotspotCatalog.of(Era.PRESENT).stream().filter(h->h.id().equals("CASE")).findFirst().orElseThrow();
                Rectangle b=box.bounds();boolean clicked=false;
                for(int y=b.y+5;y<b.y+b.height-5&&!clicked;y+=5)for(int x=b.x+5;x<b.x+b.width-5&&!clicked;x+=5){
                    if(!box.contains(x,y))continue;
                    Point p=new Point(r.x+(int)Math.round(x*r.width/1920.),r.y+(int)Math.round(y*r.height/1080.));
                    Hotspot found=(Hotspot)hitTest.invoke(scene,p);if(found==null||!found.id().equals("CASE"))continue;
                    int before=hits.size();scene.dispatchEvent(new MouseEvent(scene,MouseEvent.MOUSE_CLICKED,1,0,p.x,p.y,1,false,MouseEvent.BUTTON1));
                    clicked=hits.size()==before+1&&hits.getLast().equals("CASE");
                }
                ok(clicked,"tutorial case clickable at "+size[0]+"x"+size[1]);
                Point margin=r.x>0?new Point(0,size[1]/2):r.y>0?new Point(size[0]/2,0):null;
                if(margin!=null)ok(hitTest.invoke(scene,margin)==null,"margin never activates hidden hotspots");
            }
            GameState state=GameState.newGame();scene.setEra(Era.PRESENT);scene.setProgressHints(state);
            var missions=new MissionPanel();missions.refresh(state);var inventory=new InventoryPanel(id->{});inventory.refresh(state,false);
            var hud=new GameHud(scene,missions,inventory,()->{},()->{},()->{},sound->{});
            try{for(int[] size:new int[][]{{1020,900},{1500,880}}){
                hud.setSize(size[0],size[1]);VerifySettings92.layout(hud);VerifySettings92.layout(hud);
                BufferedImage im=new BufferedImage(size[0],size[1],BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();hud.printAll(g);g.dispose();
                ImageIO.write(im,"png",out.resolve("room-"+size[0]+"x"+size[1]+".png").toFile());
            }}finally{hud.removeNotify();}
        }finally{scene.removeNotify();}
        ok(SceneViewport.fit(0,100).isEmpty(),"zero size safe");
    }
    public static void main(String[] args)throws Exception{
        ok(GraphicsEnvironment.isHeadless(),"headless required");
        SwingUtilities.invokeAndWait(()->{try{GameFonts.installDefaults();input();viewport();}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("PASS "+checks+" input repeat, modifier release, button isolation and viewport checks; no game or native windows.");
    }
}
