package timeescape.puzzle;

import java.util.Arrays;

/** Five independent pins. Leaving the panel discards partial alignment. */
public final class ArchiveLockPuzzle {
    public static final int COUNT=5;
    public static final double TARGET=225, TOLERANCE=7, MIN=160, MAX=320;
    // Equal-length bodies with a different fixed gate offset on each pin.
    public static final int BODY_HEIGHT=180;
    private static final int[] GATE_OFFSETS={44,128,72,108,92};
    private static final double[] INITIAL={189,273,217,253,237};
    public static int gateOffset(int pin){return GATE_OFFSETS[pin];}
    public double bodyTop(int pin){return position(pin)-GATE_OFFSETS[pin];}
    public double bodyBottom(int pin){return bodyTop(pin)+BODY_HEIGHT;}
    private final double[] positions=INITIAL.clone();
    private final boolean[] fixed=new boolean[COUNT];
    public double position(int pin){return positions[pin];}
    public boolean fixed(int pin){return fixed[pin];}
    public boolean adjust(int pin,double position){
        if(pin<0||pin>=COUNT||fixed[pin]||!Double.isFinite(position))return false;
        // Keep the whole body inside its rail while retaining the shared gate target.
        double min=Math.max(MIN,78+gateOffset(pin)),max=Math.min(MAX,383-BODY_HEIGHT+gateOffset(pin));
        positions[pin]=Math.max(min,Math.min(max,position));return true;
    }
    public boolean release(int pin){
        if(pin<0||pin>=COUNT||fixed[pin])return false;
        if(Math.abs(positions[pin]-TARGET)<=TOLERANCE){positions[pin]=TARGET;fixed[pin]=true;return true;}
        positions[pin]=INITIAL[pin];return false;
    }
    public void cancelDrag(int pin){if(pin>=0&&pin<COUNT&&!fixed[pin])positions[pin]=INITIAL[pin];}
    public int fixedCount(){int n=0;for(boolean value:fixed)if(value)n++;return n;}
    public boolean allFixed(){return fixedCount()==COUNT;}
    public void reset(){System.arraycopy(INITIAL,0,positions,0,COUNT);Arrays.fill(fixed,false);}
}
