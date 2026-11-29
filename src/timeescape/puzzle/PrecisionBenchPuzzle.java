package timeescape.puzzle;
import java.util.Arrays;

/** Local repair state. Rewards and persistence remain in the common runner. */
public final class PrecisionBenchPuzzle {
    public static final int JOINTS=3, PACKINGS=5;
    public static final double HOLD_SECONDS=1.2;
    private static final int[] REQUIRED={1,3,4};
    private final int[] fitted=new int[JOINTS];
    private int discovered, selected=-1;
    private double elapsed, inlet, pressure;
    private boolean testing, verified;
    public PrecisionBenchPuzzle(){reset();}
    public void pump(){
        if(selected>=0)return;
        inlet=2.4;pressure=2.4;elapsed=0;testing=true;verified=false;
        for(int i=0;i<JOINTS;i++)if(!sealed(i))discovered|=1<<i;
    }
    /** Elapsed seconds, independent of paint frequency. */
    public void advance(double seconds){
        if(!Double.isFinite(seconds)||seconds<0)throw new IllegalArgumentException("seconds");
        if(!testing)return;
        elapsed+=seconds;inlet=Math.max(0,2.4*(1-elapsed/.35));
        pressure=allSealed()?Math.max(2.1,2.4-elapsed):Math.max(0,2.4*(1-elapsed/HOLD_SECONDS));
        if(elapsed>=HOLD_SECONDS){testing=false;verified=allSealed();}
    }
    public boolean inspect(int joint){
        checkJoint(joint);if(!discovered(joint))return false;
        selected=joint;vent();return true;
    }
    public void closeInspection(){selected=-1;}
    public boolean install(int packing){
        if(packing<0||packing>=PACKINGS)throw new IllegalArgumentException("packing");
        if(selected<0||!packingAvailable(packing))return false;
        fitted[selected]=packing;vent();return true;
    }
    public int remove(){
        if(selected<0)return -1;
        int old=fitted[selected];fitted[selected]=-1;vent();return old;
    }
    public boolean packingAvailable(int packing){
        if(packing<0||packing>=PACKINGS)return false;
        for(int value:fitted)if(value==packing)return false;
        return true;
    }
    public int fitted(int joint){checkJoint(joint);return fitted[joint];}
    public boolean sealed(int joint){checkJoint(joint);return fitted[joint]==REQUIRED[joint];}
    public boolean discovered(int joint){checkJoint(joint);return (discovered&(1<<joint))!=0;}
    public int sealedCount(){int n=0;for(int i=0;i<JOINTS;i++)if(sealed(i))n++;return n;}
    public boolean allSealed(){return sealedCount()==JOINTS;}
    public boolean ready(){return selected<0&&verified&&allSealed();}
    public boolean testing(){return testing;}
    public double inlet(){return inlet;}
    public double pressure(){return pressure;}
    public int selected(){return selected;}
    private void vent(){inlet=pressure=elapsed=0;testing=false;verified=false;}
    private static void checkJoint(int joint){if(joint<0||joint>=JOINTS)throw new IllegalArgumentException("joint");}
    public void reset(){Arrays.fill(fitted,-1);discovered=0;selected=-1;vent();}
}
