package timeescape.ui;
import timeescape.system.GameText;
import java.awt.*;import java.util.function.Consumer;import javax.swing.*;
import timeescape.core.GameState;
/** A single scrolling column of actual owned items; the whole row is actionable. */
public final class InventoryPanel extends JPanel implements Scrollable {
 private final Consumer<String> onClick;
 private final NotebookContent content=new NotebookContent(this);
 private java.util.Set<String> unread=java.util.Set.of();
 private record RowData(String title,String detail,String id,boolean selected,boolean archive){}
 private InventoryItemDrag.Target itemDrag;
 void setItemDrag(InventoryItemDrag.Target target){itemDrag=target;}
 private GameState observedState;
 private boolean archiveExpanded,lastSelected;
 private String readingDocument;
 private java.util.List<String> archived=java.util.List.of();
 private final java.util.List<JButton> archivedRows=new java.util.ArrayList<>();
 boolean archiveExpanded(){return archiveExpanded;}
 String readingDocument(){return readingDocument;}
 java.util.List<String> archivedIds(){return archived;}
 boolean hasUnreadArchive(){return archived.stream().anyMatch(this::isUnread);}

 private java.util.Set<String> observed=java.util.Set.of();
 private Runnable readChanged=()->{};
 void setReadListener(Runnable callback){readChanged=callback;}
 private java.util.function.BiConsumer<String,String> acquired=(id,name)->{};
 private Runnable resetNotices=()->{};
 void setAcquisitionListener(java.util.function.BiConsumer<String,String> callback,Runnable reset){acquired=callback;resetNotices=reset;}
 boolean isUnread(String id){return observedState!=null&&observedState.isItemUnread(id);}
 void acknowledge(String id){if(interactionAllowed.getAsBoolean()&&observedState!=null&&observedState.markItemRead(id)){var next=new java.util.HashSet<>(unread);next.remove(id);unread=java.util.Set.copyOf(next);repaintReadMark(id);readChanged.run();}}
 private void syncItems(GameState s){
  java.util.Set<String> current=new java.util.LinkedHashSet<>();for(String id:s.catalog().items().keySet())if(s.has(id))current.add(id);
  if(observedState!=s){observedState=s;observed=current;archiveExpanded=false;readingDocument=null;resetNotices.run();return;}
  for(String id:current)if(!observed.contains(id)){acquired.accept(id,itemName(s,id));}
  observed=current;
 }
 static String itemName(GameState s,String id){return switch(id){case "CALIBRATION_RECORD"->GameText.get("item.CALIBRATION_RECORD.name");case "CORE_BLUEPRINT"->GameText.get("item.CORE_BLUEPRINT.name");case "CORE_BLUEPRINT_PIECES"->GameText.get("item.CORE_BLUEPRINT_PIECES.name");case "FAULT_REPORT"->GameText.get("item.FAULT_REPORT.name");case "CIPHER_TABLE"->GameText.get("item.CIPHER_TABLE.name");case "USB"->s.usbComplete()?GameText.get("item.USB.name"):GameText.get("item.USB_EMPTY.name");case "CASE"->GameText.get("item.CASE.name");case "CELL"->GameText.get("item.CELL.name");case "MODULE"->GameText.get("item.MODULE.name");case "DEVICE"->GameText.get("item.DEVICE.name");case "SPARE"->GameText.get("item.SPARE.name");case "TUNED_SPARE"->GameText.get("item.TUNED_SPARE.name");case "CORE"->s.done("PZ030")?GameText.get("item.CORE.name"):s.done("PZ024")?GameText.get("item.CORE_LEGACY_OUTPUT.name"):GameText.get("item.CORE_LEGACY.name");case "ARCHIVE_LOG"->GameText.get("item.ARCHIVE_LOG.name");case "CLOCK_RECORD"->GameText.get("item.CLOCK_RECORD.name");case "STABILIZER"->GameText.get("item.STABILIZER.name");case "CORE_ASSEMBLY"->GameText.get("item.CORE_ASSEMBLY.name");default->id;};}

 private java.util.function.BooleanSupplier interactionAllowed=()->true;
 void setInteractionAllowed(java.util.function.BooleanSupplier allowed){interactionAllowed=allowed;}
 public InventoryPanel(Consumer<String> action){onClick=action;setOpaque(false);setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));}
 private void item(String title,String detail,String id,boolean selected){
  boolean archive=archived.contains(id);
  JButton row=content.reuse("item-"+id,new RowData(title,detail,id,selected,archive),()->archive?archiveRow(title,id):activeRow(title,detail,id,selected));
  if(archive)archivedRows.add(row);else content.add(row);
 }
 private JButton activeRow(String title,String detail,String id,boolean selected){
  JButton row=new JButton(){protected void paintComponent(Graphics graphics){Graphics2D g=(Graphics2D)graphics.create();LabTheme.quality(g);double scale=NotebookScale.of(this);g.scale(scale,scale);int w=(int)Math.round(getWidth()/scale),h=(int)Math.round(getHeight()/scale);if(getModel().isRollover()||selected||isFocusOwner()){g.setColor(new Color(151,111,53,40));g.fillRoundRect(0,0,w,h,8,8);}g.setColor(NotebookStyle.LINE);g.drawLine(0,h-1,w,h-1);g.drawLine(90,15,90,h-18);paintItem(g,id,12,h/2-28);if(isUnread(id)){g.setColor(new Color(250,230,206));g.fillOval(74,h/2-50,12,12);g.setColor(new Color(198,45,48));g.fillOval(76,h/2-48,8,8);}g.setColor(NotebookStyle.INK);g.setFont(GameFonts.button(16));int y=wrap(g,title,103,27,w-112,22);g.setFont(GameFonts.body(14));wrap(g,detail,103,y+7,w-112,20);if(selected){g.setColor(new Color(117,77,28));g.drawRoundRect(1,1,w-3,h-3,7,7);}g.dispose();}};
  java.awt.event.MouseAdapter read=new java.awt.event.MouseAdapter(){public void mouseEntered(java.awt.event.MouseEvent e){acknowledge(id);}public void mouseMoved(java.awt.event.MouseEvent e){acknowledge(id);}};row.addMouseListener(read);row.addMouseMotionListener(read);
  row.setName(id);row.setToolTipText(title+" — "+detail);row.getAccessibleContext().setAccessibleName(title);row.getAccessibleContext().setAccessibleDescription(detail);row.setPreferredSize(new Dimension(310,146));row.setMinimumSize(new Dimension(0,146));row.setMaximumSize(new Dimension(Integer.MAX_VALUE,146));row.setAlignmentX(LEFT_ALIGNMENT);row.setOpaque(false);row.setContentAreaFilled(false);row.setBorderPainted(false);row.setFocusPainted(false);row.setCursor(GameCursors.interact());row.addActionListener(e->{if(interactionAllowed.getAsBoolean()&&!Boolean.TRUE.equals(row.getClientProperty(InventoryItemDrag.SUPPRESS)))onClick.accept(id);});
  if(id.equals("TUNED_SPARE")){InventoryItemDrag drag=new InventoryItemDrag(row,()->interactionAllowed.getAsBoolean(),()->itemDrag);row.addMouseListener(drag);row.addMouseMotionListener(drag);}
  return row;
 }
 static int wrap(Graphics2D g,String text,int x,int y,int width,int line){StringBuilder current=new StringBuilder();for(char ch:text.toCharArray()){if(g.getFontMetrics().stringWidth(current.toString()+ch)>width&&current.length()>0){g.drawString(current.toString(),x,y);current.setLength(0);y+=line;}current.append(ch);}if(current.length()>0){g.drawString(current.toString(),x,y);y+=line;}return y;}
 static void prepareImages(){if(ATLAS==null)throw new IllegalStateException("Missing item atlas");}
 private static final java.awt.image.BufferedImage ATLAS=NotebookStyle.load("items.png");
 private static final java.util.Map<String,java.awt.image.BufferedImage> ICONS=new java.util.HashMap<>();
 static void paintItem(Graphics2D g,String id,int x,int y){
  if(id.equals("CORE_BLUEPRINT")){g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(CoreBlueprintDrawing.image(),x-8,y-16,78,78,null);return;}
  if(id.equals("CORE_BLUEPRINT_PIECES")){BlueprintPiecesIcon.paint(g,x-8,y-14);return;}
  if(id.equals("STABILIZER")){CoreTrayArt.inventoryModule(g,x,y);return;}
  if(id.equals("CIPHER_TABLE")){g.drawImage(CipherMemoOverlay.image(),x-8,y-16,80,74,null);return;}
  java.awt.image.BufferedImage icon=ICONS.computeIfAbsent(id,key->{int cell=switch(key){case "USB"->0;case "CASE"->1;case "CELL"->2;case "MODULE"->3;case "DEVICE"->4;case "SPARE","TUNED_SPARE"->5;case "CORE","STABILIZER","CORE_ASSEMBLY"->6;default->7;};int cw=ATLAS.getWidth()/4,ch=ATLAS.getHeight()/2;return ATLAS.getSubimage(cell%4*cw,cell/4*ch,cw,ch);});
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.drawImage(icon,x-12,y-22,90,90,null);
 }
 public void refresh(GameState s,boolean selected){syncItems(s);lastSelected=selected;archived=ArchivedResearch.items(s);archivedRows.clear();content.begin();syncReadMarks();
  if(readingDocument!=null&&archived.contains(readingDocument)){
   String id=readingDocument;
   content.add(content.reuse("document",java.util.List.of(id,itemName(s,id)),()->new ArchivedDocumentPanel(id,itemName(s,id),()->{if(!interactionAllowed.getAsBoolean())return;readingDocument=null;refresh(observedState,lastSelected);})));
   finishLayout();return;
  }
  readingDocument=null;
if(s.has("DEVICE"))item(GameText.get("item.DEVICE.name"),s.introPresent()?GameText.get("item.DEVICE.description.01"):s.flag("device_broken")&&!s.deviceComplete()&&!s.isWatchRepaired()?GameText.get("item.DEVICE.description.02"):s.done("PZ010")&&!s.roomUnlocked("future_1")?GameText.get("item.DEVICE.description.03"):s.isWatchRepaired()&&!s.isCoreInstalled()?GameText.get("item.DEVICE.description.04"):GameText.get("item.DEVICE.description.05"),"DEVICE",false);
  if(s.has("CALIBRATION_RECORD"))item(GameText.get("item.CALIBRATION_RECORD.name"),GameText.get("item.CALIBRATION_RECORD.description.01"),"CALIBRATION_RECORD",false);
  if(s.has("SPARE"))item(GameText.get("item.SPARE.name"),GameText.get("item.SPARE.description.01"),"SPARE",false);
  if(s.has("TUNED_SPARE"))item(GameText.get("item.TUNED_SPARE.name"),selected?GameText.get("item.TUNED_SPARE.description.01"):GameText.get("item.TUNED_SPARE.description.02"),"TUNED_SPARE",selected);
  if(s.has("CORE"))item(itemName(s,"CORE"),s.done("PZ024")?GameText.get("item.CORE.description.01"):GameText.get("item.CORE.description.02"),"CORE",false);
  if(s.has("CORE_BLUEPRINT"))item(GameText.get("item.CORE_BLUEPRINT.name"),GameText.get("item.CORE_BLUEPRINT.description.01"),"CORE_BLUEPRINT",false);
  if(s.has("CORE_BLUEPRINT_PIECES"))item(GameText.get("item.CORE_BLUEPRINT_PIECES.name"),GameText.get("item.CORE_BLUEPRINT_PIECES.description.01"),"CORE_BLUEPRINT_PIECES",false);
  if(s.has("ARCHIVE_LOG"))item(GameText.get("item.ARCHIVE_LOG.name"),GameText.get("item.ARCHIVE_LOG.description.01"),"ARCHIVE_LOG",false);
  if(s.has("CLOCK_RECORD"))item(GameText.get("item.CLOCK_RECORD.name"),GameText.get("item.CLOCK_RECORD.description.01"),"CLOCK_RECORD",false);
  if(s.has("STABILIZER"))item(GameText.get("item.STABILIZER.name"),GameText.get("item.STABILIZER.description.01"),"STABILIZER",false);
  if(s.has("CORE_ASSEMBLY"))item(GameText.get("item.CORE_ASSEMBLY.name"),s.timeLinksSatisfied()?GameText.get("item.CORE_ASSEMBLY.description.01"):GameText.get("item.CORE_ASSEMBLY.description.02"),"CORE_ASSEMBLY",false);
  if(s.has("USB"))item(s.usbComplete()?GameText.get("item.USB.name"):GameText.get("item.USB_EMPTY.name"),s.done("PZ028")?GameText.get("item.USB.description.01"):s.available("PZ028")?GameText.get("item.USB.description.02"):s.done("PZ021")?GameText.get("item.USB.description.03"):s.usbComplete()?GameText.get("item.USB.description.04"):GameText.get("item.USB.description.05"),"USB",false);
  if(s.has("FAULT_REPORT"))item(GameText.get("item.FAULT_REPORT.name"),GameText.get("item.FAULT_REPORT.description.01"),"FAULT_REPORT",false);
  if(s.has("CIPHER_TABLE"))item(GameText.get("item.CIPHER_TABLE.name"),GameText.get("item.CIPHER_TABLE.description.01"),"CIPHER_TABLE",false);
  for(String id:new String[]{"CASE","CELL","MODULE"})if(s.has(id))item(switch(id){case "CASE"->GameText.get("item.CASE.name");case "CELL"->GameText.get("item.CELL.name");default->GameText.get("item.MODULE.name");},switch(id){case "CASE"->GameText.get("inventory.026");case "CELL"->GameText.get("inventory.027");default->GameText.get("inventory.028");},id,false);
  int active=content.size();
  if(active>0)content.addFirst(content.reuse("heading",active,()->sectionHeading(GameText.get("inventory.029"),active)));
  if(!archived.isEmpty()){
   content.add(content.reuse("archive-header",java.util.List.of(archived.size(),archiveExpanded),this::archiveHeader));
   if(archiveExpanded){for(String id:ArchivedResearch.IDS)for(JButton row:archivedRows)if(id.equals(row.getName()))content.add(row);}
   else {content.add(content.reuse("archive-hint",0,()->{JTextArea hint=NotebookStyle.text(GameText.get("inventory.030"),14);hint.setAlignmentX(LEFT_ALIGNMENT);hint.setPreferredSize(new Dimension(310,65));hint.setMaximumSize(new Dimension(Integer.MAX_VALUE,65));return hint;}));}
  }
  if(content.size()==0){content.add(content.reuse("empty",0,()->{JTextArea empty=NotebookStyle.text(GameText.get("inventory.031"),16);empty.setAlignmentX(LEFT_ALIGNMENT);return empty;}));}finishLayout();
 }
 private void finishLayout(){content.finish();}
 private void repaintReadMark(String id){
  for(Component child:getComponents())if(id.equals(child.getName())||"inventory-archive-toggle".equals(child.getName()))child.repaint();
 }
 private void syncReadMarks(){
  java.util.Set<String> next=new java.util.HashSet<>();for(String id:observed)if(isUnread(id))next.add(id);
  java.util.Set<String> changed=new java.util.HashSet<>(unread);changed.addAll(next);
  for(String id:changed)if(unread.contains(id)!=next.contains(id))repaintReadMark(id);
  unread=java.util.Set.copyOf(next);
 }
 private JComponent sectionHeading(String label,int count){
  JComponent heading=new JComponent(){protected void paintComponent(Graphics raw){Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double scale=NotebookScale.of(this);g.scale(scale,scale);int w=(int)(getWidth()/scale);g.setColor(new Color(107,78,39));g.setFont(GameFonts.button(15));g.drawString(label,2,22);String value=String.valueOf(count);g.drawString(value,w-g.getFontMetrics().stringWidth(value)-5,22);g.dispose();}};
  heading.setName("inventory-heading");heading.setAlignmentX(LEFT_ALIGNMENT);heading.setPreferredSize(new Dimension(310,34));heading.setMaximumSize(new Dimension(Integer.MAX_VALUE,34));return heading;
 }
 private JButton archiveHeader(){
  JButton toggle=new JButton(){protected void paintComponent(Graphics raw){Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double scale=NotebookScale.of(this);g.scale(scale,scale);int w=(int)(getWidth()/scale);g.setColor(new Color(104,76,36,getModel().isRollover()?40:25));g.fillRoundRect(1,7,w-3,40,5,5);g.setColor(new Color(133,104,64,120));g.drawRoundRect(1,7,w-3,40,5,5);g.setColor(NotebookStyle.INK);if(archiveExpanded)g.fillPolygon(new int[]{13,23,18},new int[]{23,23,29},3);else g.fillPolygon(new int[]{14,14,20},new int[]{20,30,25},3);g.setFont(GameFonts.button(16));g.drawString(GameText.get("inventory.032"),34,33);if(hasUnreadArchive())redDot(g,148,20);String count=String.valueOf(archived.size());g.setColor(NotebookStyle.INK);g.drawString(count,w-14-g.getFontMetrics().stringWidth(count),33);if(isFocusOwner())g.drawRoundRect(4,10,w-9,34,4,4);g.dispose();}};
  toggle.setName("inventory-archive-toggle");toggle.getAccessibleContext().setAccessibleName(GameText.get("inventory.033")+archived.size()+GameText.get("inventory.034")+(archiveExpanded?GameText.get("inventory.035"):GameText.get("inventory.036")));toggle.setToolTipText(GameText.get("inventory.037"));plainRow(toggle,54);
  toggle.addActionListener(e->{if(!interactionAllowed.getAsBoolean())return;archiveExpanded=!archiveExpanded;refresh(observedState,lastSelected);});return toggle;
 }
 private static void redDot(Graphics2D g,int x,int y){g.setColor(new Color(250,230,206));g.fillOval(x-2,y-2,12,12);g.setColor(new Color(198,45,48));g.fillOval(x,y,8,8);}
 private void plainRow(JButton row,int height){row.setAlignmentX(LEFT_ALIGNMENT);row.setOpaque(false);row.setContentAreaFilled(false);row.setBorderPainted(false);row.setFocusPainted(false);row.setCursor(GameCursors.interact());row.setPreferredSize(new Dimension(310,height));row.setMinimumSize(new Dimension(0,height));row.setMaximumSize(new Dimension(Integer.MAX_VALUE,height));}
 private JButton archiveRow(String title,String id){
  String detail=ArchivedResearch.summary(id);
  JButton row=new JButton(){protected void paintComponent(Graphics raw){Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);double scale=NotebookScale.of(this);g.scale(scale,scale);int w=(int)(getWidth()/scale),h=(int)(getHeight()/scale);if(getModel().isRollover()||isFocusOwner()){g.setColor(new Color(151,111,53,40));g.fillRoundRect(0,0,w,h,8,8);}g.setColor(NotebookStyle.LINE);g.drawLine(0,h-1,w,h-1);Graphics2D icon=(Graphics2D)g.create();icon.translate(8,14);icon.scale(.64,.64);paintItem(icon,id,12,22);icon.dispose();if(isUnread(id))redDot(g,52,12);g.setColor(NotebookStyle.INK);g.setFont(GameFonts.button(15));int y=wrap(g,title,76,25,w-85,20);g.setColor(new Color(111,88,56));g.setFont(GameFonts.body(14));wrap(g,detail,76,y+3,w-85,19);g.dispose();}};
  row.setName(id);row.getAccessibleContext().setAccessibleName(title);row.getAccessibleContext().setAccessibleDescription(GameText.get("inventory.038")+detail);row.setToolTipText(title+" — "+detail);plainRow(row,90);
  java.awt.event.MouseAdapter read=new java.awt.event.MouseAdapter(){public void mouseEntered(java.awt.event.MouseEvent e){acknowledge(id);}public void mouseMoved(java.awt.event.MouseEvent e){acknowledge(id);}};row.addMouseListener(read);row.addMouseMotionListener(read);
  row.addActionListener(e->{if(!interactionAllowed.getAsBoolean()||!archived.contains(id))return;acknowledge(id);readingDocument=id;refresh(observedState,lastSelected);scrollRectToVisible(new Rectangle(0,0,1,1));});return row;
 }
 public Dimension getPreferredScrollableViewportSize(){return new Dimension(320,450);}public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 24;}public int getScrollableBlockIncrement(Rectangle r,int o,int d){return r.height-24;}public boolean getScrollableTracksViewportWidth(){return true;}public boolean getScrollableTracksViewportHeight(){return false;}
}
