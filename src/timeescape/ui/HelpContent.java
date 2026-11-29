package timeescape.ui;
import timeescape.system.GameText;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/** Text-only help content within the same modal shell as the game menu. */
final class HelpContent extends JPanel {
    private static final String[][] ROWS = {
        {GameText.get("help.001"),GameText.get("help.002")},
        {GameText.get("help.003"),GameText.get("help.004")},
        {GameText.get("help.005"),GameText.get("help.006")},
        {GameText.get("help.007"),GameText.get("help.008")},
        {"Esc",GameText.get("help.009")}
    };
    private static final String[] GUIDE = {
        GameText.get("help.010"),
        GameText.get("help.011")
    };
    final List<Rectangle> guideLines = new ArrayList<>();
    int contentBottom;
    private double uiScale=1;
    void setUiScale(double scale){uiScale=scale;}
    HelpContent(){setOpaque(false);getAccessibleContext().setAccessibleName(GameText.get("help.012"));
        getAccessibleContext().setAccessibleDescription(java.util.Arrays.deepToString(ROWS)+String.join(" ",GUIDE));}
    private List<String> wrap(FontMetrics fm,String value,int width){
        List<String> lines=new ArrayList<>();String line="";
        for(String word:value.split(" ")){
            String next=line.isEmpty()?word:line+" "+word;
            if(!line.isEmpty()&&fm.stringWidth(next)>width){lines.add(line);line="";}
            if(fm.stringWidth(word)<=width){line=line.isEmpty()?word:line+" "+word;continue;}
            for(char c:word.toCharArray()){
                if(!line.isEmpty()&&fm.stringWidth(line+c)>width){lines.add(line);line="";}
                line+=c;
            }
        }
        if(!line.isEmpty())lines.add(line);return lines;
    }
    @Override protected void paintComponent(Graphics raw){
        Graphics2D g=(Graphics2D)raw.create();LabTheme.quality(g);g.scale(uiScale,uiScale);
        int width=(int)Math.round(getWidth()/uiScale),height=(int)Math.round(getHeight()/uiScale);
        Color bright=new Color(239,227,203),muted=new Color(188,184,173);
        boolean compact=height<360;
        int row=compact?40:46,desc=width<400?142:158;
        for(int i=0;i<ROWS.length;i++){
            int y=22+i*row;g.setFont(GameFonts.button(17));g.setColor(bright);g.drawString(ROWS[i][0],0,y);
            g.setFont(GameFonts.body(compact?14:16));g.setColor(muted);
            for(String line:wrap(g.getFontMetrics(),ROWS[i][1],width-desc)){g.drawString(line,desc,y);y+=19;}
        }
        int separator=row*5+12;
        g.setColor(new Color(151,151,145,90));g.drawLine(0,separator,width,separator);
        g.setFont(GameFonts.button(17));g.setColor(bright);g.drawString(GameText.get("help.013"),0,separator+29);
        g.setFont(GameFonts.body(compact?14:16));g.setColor(muted);FontMetrics fm=g.getFontMetrics();int y=separator+(compact?50:59);
        guideLines.clear();
        for(String paragraph:GUIDE){
            for(String line:wrap(fm,paragraph,width)){
                int lineWidth=fm.stringWidth(line),x=(width-lineWidth)/2;
                g.drawString(line,x,y);guideLines.add(new Rectangle((int)Math.round(x*uiScale),(int)Math.round((y-fm.getAscent())*uiScale),(int)Math.round(lineWidth*uiScale),(int)Math.round(fm.getHeight()*uiScale)));
                y+=compact?18:21;
            }
            y+=compact?4:6;
        }
        contentBottom=(int)Math.round((y-6)*uiScale);g.dispose();
    }
}
