package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import timeescape.system.AudioSettings;
import timeescape.core.GameState;
import timeescape.puzzle.RepairModels.Wires;

/** Real Swing input and offscreen layouts. No frame, game launch or real audio device. */
public final class VerifyUsability144 {
 static int checks;
 static void ok(boolean value,String detail){if(!value)throw new AssertionError(detail);checks++;}
 static void event(JSlider s,int type,int x,int clicks){s.dispatchEvent(new MouseEvent(s,type,System.currentTimeMillis(),type==MouseEvent.MOUSE_DRAGGED?MouseEvent.BUTTON1_DOWN_MASK:0,x,s.getHeight()/2,clicks,false,type==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));}
 static void sliders(AudioSettingsPanel panel){
  for(JSlider s:panel.sliders){
   s.setEnabled(true);s.setValue(100);
   event(s,MouseEvent.MOUSE_PRESSED,s.getWidth()/4,1);
   ok(s.getValue()<40&&s.getValue()>10&&s.getValueIsAdjusting(),"first track press jumps to pointer: "+s.getName()+" value="+s.getValue()+" adjusting="+s.getValueIsAdjusting()+" bounds="+s.getBounds()+" ui="+s.getUI());
   event(s,MouseEvent.MOUSE_DRAGGED,s.getWidth()*3/4,0);
   ok(s.getValue()>60&&s.getValue()<90,"same first press can drag immediately");
   event(s,MouseEvent.MOUSE_RELEASED,s.getWidth()*3/4,1);
   ok(!s.getValueIsAdjusting(),"release commits adjustment");
   s.setEnabled(false);int previous=s.getValue();event(s,MouseEvent.MOUSE_PRESSED,0,1);event(s,MouseEvent.MOUSE_DRAGGED,0,0);ok(s.getValue()==previous,"disabled slider ignores drag");s.setEnabled(true);
  }
 }
 static void labels(Container c){for(Component x:c.getComponents())if(x.isVisible()){
  if(x instanceof JLabel l&&!l.getText().isBlank()&&!l.getText().startsWith("<html>"))ok(l.getFontMetrics(l.getFont()).stringWidth(l.getText())<=l.getWidth(),"label fits: "+l.getText());
  if(x instanceof Container nested)labels(nested);
 }}
 public static void main(String[] args)throws Exception{
  Path out=timeescape.testutil.ArtifactPaths.output("v144-preview");Files.createDirectories(out);
  Path file=Files.createTempDirectory("audio144").resolve("audio.properties");Files.writeString(file,"BGM=25\nAMBIENCE=60\nSFX=80\n");
  AudioSettings old=new AudioSettings(file);old.ready().get();ok(old.volume(AudioSettings.Channel.MASTER)==100&&old.multiplier(AudioSettings.Channel.BGM)==.25f,"legacy preferences retain mix with master default 100");
  old.set(AudioSettings.Channel.MASTER,40);old.save().get();AudioSettings restored=new AudioSettings(file);restored.ready().get();ok(restored.volume(AudioSettings.Channel.MASTER)==40&&Math.abs(restored.multiplier(AudioSettings.Channel.BGM)-.1f)<.0001,"master persists and multiplies category");ok(restored.volume(AudioSettings.Channel.AMBIENCE)==60,"master does not rewrite category values");
  AudioSettings.get().ready().get();
  SwingUtilities.invokeAndWait(()->{try{
   GameFonts.installDefaults();GameState state=new GameState();MissionPanel mission=new MissionPanel();mission.setLastMessage("장치의 사고 기록을 확인했습니다.");mission.refresh(state);
   GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(timeescape.model.Era.PRESENT);scene.restorePowered(true);InventoryPanel inventory=new InventoryPanel(id->{});inventory.refresh(state,false);
   GameHud hud=new GameHud(scene,mission,inventory,()->{},()->{},()->{});
   float previous=0;int previousDialogue=0;
   for(int[] size:new int[][]{{1020,650},{1440,810},{1920,1080},{2560,1440}}){
    hud.setSize(size[0],size[1]);VerifySettings92.layout(hud);hud.openGameMenu();hud.gameMenu.showPage("settings");
    var image=VerifyRepairPanels.render(hud,size[0],size[1]);labels(hud.gameMenu.audioSettings);
    ok(hud.gameMenu.panel.contains(hud.gameMenu.audioSettings.getBounds()),"settings within modal");
    ok(hud.gameMenu.introCheck.getFontMetrics(hud.gameMenu.introCheck.getFont()).stringWidth(hud.gameMenu.introCheck.getText())+34<=hud.gameMenu.introCheck.getWidth(),"full checkbox label fits");
    JSlider slider=hud.gameMenu.audioSettings.sliders[0];float font=hud.gameMenu.introCheck.getFont().getSize2D();ok(font>previous,"checkbox grows with viewport");previous=font;
    if(size[0]==1440){sliders(hud.gameMenu.audioSettings);ImageIO.write(image,"png",out.resolve("01-settings.png").toFile());}
    hud.gameMenu.showPage("help");image=VerifyRepairPanels.render(hud,size[0],size[1]);HelpContent help=hud.gameMenu.helpContent;
    ok(help.contentBottom<=help.getHeight(),"help fits vertically at "+size[0]);for(Rectangle line:help.guideLines)ok(new Rectangle(0,0,help.getWidth(),help.getHeight()).contains(line),"help guide fits");
    ImageIO.write(image,"png",out.resolve("02-help-"+size[0]+".png").toFile());
    hud.closeGameMenu();hud.showExplanation("연구 노트에서 현재 목표를 확인하세요. 장치를 조사하면 다음 단서를 확인할 수 있습니다.");image=VerifyRepairPanels.render(hud,size[0],size[1]);
    ok(hud.dialogue.getHeight()>previousDialogue,"dialogue follows viewport");previousDialogue=hud.dialogue.getHeight();hud.dialogue.revealAll();
    if(size[0]==1440)ImageIO.write(VerifyRepairPanels.render(hud,size[0],size[1]),"png",out.resolve("03-message.png").toFile());hud.dismissDialogue();
   }
   hud.setSize(1440,810);hud.openNotebook("records");var note=VerifyRepairPanels.render(hud,1440,810);
   java.util.List<JTextArea> text=new ArrayList<>();for(Component c:mission.getComponents())if(c instanceof JTextArea t)text.add(t);
   ok(text.size()>=4&&text.get(1).getFont().equals(text.get(text.size()-1).getFont()),"current goal and recent record share body font");ImageIO.write(note,"png",out.resolve("04-notebook.png").toFile());hud.removeNotify();
   WiresPuzzlePanel wires=new WiresPuzzlePanel(()->{},()->{});Dimension large=RepairPuzzleDialog.wiringSize(new Dimension(1920,1080));ImageIO.write(VerifyRepairPanels.render(wires,large.width,large.height),"png",out.resolve("05-wires.png").toFile());
   ok(((Number)VerifyRepairPanels.field(VerifyRepairPanels.field(wires,"board"),"scale")).doubleValue()*24>30,"large-window wiring cells exceed 30 pixels");
   VerifyRepairPanels.fillWires(wires,false);Wires model=(Wires)VerifyRepairPanels.field(wires,"wires");var original=new ArrayList<>(model.paths.get(0));Point middle=original.get(5);
   VerifyRepairPanels.doubleClick(wires,190+middle.x*24,30+middle.y*24);ok(model.paths.get(0).equals(original.subList(0,6)),"double click keeps clicked cell and prefix");ok(!model.connected(0)&&!wires.action.isEnabled(),"partial erase invalidates completion");
   Point next=original.get(6);VerifyRepairPanels.event(wires,MouseEvent.MOUSE_DRAGGED,190+next.x*24,30+next.y*24);ok(model.paths.get(0).getLast().equals(next),"resume from clicked cell");wires.cancelSession();
   AccidentLogPanel log=new AccidentLogPanel(()->{},()->{});VerifyRepairPanels.render(log,1000,820);log.openEvidence();ImageIO.write(VerifyRepairPanels.render(log,1000,820),"png",out.resolve("06-reference.png").toFile());ok(log.evidence.pages.getComponentCount()==1,"one normal procedure reference page");log.cancelSession();
   System.out.println("PASS "+checks+" direct input, legacy audio, master persistence, scaling, notebook, wiring and reference checks; no game windows.");
  }catch(Exception e){throw new RuntimeException(e);}});
  AudioSettings.get().save().get();
 }
}

