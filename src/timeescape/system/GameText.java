package timeescape.system;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** UTF-8 presentation text, loaded once per process. Progress identifiers stay in code. */
public final class GameText {
    private static final Pattern KEY=Pattern.compile("[A-Za-z0-9_.-]+");
    private static final Pattern ARG=Pattern.compile("\\{(\\d+)\\}");
    private final Map<String,String> values;
    private GameText(Map<String,String> values){this.values=Map.copyOf(values);}
    private static final class Holder {static final GameText VALUE=load(TextFiles.externalDirectory());}
    public static String get(String key,Object...args){return Holder.VALUE.text(key,args);}
    String text(String key,Object...args){
        String value=values.get(key);
        if(value==null)throw new IllegalArgumentException("Unknown text key: "+key);
        if(value.indexOf('{')<0)return value;
        Matcher matcher=ARG.matcher(value);StringBuffer result=new StringBuffer();
        while(matcher.find()) {
            int index=Integer.parseInt(matcher.group(1));
            if(index>=args.length)throw new IllegalArgumentException("Missing text argument: "+key+" "+index);
            matcher.appendReplacement(result,Matcher.quoteReplacement(String.valueOf(args[index])));
        }
        matcher.appendTail(result);return result.toString();
    }
    static Map<String,String> parse(Reader source)throws IOException {
        BufferedReader reader=new BufferedReader(source);Map<String,String> result=new LinkedHashMap<>();
        String key=null,line;List<String> body=new ArrayList<>();int number=0;
        while((line=reader.readLine())!=null) {
            if(++number==1&&line.startsWith("\uFEFF"))line=line.substring(1);
            String trimmed=line.trim();
            if(trimmed.startsWith("#"))continue;
            if(trimmed.startsWith("[")) {
                if(!trimmed.endsWith("]")||!KEY.matcher(trimmed.substring(1,trimmed.length()-1)).matches())
                    throw new IOException("Invalid text heading at line "+number);
                if(key!=null)store(result,key,body);
                key=trimmed.substring(1,trimmed.length()-1);body.clear();
                if(result.containsKey(key))throw new IOException("Duplicate text key: "+key);
            } else if(key!=null)body.add(line);
            else if(!trimmed.isEmpty())throw new IOException("Missing text heading at line "+number);
        }
        if(key!=null)store(result,key,body);
        if(result.isEmpty())throw new IOException("Empty text catalog");
        return result;
    }
    private static void store(Map<String,String> result,String key,List<String> lines)throws IOException {
        int from=0,to=lines.size();
        while(from<to&&lines.get(from).isBlank())from++;
        while(to>from&&lines.get(to-1).isBlank())to--;
        String raw=String.join("\n",lines.subList(from,to));StringBuilder value=new StringBuilder();
        for(int i=0;i<raw.length();i++) {
            char c=raw.charAt(i);
            if(c!='\\'){value.append(c);continue;}
            if(++i>=raw.length())throw new IOException("Unfinished escape: "+key);
            value.append(switch(raw.charAt(i)) {
                case 'n' -> '\n';case 'r' -> '\r';case 't' -> '\t';case 's' -> ' ';case '\\' -> '\\';
                default -> throw new IOException("Unknown escape: "+key);
            });
        }
        result.put(key,value.toString());
    }
    private static Set<String> arguments(String value){
        Set<String> result=new HashSet<>();Matcher m=ARG.matcher(value);while(m.find())result.add(m.group(1));return result;
    }
    static GameText load(Path directory) {
        Map<String,String> defaults;
        try(InputStream in=GameText.class.getResourceAsStream("/assets/text/messages.txt")) {
            if(in==null)throw new IOException("Missing bundled text catalog");
            defaults=parse(new InputStreamReader(in,StandardCharsets.UTF_8));
            for(var e:defaults.entrySet())if(e.getValue().isBlank())throw new IOException("Empty bundled key: "+e.getKey());
        } catch(IOException ex){throw new IllegalStateException("Cannot load bundled text",ex);}
        Map<String,String> merged=new LinkedHashMap<>(defaults);
        if(directory!=null&&Files.isRegularFile(directory.resolve("messages.txt"))) {
            try(Reader reader=Files.newBufferedReader(directory.resolve("messages.txt"),StandardCharsets.UTF_8)) {
                for(var e:parse(reader).entrySet()) {
                    String fallback=defaults.get(e.getKey());
                    if(fallback==null||e.getValue().isBlank()||!arguments(fallback).equals(arguments(e.getValue()))) {
                        System.err.println("Ignored invalid text override: "+e.getKey());continue;
                    }
                    merged.put(e.getKey(),e.getValue());
                }
            } catch(IOException|IllegalArgumentException ex){
                // Parsing is completed before applying any entry, so malformed files are atomic.
                System.err.println("Invalid external text, using bundled text: "+ex.getMessage());
                merged.clear();merged.putAll(defaults);
            }
        }
        return new GameText(merged);
    }
}
