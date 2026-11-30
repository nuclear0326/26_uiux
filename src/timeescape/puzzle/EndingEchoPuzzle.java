package timeescape.puzzle;

/** Wave controls only. The existing runner owns progress, rewards and saves. */
public final class EndingEchoPuzzle {
    public static final double FREQUENCY_TARGET=.72, PHASE_TARGET=.46, MATCH_TOLERANCE=.015;
    private final double[] values={.22,.80};
    private boolean frozen,cancelled;
    private static double clamp(double n){return Math.max(0,Math.min(1,n));}
    private static double target(int index){return switch(index){case 0->FREQUENCY_TARGET;case 1->PHASE_TARGET;default->throw new IllegalArgumentException("Control");};}
    public double control(int index){target(index);return values[index];}
    public void setControl(int index,double value){
        target(index);
        if(cancelled||frozen||!Double.isFinite(value))return;
        // Apply coupling exactly once to the actual, bounded user movement.
        double delta=clamp(value)-values[index];
        values[index]+=delta;
        values[1-index]=clamp(values[1-index]+delta*(index==0?-.40:.55));
    }
    public boolean matched(int index){return Math.abs(control(index)-target(index))<=MATCH_TOLERANCE+1e-12;}
    public boolean aligned(){return matched(0)&&matched(1);}
    public double instability(){return .5*clamp(Math.abs(values[0]-FREQUENCY_TARGET)/.50)+.5*clamp(Math.abs(values[1]-PHASE_TARGET)/.34);}
    /** Both controls contribute: matching just one cannot reveal a sharp future. */
    public double clarity(){
        double frequency=1-clamp(Math.abs(values[0]-FREQUENCY_TARGET)/.50);
        double phase=1-clamp(Math.abs(values[1]-PHASE_TARGET)/.34);
        double together=frequency*phase;
        return together*together*(3-2*together);
    }
    public double weight(int layer){
        if(layer<0||layer>2)throw new IllegalArgumentException("Era layer");
        double future=.12+.88*clarity();
        return layer==2?future:(1-future)/2;
    }
    public double[] offset(int layer,double seconds){
        weight(layer);double amp=32*Math.pow(instability(),.8);
        return new double[]{Math.sin(seconds*new double[]{1.7,-2.1,1.3}[layer]+layer*.7)*amp,Math.sin(seconds*1.1+layer)*amp*.22};
    }
    public double wave(int layer,double x,double seconds){
        weight(layer);double f=(values[0]-FREQUENCY_TARGET)/.50,p=(values[1]-PHASE_TARGET)/.34;
        double cycles=2.4+new double[]{.75,-.80,0}[layer]*f,shift=new double[]{.30,-.26,0}[layer]*p;
        return Math.sin(2*Math.PI*(x*cycles+shift-seconds*.12));
    }
    public boolean freeze(){if(cancelled||frozen||!aligned())return false;values[0]=FREQUENCY_TARGET;values[1]=PHASE_TARGET;frozen=true;return true;}
    public boolean skip(){if(cancelled||frozen)return false;values[0]=FREQUENCY_TARGET;values[1]=PHASE_TARGET;return freeze();}
    public boolean frozen(){return frozen;}
    public void cancel(){cancelled=true;}
}
