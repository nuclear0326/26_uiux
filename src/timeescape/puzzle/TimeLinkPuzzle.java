package timeescape.puzzle;
import java.util.Arrays;
/** Six unique addresses assigned by relational constraints, not slot-specific answers. */
public final class TimeLinkPuzzle {
 private final int[] slots=new int[6];
 public int at(int slot){return slots[slot];}
 public int slotOf(int chip){for(int i=0;i<6;i++)if(slots[i]==chip)return i;return -1;}
 public int count(){return (int)Arrays.stream(slots).filter(n->n!=0).count();}
 public void place(int chip,int target){
  if(chip<1||chip>6||target< -1||target>5)throw new IllegalArgumentException();
  int source=slotOf(chip);if(source==target)return;
  int displaced=target<0?0:slots[target];if(source>=0)slots[source]=displaced;
  if(target>=0)slots[target]=chip;
 }
 public boolean correct(){return count()==6&&slots[0]<slots[1]&&slots[2]<slots[3]&&slots[4]<slots[5]&&slots[2]==1&&slots[3]==slots[0]+1&&slots[4]==slots[3]+1&&slots[5]==slots[1]+1;}
 public void reset(){Arrays.fill(slots,0);}
}
