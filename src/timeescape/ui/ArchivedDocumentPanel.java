package timeescape.ui;
import timeescape.system.GameText;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

/** Notebook-local reference page. Never invokes puzzle or reward handlers. */
final class ArchivedDocumentPanel extends JPanel {
 final JButton back=NotebookStyle.button(GameText.get("archive_view.001"),false);
 ArchivedDocumentPanel(String id,String title,Runnable close){
  super(new BorderLayout(0,14));setOpaque(false);setAlignmentX(LEFT_ALIGNMENT);setName("archived-document");
  JPanel top=new JPanel(new BorderLayout(0,14));top.setOpaque(false);
  JPanel toolbar=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));toolbar.setOpaque(false);back.setName("archive-document-back");back.addActionListener(e->close.run());toolbar.add(back);top.add(toolbar,BorderLayout.NORTH);
  JLabel heading=new JLabel(title);heading.setFont(GameFonts.title(22));heading.setForeground(NotebookStyle.INK);top.add(heading,BorderLayout.CENTER);
  JLabel label=new JLabel(GameText.get("archive_view.002"));label.setFont(GameFonts.body(14));label.setForeground(new Color(111,88,56));top.add(label,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);
  JPanel content=new JPanel(new BorderLayout(0,16));content.setOpaque(false);
  BufferedImage image=id.equals("CIPHER_TABLE")?CipherMemoOverlay.image():id.equals("CORE_BLUEPRINT")?CoreBlueprintDrawing.image():null;
  if(image!=null){JComponent drawing=new JComponent(){protected void paintComponent(Graphics raw){Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);double scale=Math.min(getWidth()/(double)image.getWidth(),getHeight()/(double)image.getHeight());int w=(int)(image.getWidth()*scale),h=(int)(image.getHeight()*scale);g.drawImage(image,(getWidth()-w)/2,0,w,h,null);g.dispose();}};drawing.setPreferredSize(new Dimension(310,310));drawing.setName("archived-document-image");content.add(drawing,BorderLayout.NORTH);}
  JTextArea copy=NotebookStyle.text(ArchivedResearch.content(id),16);NotebookWordWrap.apply(copy);copy.setName("archived-document-copy");content.add(copy,BorderLayout.CENTER);add(content);
  int height=image==null?580:680;setPreferredSize(new Dimension(310,height));setMinimumSize(new Dimension(0,height));setMaximumSize(new Dimension(Integer.MAX_VALUE,height));
 }
}
