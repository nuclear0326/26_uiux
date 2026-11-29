package timeescape.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import timeescape.core.GameState;

/** Stable component identity, selective updates, scroll and saved unread state, without native windows. */
public final class VerifyNotebookRefresh167 {
 static int checks;
 static void ok(boolean v,String reason){if(!v)throw new AssertionError(reason);checks++;}
 static JButton button(Container root,String id){return VerifyExpanded123.button(root,id);}
 static GameState initial(){GameState s=GameState.newGame();s.takePrototype();s.usePrototype();s.complete("PZ004");s.collect("USB");for(String id:new String[]{"ACT_GET_CIPHER","PZ006","PZ001","PZ007","PZ021"})s.complete(id);s.collect("CASE");return s;}
 static void same(Component[] expected,Container panel,String why){ok(Arrays.equals(expected,panel.getComponents()),why);}
 public static void main(String[] args)throws Exception{
  ok(GraphicsEnvironment.isHeadless(),"headless required");
  SwingUtilities.invokeAndWait(()->{
   GameFonts.installDefaults();GameState s=initial();int[] acquired={0},read={0},reset={0};
   InventoryPanel inventory=new InventoryPanel(id->{});inventory.setAcquisitionListener((id,name)->acquired[0]++,()->reset[0]++);inventory.setReadListener(()->read[0]++);inventory.refresh(s,false);
   MissionPanel mission=new MissionPanel();mission.setLastMessage("기록 확인");mission.refresh(s);
   Component[] rows=inventory.getComponents(),texts=mission.getComponents();
   int[] mutations={0};ContainerAdapter listener=new ContainerAdapter(){public void componentAdded(ContainerEvent e){mutations[0]++;}public void componentRemoved(ContainerEvent e){mutations[0]++;}};
   inventory.addContainerListener(listener);mission.addContainerListener(listener);
   JScrollPane scroll=new JScrollPane(inventory);scroll.setSize(340,200);scroll.doLayout();inventory.setSize(320,700);scroll.getViewport().setViewPosition(new Point(0,100));Point position=scroll.getViewport().getViewPosition();
   for(int i=0;i<100;i++){inventory.refresh(s,false);mission.refresh(s);mission.setLastMessage("기록 확인");}
   same(rows,inventory,"100 identical inventory refreshes reuse all rows");same(texts,mission,"100 identical mission refreshes reuse all text");
   ok(mutations[0]==0,"zero component additions/removals during no-op refreshes");ok(position.equals(scroll.getViewport().getViewPosition()),"no-op refresh preserves scroll");
   ok(acquired[0]==0&&reset[0]==1,"no duplicate acquisition or reset");
   var original=s.snapshot();JButton usb=button(inventory,"USB"),device=button(inventory,"DEVICE"),caseRow=button(inventory,"CASE");
   usb.dispatchEvent(new MouseEvent(usb,MouseEvent.MOUSE_ENTERED,0,0,2,2,0,false));inventory.refresh(s,false);
   same(rows,inventory,"acknowledgement retains every row");ok(read[0]==1&&!s.isItemUnread("USB")&&s.isItemUnread("CASE"),"one read callback and independent red dots");
   usb.dispatchEvent(new MouseEvent(usb,MouseEvent.MOUSE_ENTERED,0,0,2,2,0,false));ok(read[0]==1,"repeated hover not saved twice");
   GameState loaded=GameState.restore(s.catalog(),original);inventory.refresh(loaded,false);
   ok(button(inventory,"USB")==usb&&inventory.isUnread("USB"),"same-looking loaded save uses current unread state with reused row");
   usb.dispatchEvent(new MouseEvent(usb,MouseEvent.MOUSE_ENTERED,0,0,2,2,0,false));ok(!loaded.isItemUnread("USB")&&reset[0]==2,"cached listener acknowledges loaded state");
   RepaintManager previous=RepaintManager.currentManager(inventory);int[] dirty={0};
   RepaintManager.setCurrentManager(new RepaintManager(){@Override public void addDirtyRegion(JComponent c,int x,int y,int w,int h){if(c==usb)dirty[0]++;}});
   try{inventory.refresh(GameState.restore(s.catalog(),original),false);ok(dirty[0]>0,"older unread save repaints reused row immediately after hover, without intervening refresh");}finally{RepaintManager.setCurrentManager(previous);}
   inventory.refresh(loaded,false);
   loaded.collect("CELL");inventory.refresh(loaded,false);ok(acquired[0]==1&&button(inventory,"CELL")!=null,"only newly acquired item notified");
   ok(button(inventory,"DEVICE")==device&&button(inventory,"CASE")==caseRow,"unrelated item rows survive addition");
   Component heading=mission.getComponent(0),goal=mission.getComponent(2);mission.setLastMessage("변경된 기록");mission.refresh(s);
   ok(mission.getComponent(0)==heading&&mission.getComponent(2)==goal,"message-only refresh preserves goal and heading");
   ok(Arrays.stream(mission.getComponents()).anyMatch(c->c instanceof JTextArea t&&t.getText().equals("변경된 기록")),"latest message shown");
   // Scaling must neither churn properties at the same size nor compound a later resize.
   JPanel scaled=new JPanel();scaled.setBorder(BorderFactory.createEmptyBorder(3,4,5,6));JLabel label=new JLabel("연구 노트");label.setFont(GameFonts.body(16));label.setPreferredSize(new Dimension(100,30));scaled.add(label);
   NotebookScale.apply(scaled,1.25);int[] propertyChanges={0};label.addPropertyChangeListener(e->{if(Set.of("font","preferredSize","minimumSize","maximumSize").contains(e.getPropertyName()))propertyChanges[0]++;});var border=scaled.getBorder();
   for(int i=0;i<100;i++)NotebookScale.apply(scaled,1.25);
   ok(propertyChanges[0]==0&&border==scaled.getBorder(),"same-scale traversal has no font/size/border mutations");
   NotebookScale.apply(scaled,.75);ok(label.getFont().getSize2D()==12&&label.getPreferredSize().equals(new Dimension(75,23)),"resize uses original dimensions");
   NotebookScale.apply(scaled,1.25);ok(label.getFont().getSize2D()==20&&label.getPreferredSize().equals(new Dimension(125,38)),"scale round trip exact");
   // An unchanged reference page remains mounted, including its scrollable contents.
   loaded.complete("ACT_GET_CIPHER");loaded.complete("PZ006");inventory.refresh(loaded,false);
   button(inventory,"inventory-archive-toggle").doClick(0);button(inventory,"CIPHER_TABLE").doClick(0);
   Component page=inventory.getComponent(0);inventory.refresh(loaded,false);ok(inventory.getComponent(0)==page,"open reference page retained");
   button(inventory,"archive-document-back").doClick(0);ok(inventory.archiveExpanded(),"reference back retains expanded state");
   var mark=loaded.snapshot();inventory.refresh(loaded,false);ok(mark.equals(loaded.snapshot()),"render never mutates save state");
  });
  SwingUtilities.invokeAndWait(()->{});
  System.out.println("PASS "+checks+" selective notebook updates, read state and scale checks. 100 identical refreshes: zero row additions/removals.");
 }
}
