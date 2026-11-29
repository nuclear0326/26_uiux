package timeescape.system;
/** Approved original-audio-driven fluorescent curve, precomputed at 10ms intervals. */
public final class PowerRestoration {
    public static final double DURATION = 4.0;
    private static final double[] LEVELS = load();
    private PowerRestoration() {}
    private static double[] load(){
        try(var in=PowerRestoration.class.getResourceAsStream("/assets/audio/power_restore_curve.txt")){
            if(in==null)throw new IllegalStateException("Missing power restoration curve");
            var reader=new java.io.BufferedReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8));
            double[] levels=reader.lines().mapToDouble(Double::parseDouble).toArray();
            if(levels.length<401||levels[0]!=0||levels[400]!=1)throw new IllegalStateException("Invalid power restoration endpoints");
            for(double level:levels)if(!Double.isFinite(level)||level<0||level>1)throw new IllegalStateException("Invalid light level");
            return levels;
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot read power restoration curve",e);}
    }
    public static float level(double seconds) {
        if(seconds<=0)return 0;
        if(seconds>=DURATION)return 1;
        double pos=seconds*100;int i=(int)pos;
        return (float)(LEVELS[i]+(LEVELS[i+1]-LEVELS[i])*(pos-i));
    }
}
