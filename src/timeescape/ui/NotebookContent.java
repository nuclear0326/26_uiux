package timeescape.ui;

import java.awt.Component;
import java.util.*;
import java.util.function.Supplier;
import javax.swing.*;

/** EDT-only reconciliation of notebook rows. Descriptors contain displayed values, not mutable state. */
final class NotebookContent {
    private record Entry(Object value, Component component) {}
    private final JPanel owner;
    private final Map<String,Entry> entries=new HashMap<>();
    private final Set<String> used=new HashSet<>();
    private final java.util.List<Component> desired=new ArrayList<>();

    NotebookContent(JPanel owner){this.owner=owner;}
    void begin(){used.clear();desired.clear();}
    <T extends Component> T reuse(String key,Object value,Supplier<T> create){
        used.add(key);
        Entry entry=entries.get(key);
        if(entry==null||!Objects.equals(entry.value(),value)){
            entry=new Entry(value,create.get());entries.put(key,entry);
        }
        // Each call site owns a stable key and component type.
        @SuppressWarnings("unchecked") T result=(T)entry.component();
        return result;
    }
    void add(Component child){desired.add(child);}
    void addFirst(Component child){desired.add(0,child);}
    int size(){return desired.size();}
    void finish(){
        entries.keySet().retainAll(used);
        if(Arrays.equals(owner.getComponents(),desired.toArray(Component[]::new)))return;
        Set<Component> retained=Collections.newSetFromMap(new IdentityHashMap<>());
        retained.addAll(desired);
        for(Component child:owner.getComponents())if(!retained.contains(child))owner.remove(child);
        for(int i=0;i<desired.size();i++){
            Component child=desired.get(i);
            if(child instanceof JComponent component)component.setAlignmentX(Component.LEFT_ALIGNMENT);
            if(child.getParent()!=owner)owner.add(child,i);
            else if(owner.getComponentZOrder(child)!=i)owner.setComponentZOrder(child,i);
        }
        NotebookScale.apply(owner,NotebookScale.of(owner));
        owner.revalidate();owner.repaint();
    }
}
