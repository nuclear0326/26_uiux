package timeescape.ui;

import java.awt.*;
import java.nio.file.*;
import java.util.List;
import javax.swing.*;
import timeescape.core.GameState;
import timeescape.system.DialogueCatalog;

/** Real HUD panels offscreen; no native windows or real audio device. */
public final class VerifyCopy171 {
    static int checks;
    static void ok(boolean v,String why){if(!v)throw new AssertionError(why);checks++;}
    public static void main(String[] args)throws Exception {
        ok(GraphicsEnvironment.isHeadless(),"headless only");
        String reference="연구 기록일지: "+ClockResearch.ARCHIVE;
        List<String> pages=ExplanationPages.split(reference);
        ok(pages.size()>1,"long reference paginated");
        ok(pages.stream().allMatch(p->!p.isBlank()&&p.length()<=ExplanationPages.LIMIT),"bounded readable pages");
        ok(String.join("",pages).replaceAll("\\s", "").equals(reference.replaceAll("\\s", "")),"every reference character preserved");
        ok(ExplanationPages.split("   ").isEmpty(),"empty explanations ignored");
        ok(String.join("",ExplanationPages.split("금".repeat(99)+"🕒"+"금".repeat(101))).equals("금".repeat(99)+"🕒"+"금".repeat(101)),"long tokens and Unicode preserved");
        Path out=timeescape.testutil.ArtifactPaths.output("v171-preview");Files.createDirectories(out);
        SwingUtilities.invokeAndWait(()->{try {
            GameFonts.installDefaults();GameState s=GameState.newGame();s.takePrototype();s.usePrototype();
            for(String id:List.of("PZ004","ACT_GET_CIPHER","PZ006","PZ001"))s.complete(id);
            s.collect("USB");s.complete("PZ007");s.complete("PZ021");
            for(String id:List.of("CASE","CELL","MODULE"))s.collect(id);s.complete("PZ010");
            var before=s.snapshot();
            MissionPanel records=new MissionPanel();records.refresh(s);
            InventoryPanel inventory=new InventoryPanel(id->{});inventory.refresh(s,false);
            GameScenePanel scene=new GameScenePanel(id->{});scene.setEra(s.era());scene.restorePowered(true);scene.setProgressHints(s);
            GameHud hud=new GameHud(scene,records,inventory,()->{},()->{},()->{},sound->{});
            try {
                ok(java.util.Arrays.stream(GameHud.class.getDeclaredFields()).noneMatch(f->f.getName().equals("toast")||f.getName().equals("toastTimer")),"old lower-left view and timer absent");
                String result="모듈 응급 수리를 마쳤습니다. 손목 장치로 과거 이동을 시도할 수 있습니다.";
                hud.showMessage(result);records.refresh(s);
                ok(records.latestRecord().equals(result)&&!hud.dialogue.isVisible(),"routine results only update research record");
                hud.openNotebook("records");VerifyDialogue.render(hud,1440,900,out.resolve("01-record.png"));
                hud.showExplanation(reference);hud.dialogue.revealAll();
                ok(hud.dialogue.currentText().equals(pages.getFirst())&&!hud.notebook.isVisible()&&!hud.noteButton.isEnabled(),"reference opens dialogue and disables conflicting controls");
                VerifyDialogue.render(hud,1440,900,out.resolve("02-reference-dialogue.png"));
                for(String page:pages){ok(hud.dialogue.currentText().equals(page),"reference page order");hud.dialogue.revealAll();hud.dialogue.advance();}
                ok(!hud.dialogue.isVisible()&&hud.noteButton.isEnabled(),"reference finish restores controls");
                hud.showDialogue(DialogueCatalog.standard().scene("intro.start"));String story=hud.dialogue.currentText();
                hud.showExplanation("나중에 도착한 안내");ok(hud.dialogue.currentText().equals(story),"an explanation cannot replace active story");
                hud.showMessage(result);ok(hud.dialogue.currentText().equals(story),"routine records do not replace active story");hud.dismissDialogue();
                hud.openGameMenu();hud.showExplanation(result);ok(!hud.dialogue.isVisible()&&hud.gameMenu.isVisible(),"no explanation over menu");hud.closeGameMenu();
                hud.openResearchMemo();hud.showExplanation(result);ok(!hud.dialogue.isVisible()&&hud.researchMemo.isVisible(),"no explanation over evidence");hud.closeResearchMemo();
                records.setLastMessage(reference);records.refresh(s);hud.openNotebook("records");
                for(int[] wh:new int[][]{{1020,650},{1440,900},{2560,1440}}){
                    VerifyDialogue.render(hud,wh[0],wh[1],out.resolve("03-long-record-"+wh[0]+".png"));
                    for(Component c:records.getComponents())if(c instanceof JTextArea t&&t.getText().equals(reference)){
                        ok(t.modelToView2D(t.getDocument().getLength()).getMaxY()<=t.getHeight()+2,"long record not clipped at "+wh[0]);
                        ok(t.getWidth()<=((JViewport)records.getParent()).getWidth(),"record wraps within viewport width at "+wh[0]);
                    }
                    hud.closeNotebook();hud.showExplanation(reference);hud.dialogue.revealAll();
                    VerifyDialogue.render(hud,wh[0],wh[1],out.resolve("04-dialogue-"+wh[0]+".png"));
                    ok(hud.dialogue.getWidth()==hud.layers.getWidth()&&hud.dialogue.getHeight()==hud.layers.getHeight(),"dialogue fits viewport");hud.dismissDialogue();hud.openNotebook("records");
                }
                ok(before.equals(s.snapshot()),"presentation does not mutate saved progress, items or one-shot flags");
            } finally {hud.removeNotify();scene.removeNotify();}
        }catch(Exception e){throw new RuntimeException(e);}});
        // The established handler regression covers saves, item consumption and gated progression.
        try(var h=new VerifyInteractions97.Host()) {
            var scene=new SceneInteractionHandler(h);var items=new ItemUseHandler(h);
            scene.interact("CASE");items.use("DEVICE");h.intro.run();h.arrival.run();
            int saves=h.saves;var state=h.current.snapshot();scene.interact("PRESENT_PC");
            ok(h.events.getLast().contains("배전함")&&h.saves==saves&&h.current.snapshot().equals(state),"unpowered investigation explains without reward/save");
        }
        System.out.println("PASS "+checks+" copy routing, pagination, record layout and unchanged progress checks; no game launched.");
    }
}
