package timeescape.system;

/** Stateful PCM synthesizer. Pure arithmetic: never opens an audio device. */
public final class FrequencySyncSound {
    public static final int RATE=44100;
    public static final double END1_DELAY=.12;
    private final double[][] end1;
    private long sample,completedAt=-1;
    private double frequency=.22,phase=.80,carrier,variable,pulse,noiseLow,noiseHigh,gain;
    private long random=20261129;
    public FrequencySyncSound(double[][] end1){this.end1=end1;}
    public void complete(){if(completedAt<0)completedAt=sample;}
    public boolean finished(){return completedAt>=0&&(sample-completedAt)/(double)RATE>=END1_DELAY+end1.length/(double)RATE+.05;}
    private static double clamp(double x){return Math.max(0,Math.min(1,x));}
    private static double smooth(double x){x=clamp(x);return x*x*(3-2*x);}
    private static double turn(double a){return a%(2*Math.PI);}
    /** Smooth control updates and volume changes rather than restarting waveforms. */
    public void render(byte[] output,int frames,double targetFrequency,double targetPhase,double volume){
        if(!Double.isFinite(targetFrequency)||!Double.isFinite(targetPhase)||!Double.isFinite(volume))throw new IllegalArgumentException("Finite controls required");
        for(int i=0;i<frames;i++,sample++){
            frequency+=(clamp(targetFrequency)-frequency)*.003;
            phase+=(clamp(targetPhase)-phase)*.003;
            gain+=(clamp(volume)-gain)*.004;
            double fe=Math.max(-1,Math.min(1,(frequency-.72)/.50));
            double pe=Math.max(-1,Math.min(1,(phase-.46)/.34));
            double error=(Math.abs(fe)+Math.abs(pe))/2;
            carrier=turn(carrier+2*Math.PI*196/RATE);
            variable=turn(variable+2*Math.PI*(196+24*fe)/RATE);
            pulse=turn(pulse+2*Math.PI*(.5+8*Math.abs(pe))/RATE);
            double amplitude=1-.27*Math.abs(pe)*(1-Math.cos(pulse));
            double tone=(.040*Math.sin(carrier)+.040*Math.sin(variable)+.009*Math.sin(2*carrier)+.007*Math.sin(2*variable))*amplitude;
            random^=random<<13;random^=random>>>7;random^=random<<17;
            double white=((random>>>11)*0x1.0p-53)*2-1;
            noiseLow+=(white-noiseLow)*.16;noiseHigh+=(noiseLow-noiseHigh)*.022;
            double noise=(noiseLow-noiseHigh)*.018*error*(.8+.2*Math.sin(pulse*.37));
            double u=completedAt<0?-1:(sample-completedAt)/(double)RATE;
            double envelope=smooth(sample/(RATE*.3))*(u<0?1:1-smooth(u/.55));
            double mono=(tone+noise)*envelope;
            if(u>=0)mono+=(.024*Math.sin(2*Math.PI*392*u)+.010*Math.sin(2*Math.PI*588*u))*Math.exp(-u/.16)*smooth(u/.025);
            int endIndex=u<END1_DELAY?-1:(int)Math.round((u-END1_DELAY)*RATE);
            for(int ch=0;ch<2;ch++){
                // The approved audition's synthesized tones are already at listening level.
                double value=mono+(endIndex>=0&&endIndex<end1.length?end1[endIndex][ch]*.60:0);
                int pcm=(int)Math.round(Math.max(-1,Math.min(1,value*gain))*32767);
                int at=i*4+ch*2;output[at]=(byte)pcm;output[at+1]=(byte)(pcm>>8);
            }
        }
    }
}
