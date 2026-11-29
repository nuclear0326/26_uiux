package timeescape.system;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** UTF-8 overrides and recovery, then an isolated process exercising real presentation consumers. */
public final class VerifyText172 {
 static int checks;
 static void ok(boolean v,String why){if(!v)throw new AssertionError(why);checks++;}
 static void write(Path dir,String content)throws Exception{Files.writeString(dir.resolve("messages.txt"),content,StandardCharsets.UTF_8);}
 static void probe(Path dir,String expected)throws Exception{
  var command=List.of(Path.of(System.getProperty("java.home"),"bin","java.exe").toString(),"-Djava.awt.headless=true","-Dfile.encoding=UTF-8","-Dstdout.encoding=UTF-8","-Dstderr.encoding=UTF-8","-Dtimeescape.textDir="+dir,"-cp",System.getProperty("java.class.path"),"timeescape.ui.TextOverrideProbe172",expected);
  Path log=dir.resolve("probe-"+expected+".log");Process p=new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
  if(!p.waitFor(30,TimeUnit.SECONDS)){p.destroyForcibly();throw new AssertionError("Probe timed out");}
  ok(p.exitValue()==0,"external UI/progress probe: "+Files.readString(log));
 }
 public static void main(String[] args)throws Exception{
  ok(java.awt.GraphicsEnvironment.isHeadless(),"headless only");
  var parsed=GameText.parse(new StringReader("\uFEFF# 주석\n[test]\n첫 줄\n\n둘째 줄\n\n[spaces]\n\\s앞뒤\\s\n[escape]\nA\\nB\\\\C\n"));
  ok(parsed.get("test").equals("첫 줄\n\n둘째 줄"),"UTF-8 BOM and real paragraphs");ok(parsed.get("spaces").equals(" 앞뒤 "),"edge whitespace preserved");ok(parsed.get("escape").equals("A\nB\\C"),"escapes preserved");
  for(String invalid:List.of("orphan", "[x]\na\n[x]\nb", "[not a key]\na", "[x]\n\\q", "# empty")){
   try{GameText.parse(new StringReader(invalid));throw new AssertionError("malformed accepted");}catch(IOException expected){checks++;}
  }
  Path dir=Files.createTempDirectory("text172-");var base=GameText.load(null);
  write(dir,"[item.DEVICE.name]\n변경된 장치\n[goal.001]\n\n[unknown.id]\n무시\n");var changed=GameText.load(dir);
  ok(changed.text("item.DEVICE.name").equals("변경된 장치"),"valid override applied");
  ok(changed.text("goal.001").equals(base.text("goal.001")),"empty entry falls back");
  ok(changed.text("item.USB.name").equals(base.text("item.USB.name")),"missing entry falls back");
  write(dir,"[item.DEVICE.name]\n중복 전 수정\n[item.DEVICE.name]\n중복\n");
  ok(GameText.load(dir).text("item.DEVICE.name").equals(base.text("item.DEVICE.name")),"malformed override atomic fallback");
  write(dir,"[item_use.archive]\n기록 {0}\n");ok(GameText.load(dir).text("item_use.archive","$1\\path {1}").equals("기록 $1\\path {1}"),"arguments substituted literally, no recursive expansion");
  write(dir,"[item_use.archive]\n잘못된 {1}\n");ok(GameText.load(dir).text("item_use.archive","자료").equals(base.text("item_use.archive","자료")),"changed placeholders fall back");
  write(dir,"[item_use.archive]\n자료 삭제\n");ok(GameText.load(dir).text("item_use.archive","자료").equals(base.text("item_use.archive","자료")),"missing placeholders fall back");
  Files.write(dir.resolve("messages.txt"),new byte[]{(byte)0xff,(byte)0xfe,0});ok(GameText.load(dir).text("item.DEVICE.name").equals(base.text("item.DEVICE.name")),"non UTF-8 fallback");
  String dialogue;try(var in=VerifyText172.class.getResourceAsStream("/assets/text/dialogue.txt")){dialogue=new String(in.readAllBytes(),StandardCharsets.UTF_8);}
  dialogue=dialogue.replace("\r\n","\n");
  String original=DialogueCatalog.parse(new StringReader(dialogue)).scene("intro.start").getFirst();
  for(String marker:List.of("수정A","수정B")){
   write(dir,"[item.DEVICE.name]\n"+marker+" 장치\n[item.DEVICE.description.01]\n"+marker+" 아이템 설명\n[catalog.step.PZ010.prompt]\n"+marker+" 작업대 목표\n[goal.001]\n"+marker+" 완료 기록\n");
   Files.writeString(dir.resolve("dialogue.txt"),dialogue.replace(original,marker+" 시작 대사"));probe(dir,marker);
  }
  // Invalid dialogue uses bundled story, not a half-loaded set of scenes.
  Files.writeString(dir.resolve("dialogue.txt"),"[intro.start]\n누락된 장면\n");probe(dir,"fallback");
  System.out.println("PASS "+checks+" text overrides, formatting, fallback, restart, UI consumers and saved progress checks; no game/audio device launched.");
 }
}
