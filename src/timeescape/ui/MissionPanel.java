package timeescape.ui;
import timeescape.system.GameText;
import java.awt.*;import javax.swing.*;import timeescape.core.GameState;
public final class MissionPanel extends JPanel implements Scrollable {
 private String lastMessage="";private GameState state;
 private boolean messageRefreshPending;
 private final NotebookContent content=new NotebookContent(this);
 private int contentIndex;
 public MissionPanel(){setOpaque(false);setLayout(new RecordLayout());}
 /** Measure wrapped text at the actual viewport width before assigning its height. */
 private final class RecordLayout implements LayoutManager {
  public void addLayoutComponent(String name,Component c){}
  public void removeLayoutComponent(Component c){}
  private int width(){return getParent() instanceof JViewport v&&v.getWidth()>0?v.getWidth():Math.max(1,getWidth());}
  private int height(Component c,int width){
   if(c instanceof JTextArea t){if(t.getWidth()!=width)t.setSize(width,Math.max(1,t.getHeight()));return t.getPreferredSize().height;}
   return Math.min(c.getPreferredSize().height,c.getMaximumSize().height);
  }
  public Dimension preferredLayoutSize(Container c){int w=width(),h=0;for(Component child:c.getComponents())h+=height(child,w);return new Dimension(w,h);}
  public Dimension minimumLayoutSize(Container c){return new Dimension(1,1);}
  public void layoutContainer(Container c){int y=0,w=c.getWidth();for(Component child:c.getComponents()){int h=height(child,w);child.setBounds(0,y,w,h);y+=h;}}
 }
 public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
 public int getScrollableUnitIncrement(Rectangle r,int orientation,int direction){return 24;}
 public int getScrollableBlockIncrement(Rectangle r,int orientation,int direction){return Math.max(24,r.height-24);}
 public boolean getScrollableTracksViewportWidth(){return true;}
 public boolean getScrollableTracksViewportHeight(){return getParent() instanceof JViewport v&&getPreferredSize().height<v.getHeight();}
 // Coalesce message-only updates; a synchronous full refresh consumes this work.
 public void setLastMessage(String text){
  if(java.util.Objects.equals(lastMessage,text))return;
  lastMessage=text;
  if(state==null||messageRefreshPending)return;
  messageRefreshPending=true;
  SwingUtilities.invokeLater(()->{if(messageRefreshPending){messageRefreshPending=false;refresh(state);}});
 }
 String latestRecord(){return lastMessage;}
 private void text(String value,int size){
  String key="text-"+contentIndex++;
  content.add(content.reuse(key,java.util.List.of(value,size),()->{JTextArea t=NotebookStyle.text(value,size);NotebookWordWrap.apply(t);t.setAlignmentX(LEFT_ALIGNMENT);return t;}));
  content.add(content.reuse("gap-"+contentIndex++,10,()->Box.createVerticalStrut(10)));
 }
 private void line(){
  content.add(content.reuse("line-"+contentIndex++,1,()->{JSeparator s=new JSeparator();s.setForeground(NotebookStyle.LINE);s.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));return s;}));
  content.add(content.reuse("gap-"+contentIndex++,17,()->Box.createVerticalStrut(17)));
 }
 public void refresh(GameState state){messageRefreshPending=false;this.state=state;content.begin();contentIndex=0;text(GameText.get("notebook.001"),18);
  text(state.introPresent()?state.introGoal():TimeTravelGuide.goal(state),16);
  if(!lastMessage.isBlank()){line();text(GameText.get("notebook.002"),18);text(lastMessage,16);}content.add(content.reuse("glue",0,Box::createVerticalGlue));
  content.finish();}
}
