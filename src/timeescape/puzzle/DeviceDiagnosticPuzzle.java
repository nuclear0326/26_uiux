package timeescape.puzzle;

/** Local diagnostic measurements. Both physical axes use the same pixels-per-unit scale. */
public final class DeviceDiagnosticPuzzle {
    public static final int PIXELS_PER_UNIT=8;
    private static final int[] INITIAL={656,446,540},TARGET={624,494,495};
    private final int[] positions=INITIAL.clone();
    private final boolean[] aligned=new boolean[3];
    private static void axis(int i){if(i<0||i>=3)throw new IllegalArgumentException("axis");}
    public static int target(int i){axis(i);return TARGET[i];}
    public int position(int i){axis(i);return positions[i];}
    public boolean aligned(int i){axis(i);return aligned[i];}
    public boolean moveTo(int i,int x){axis(i);if(aligned[i])return false;positions[i]=Math.max(TARGET[i]-75,Math.min(TARGET[i]+75,x));return true;}
    public boolean release(int i){axis(i);if(Math.abs(positions[i]-TARGET[i])>3)return false;positions[i]=TARGET[i];aligned[i]=true;return true;}
    public double value(int i){axis(i);return i==0?46+(positions[0]-656)/(double)PIXELS_PER_UNIT:i==1?62+(positions[1]-446)/(double)PIXELS_PER_UNIT:3.4+(positions[2]-495)/150.0;}
    public double correction(int i){return value(i)-new double[]{46,62,3.7}[i];}
    public boolean solved(){return aligned[0]&&aligned[1]&&aligned[2];}
    public void reset(){System.arraycopy(INITIAL,0,positions,0,3);java.util.Arrays.fill(aligned,false);}
}
