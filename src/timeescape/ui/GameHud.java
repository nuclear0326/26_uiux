package timeescape.ui;
import timeescape.system.GameText;
import java.awt.*;import java.awt.event.*;import javax.swing.*;
/** Production HUD shared with offscreen verification. */
public final class GameHud extends JPanel {
 final JLayeredPane layers=new JLayeredPane();final TurningNotebook notebook;final JPanel pages=new JPanel(new CardLayout());
 final JButton noteButton=NotebookStyle.button(GameText.get("hud.001"),true),recordTab=NotebookStyle.button(GameText.get("hud.002"),false),inventoryTab=NotebookStyle.button(GameText.get("hud.003"),false);
 final GameMenuOverlay gameMenu;
 final ResearchMemoOverlay researchMemo=new ResearchMemoOverlay(this::closeResearchMemo);
 final CipherMemoOverlay cipherMemo=new CipherMemoOverlay(this::closeCipherMemo);
 final ItemInstallOverlay itemInstall=new ItemInstallOverlay(this::cancelItemDrag);
 private java.util.function.Supplier<java.util.function.BooleanSupplier> itemInstaller=()->null;
 final ItemAcquisitionToast itemNotice=new ItemAcquisitionToast();
 final FirstTravelOverlay travel=new FirstTravelOverlay();
 final DialogueOverlay dialogue=new DialogueOverlay();
 private final GameScenePanel gameScene;
 private JButton helpControl,menuControl;
 final JLabel timeValue=new JLabel(GameText.get("hud.004")),placeValue=new JLabel(GameText.get("hud.005"));
 final JLabel location=new JLabel("TIME ESCAPE");
 private final MissionPanel missions;private String selectedPage="records";
 private final java.util.function.Consumer<String> sound;
 public GameHud(GameScenePanel scene,MissionPanel missions,InventoryPanel inventory,Runnable help,Runnable reset,Runnable menu){
  this(scene,missions,inventory,help,reset,menu,effect->timeescape.system.GameAudio.get().play(effect));
 }
 GameHud(GameScenePanel scene,MissionPanel missions,InventoryPanel inventory,Runnable help,Runnable reset,Runnable menu,java.util.function.Consumer<String> sound){
  this.sound=java.util.Objects.requireNonNull(sound);notebook=new TurningNotebook(sound);
  this.missions=missions;this.gameScene=scene;inventory.setAcquisitionListener(itemNotice::enqueue,itemNotice::clear);gameMenu=new GameMenuOverlay(scene,this::closeGameMenu,menu,reset);inventory.setInteractionAllowed(()->!itemInstall.active()&&!notebook.isTurning()&&!gameMenu.isVisible()&&!cipherMemo.isVisible()&&!researchMemo.isVisible()&&!dialogue.isVisible()&&!travel.isVisible());setLayout(new BorderLayout());setBackground(new Color(20,19,17));
  JPanel header=new JPanel(new BorderLayout(18,0));header.setBackground(new Color(27,25,22));header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,NotebookStyle.LINE),BorderFactory.createEmptyBorder(9,20,9,18)));
  location.setFont(GameFonts.title(19));location.setForeground(new Color(236,222,194));
  JPanel identity=new JPanel(new FlowLayout(FlowLayout.LEFT,22,0));identity.setOpaque(false);identity.add(location);
  JSeparator divider=new JSeparator(SwingConstants.VERTICAL);divider.setForeground(new Color(112,98,75));divider.setPreferredSize(new Dimension(1,34));identity.add(divider);
  JPanel timeField=locationField(GameText.get("hud.006"),timeValue);timeField.setBorder(BorderFactory.createEmptyBorder(0,0,0,28));identity.add(timeField);identity.add(locationField(GameText.get("hud.007"),placeValue));header.add(identity);
  JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,9,0));buttons.setOpaque(false);JButton helpButton=NotebookStyle.button("?",true),menuButton=NotebookStyle.button("",true);menuButton.setName("hamburger");helpControl=helpButton;menuControl=menuButton;helpButton.setPreferredSize(new Dimension(38,36));menuButton.setPreferredSize(new Dimension(38,36));
  helpButton.setToolTipText(GameText.get("hud.008"));helpButton.getAccessibleContext().setAccessibleName(GameText.get("hud.008"));menuButton.setToolTipText(GameText.get("hud.009"));menuButton.getAccessibleContext().setAccessibleName(GameText.get("hud.009"));
  noteButton.addActionListener(e->{if(notebook.isVisible())closeNotebook();else openNotebook(selectedPage);});helpButton.addActionListener(e->help.run());
  menuButton.addActionListener(e->{if(gameMenu.isVisible())closeGameMenu();else openGameMenu();});buttons.add(noteButton);buttons.add(helpButton);buttons.add(menuButton);header.add(buttons,BorderLayout.EAST);add(header,BorderLayout.NORTH);
  layers.setLayout(new LayoutManager(){public void addLayoutComponent(String n,Component c){}public void removeLayoutComponent(Component c){}public Dimension preferredLayoutSize(Container c){return new Dimension(1440,755);}public Dimension minimumLayoutSize(Container c){return new Dimension(800,500);}public void layoutContainer(Container c){int w=c.getWidth(),h=c.getHeight();scene.setBounds(0,0,w,h);itemInstall.setBounds(0,0,w,h);researchMemo.setBounds(0,0,w,h);researchMemo.doLayout();cipherMemo.setBounds(0,0,w,h);cipherMemo.doLayout();travel.setBounds(0,0,w,h);dialogue.setBounds(0,0,w,h);itemNotice.setBounds(Math.max(12,w-378),14,Math.min(360,w-24),100);gameMenu.setBounds(0,0,w,h);double ns=Math.max(.65,Math.min(w/1440.0,h/755.0));int margin=(int)Math.round(18*ns),nw=(int)Math.round(460*ns);notebook.setUiScale(ns);notebook.setBounds(w-nw-margin,margin,nw,Math.min((int)Math.round(660*ns),h-2*margin));}});
  layers.add(itemInstall,Integer.valueOf(450));
  layers.add(travel,Integer.valueOf(500));layers.add(cipherMemo,Integer.valueOf(350));layers.add(researchMemo,Integer.valueOf(350));
  layers.add(dialogue,Integer.valueOf(400));layers.add(itemNotice,Integer.valueOf(250));layers.add(gameMenu,Integer.valueOf(300));layers.add(scene,Integer.valueOf(0));layers.add(notebook,Integer.valueOf(100));add(layers);
  inventory.setItemDrag(new InventoryItemDrag.Target(){
   public boolean begin(JButton source,Point point){return beginItemDrag(source,point);}
   public void move(JButton source,Point point){if(itemInstall.active())itemInstall.move(SwingUtilities.convertPoint(source,point,layers));}
   public void drop(JButton source,Point point){dropItem(source,point);}
  });
  notebook.setLayout(new BorderLayout(0,16));notebook.setBorder(BorderFactory.createEmptyBorder(23,24,26,27));notebook.addMouseListener(new MouseAdapter(){});notebook.addMouseMotionListener(new MouseMotionAdapter(){});
  JPanel top=new JPanel(new BorderLayout(0,16));top.setOpaque(false);JPanel titleRow=new JPanel(new BorderLayout());titleRow.setOpaque(false);JLabel title=new JLabel(GameText.get("hud.001"));title.setFont(GameFonts.title(28));title.setForeground(NotebookStyle.INK);titleRow.add(title);JButton close=NotebookStyle.closeButton();close.setPreferredSize(new Dimension(38,38));close.setToolTipText(GameText.get("hud.010"));close.addActionListener(e->closeNotebook());titleRow.add(close,BorderLayout.EAST);top.add(titleRow,BorderLayout.NORTH);
  JPanel tabs=new JPanel(new GridLayout(1,2,4,0));tabs.setOpaque(false);tabs.add(recordTab);tabs.add(inventoryTab);top.add(tabs);notebook.add(top,BorderLayout.NORTH);recordTab.addActionListener(e->openNotebook("records"));inventoryTab.addActionListener(e->openNotebook("inventory"));
  pages.setOpaque(false);pages.add(NotebookStyle.scroll(missions),"records");pages.add(NotebookStyle.scroll(inventory),"inventory");notebook.add(pages);notebook.setVisible(false);
  getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"),"closeNotebook");getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"),"closeNotebook");getActionMap().put("closeNotebook",new AbstractAction(){public void actionPerformed(ActionEvent e){if(itemInstall.active()){cancelItemDrag();return;}if(dialogue.isVisible()||travel.isVisible())return;if(researchMemo.isVisible())closeResearchMemo();else if(cipherMemo.isVisible())closeCipherMemo();else if(gameMenu.isVisible())gameMenu.back();else if(notebook.isVisible())closeNotebook();else openGameMenu();}});
 }
 public void setItemInstaller(java.util.function.Supplier<java.util.function.BooleanSupplier> installer){itemInstaller=installer;}
 private void setDragBlocked(boolean blocked){
  boolean other=gameMenu.isVisible()||dialogue.isVisible()||travel.isVisible()||cipherMemo.isVisible()||researchMemo.isVisible();
  gameScene.setInputBlocked(blocked||other);noteButton.setEnabled(!blocked&&!other);helpControl.setEnabled(!blocked&&!other);menuControl.setEnabled(!blocked&&!other);
 }
 void cancelItemDrag(){boolean active=itemInstall.active();itemInstall.clear();if(active)setDragBlocked(false);}
 private boolean beginItemDrag(JButton source,Point point){
  if(!notebook.isVisible()||!selectedPage.equals("inventory")||notebook.isTurning()||gameMenu.isVisible()||dialogue.isVisible()||travel.isVisible()||cipherMemo.isVisible()||researchMemo.isVisible())return false;
  java.util.function.BooleanSupplier action=itemInstaller.get();if(action==null)return false;
  itemInstall.begin(notebook.getBounds(),SwingUtilities.convertPoint(source,point,layers),action);setDragBlocked(true);return true;
 }
 private void dropItem(JButton source,Point point){
  if(!itemInstall.active())return;
  java.util.function.BooleanSupplier action=itemInstall.release(SwingUtilities.convertPoint(source,point,layers));setDragBlocked(false);
  if(action!=null&&action.getAsBoolean()&&!dialogue.isVisible())itemInstall.showSuccess(notebook.getBounds());
 }
 public void setSaveSlots(java.util.function.Supplier<java.util.List<timeescape.system.SaveSlots.Summary>> slots,java.util.function.Predicate<timeescape.system.SaveSlots.Slot> save){gameMenu.setSaveSlots(slots,save,slot->false);}
 public void setSaveSlots(java.util.function.Supplier<java.util.List<timeescape.system.SaveSlots.Summary>> slots,java.util.function.Predicate<timeescape.system.SaveSlots.Slot> save,java.util.function.Predicate<timeescape.system.SaveSlots.Slot> load){gameMenu.setSaveSlots(slots,save,load);}
 public void setAsyncSaveSlots(java.util.function.Supplier<java.util.concurrent.CompletableFuture<java.util.List<timeescape.system.SaveSlots.Summary>>> slots,java.util.function.Function<timeescape.system.SaveSlots.Slot,java.util.concurrent.CompletableFuture<Boolean>> save,java.util.function.Function<timeescape.system.SaveSlots.Slot,java.util.concurrent.CompletableFuture<Boolean>> load){gameMenu.setAsyncSaveSlots(slots,save,load);}
 public void openResearchMemo(){if(travel.isVisible()||dialogue.isVisible())return;closeNotebook();gameScene.setInputBlocked(true);noteButton.setEnabled(false);helpControl.setEnabled(false);menuControl.setEnabled(false);researchMemo.open();revalidate();repaint();}
 public void closeResearchMemo(){researchMemo.setVisible(false);gameScene.setInputBlocked(false);noteButton.setEnabled(true);helpControl.setEnabled(true);menuControl.setEnabled(true);gameScene.requestFocusInWindow();repaint();}
 public void openCipherMemo(){cancelItemDrag();if(travel.isVisible()||dialogue.isVisible())return;gameScene.setInputBlocked(true);noteButton.setEnabled(false);helpControl.setEnabled(false);menuControl.setEnabled(false);cipherMemo.open();revalidate();repaint();}
 public void closeCipherMemo(){cipherMemo.setVisible(false);gameScene.setInputBlocked(false);noteButton.setEnabled(true);helpControl.setEnabled(true);menuControl.setEnabled(true);gameScene.requestFocusInWindow();repaint();}
 public void setTransitionSettings(java.util.function.BooleanSupplier get,java.util.function.Consumer<Boolean> set){gameMenu.setTransitionSettings(get,set);}
 public void openHelp(){if(dialogue.isVisible()||travel.isVisible())return;openGameMenu();gameMenu.showPage("help");}
 private JPanel locationField(String label,JLabel value){
  JPanel field=new JPanel();field.setOpaque(false);field.setLayout(new BoxLayout(field,BoxLayout.Y_AXIS));
  JLabel caption=new JLabel(label);caption.setFont(GameFonts.body(16));caption.setForeground(new Color(164,157,143));caption.setAlignmentX(LEFT_ALIGNMENT);
  value.setFont(GameFonts.button(22));value.setForeground(new Color(236,222,194));value.setAlignmentX(LEFT_ALIGNMENT);value.getAccessibleContext().setAccessibleName(label);
  field.add(caption);field.add(value);return field;
 }
 public void setLocation(String time,String place){timeValue.setText(time);placeValue.setText(place);location.setToolTipText(GameText.get("hud.011")+time+GameText.get("hud.012")+place);revalidate();repaint();}
 public void openGameMenu(){if(dialogue.isVisible()||travel.isVisible()||cipherMemo.isVisible()||researchMemo.isVisible())return;boolean wasVisible=gameMenu.isVisible();closeNotebook();gameScene.setInputBlocked(true);noteButton.setEnabled(false);helpControl.setEnabled(false);menuControl.setSelected(true);gameMenu.open();if(!wasVisible)sound.accept("ui_click");}
 public void closeGameMenu(){if(gameMenu.isBusy())return;boolean wasVisible=gameMenu.isVisible();gameMenu.release();gameScene.setInputBlocked(false);noteButton.setEnabled(true);helpControl.setEnabled(true);menuControl.setSelected(false);menuControl.requestFocusInWindow();if(wasVisible)sound.accept("file_select");}
 public void setLocationTitle(String text){String[] parts=text.split(" · ",2);setLocation(parts[0],parts.length>1?parts[1]:GameText.get("hud.005"));}
 public void openNotebook(String page){
  cancelItemDrag();
  if(gameMenu.isVisible()||dialogue.isVisible()||travel.isVisible()||cipherMemo.isVisible()||researchMemo.isVisible())return;
  boolean animate=notebook.isVisible()&&!selectedPage.equals(page);
  notebook.turnTo(()->{selectedPage=page;((CardLayout)pages.getLayout()).show(pages,page);recordTab.setSelected(page.equals("records"));inventoryTab.setSelected(page.equals("inventory"));},page.equals("records"),animate);
  notebook.setVisible(true);noteButton.setSelected(true);revalidate();repaint();recordTab.requestFocusInWindow();
 }
 public void closeNotebook(){cancelItemDrag();notebook.finishTurn();notebook.setVisible(false);noteButton.setSelected(false);noteButton.requestFocusInWindow();repaint();}
 public void showDialogue(java.util.List<String> pages){showDialogue(pages,()->{});}
 public void showOpeningTutorial(java.util.List<String> pages){showDialogue(pages,this::openHelp);}
 void showDialogue(java.util.List<String> pages,Runnable completed){
  if(gameMenu.isVisible())closeGameMenu();closeNotebook();
  gameScene.setInputBlocked(true);noteButton.setEnabled(false);helpControl.setEnabled(false);menuControl.setEnabled(false);
  dialogue.open(pages,()->{finishDialogue();completed.run();});revalidate();repaint();
 }
 private void finishDialogue(){
  gameScene.setInputBlocked(false);noteButton.setEnabled(true);helpControl.setEnabled(true);menuControl.setEnabled(true);gameScene.requestFocusInWindow();
 }
 public void dismissDialogue(){dialogue.dismiss();finishDialogue();}
 /** Routine results update the notebook without covering scene objects. */
 public void showMessage(String value){missions.setLastMessage(value);}
 /** Explicit investigations use dialogue; never replace an active story or transition. */
 public void showExplanation(String value){
  showMessage(value);
  if(value==null||value.isBlank()||dialogue.isVisible()||travel.isVisible()||gameMenu.isVisible()
      ||researchMemo.isVisible()||cipherMemo.isVisible()||itemInstall.active())return;
  showDialogue(ExplanationPages.split(value));
 }
 public boolean isTravelling(){return travel.isVisible();}
 public void startFirstTravel(Runnable completed){
  if(isTravelling())return;
  researchMemo.setVisible(false);closeNotebook();dismissDialogue();gameMenu.release();itemNotice.clear();
  gameScene.setInputBlocked(true);noteButton.setEnabled(false);helpControl.setEnabled(false);menuControl.setEnabled(false);
  travel.start(()->setLocation(GameText.get("hud.004"),GameText.get("hud.005")),()->{finishDialogue();completed.run();},()->{finishDialogue();showExplanation(GameText.get("hud.013"));});
 }
 public void cancelFirstTravel(){travel.cancel();finishDialogue();}
 public void removeNotify(){cancelItemDrag();researchMemo.setVisible(false);cipherMemo.setVisible(false);cancelFirstTravel();dismissDialogue();itemNotice.clear();gameMenu.release();gameScene.setInputBlocked(false);notebook.finishTurn();super.removeNotify();}
}
