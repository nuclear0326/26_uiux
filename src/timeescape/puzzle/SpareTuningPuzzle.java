package timeescape.puzzle;

/** Two precision dimensions; confirmation is separate from moving the controls. */
public final class SpareTuningPuzzle {
    private final int[] value={20,36};
    public int value(int axis){return value[axis];}
    public int target(int axis){return axis==0?42:68;}
    public void set(int axis,int next){if(axis<0||axis>1)throw new IllegalArgumentException("axis");value[axis]=Math.max(0,Math.min(100,next));}
    public boolean aligned(int axis){return Math.abs(value(axis)-target(axis))<=2;}
    public boolean solved(){return aligned(0)&&aligned(1);}
    public void reset(){value[0]=20;value[1]=36;}
}
