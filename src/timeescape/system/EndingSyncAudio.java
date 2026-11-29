package timeescape.system;

import java.io.BufferedInputStream;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.DoubleSupplier;
import javax.sound.sampled.*;

/** One disposable audio session per ending. Preparation and streaming never use the EDT. */
public final class EndingSyncAudio implements AutoCloseable {
    interface Sink extends AutoCloseable { void write(byte[] data,int length); void drain(); void close(); }
    interface SinkFactory { Sink open() throws Exception; }
    private record Controls(double frequency,double phase){}
    private volatile Controls controls=new Controls(.22,.80);
    private volatile boolean paused;
    private final AtomicBoolean closed=new AtomicBoolean(),started=new AtomicBoolean(),completed=new AtomicBoolean();
    private final CompletableFuture<Void> stopped=new CompletableFuture<>();
    private final SinkFactory factory;
    private final DoubleSupplier volume;
    private final boolean disabled;
    private final double[][] fixture;
    private volatile Sink activeSink;
    public EndingSyncAudio(){this(EndingSyncAudio::openLine,()->AudioSettings.get().multiplier(AudioSettings.Channel.SFX),java.awt.GraphicsEnvironment.isHeadless(),null);}
    EndingSyncAudio(SinkFactory factory,DoubleSupplier volume,boolean disabled,double[][] fixture){this.factory=factory;this.volume=volume;this.disabled=disabled;this.fixture=fixture;}
    public void start(double frequency,double phase){
        update(frequency,phase);
        if(closed.get()||!started.compareAndSet(false,true))return;
        if(disabled){stopped.complete(null);return;}
        Thread worker=new Thread(this::stream,"time-escape-frequency-audio");worker.setDaemon(true);worker.start();
    }
    public void update(double frequency,double phase){if(!closed.get()&&Double.isFinite(frequency)&&Double.isFinite(phase))controls=new Controls(frequency,phase);}
    public void pause(boolean value){paused=value;}
    public void complete(){if(!closed.get())completed.compareAndSet(false,true);}
    CompletableFuture<Void> stopped(){return stopped;}
    private void stream(){
        Sink sink=null;
        try{
            double[][] tail=fixture==null?readEnd1():fixture;
            if(closed.get())return;
            sink=factory.open();activeSink=sink;
            if(closed.get())return;
            FrequencySyncSound synth=new FrequencySyncSound(tail);byte[] data=new byte[441*4];
            while(!closed.get()&&!synth.finished()){
                if(completed.get())synth.complete();
                Controls c=controls;synth.render(data,441,c.frequency,c.phase,paused?0:volume.getAsDouble());
                sink.write(data,data.length);
            }
            if(!closed.get())sink.drain();
        }catch(Exception error){if(!closed.get())System.err.println("Ending sound unavailable: "+error.getClass().getSimpleName());}
        finally{activeSink=null;if(sink!=null)try{sink.close();}catch(RuntimeException ignored){}stopped.complete(null);}
    }
    static double[][] readEnd1() throws Exception {
        try(var raw=EndingSyncAudio.class.getResourceAsStream("/assets/audio/sfx/ending_stabilize.wav")){
            if(raw==null)throw new IllegalStateException("Missing END1");
            try(var stream=AudioSystem.getAudioInputStream(new BufferedInputStream(raw))){
                AudioFormat f=stream.getFormat();
                if(f.getSampleRate()!=44100||f.getSampleSizeInBits()!=16||f.getChannels()!=2||f.isBigEndian()||!f.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED))throw new IllegalStateException("Expected 44.1k stereo PCM16");
                byte[] pcm=stream.readAllBytes();double[][] samples=new double[pcm.length/4][2];
                for(int i=0;i<samples.length;i++)for(int c=0;c<2;c++){int at=i*4+c*2;samples[i][c]=(short)((pcm[at]&255)|(pcm[at+1]<<8))/32768.;}
                return samples;
            }
        }
    }
    private static Sink openLine() throws Exception {
        AudioFormat format=new AudioFormat(44100,16,2,true,false);
        SourceDataLine line=(SourceDataLine)AudioSystem.getLine(new DataLine.Info(SourceDataLine.class,format));
        try{line.open(format,441*4*4);line.start();}catch(Exception e){line.close();throw e;}
        return new Sink(){
            public void write(byte[] data,int length){int offset=0;while(offset<length&&line.isOpen()){int written=line.write(data,offset,length-offset);if(written<=0)break;offset+=written;}}
            public void drain(){line.drain();}
            public void close(){line.stop();line.flush();line.close();}
        };
    }
    public void close(){
        if(!closed.compareAndSet(false,true))return;
        Sink sink=activeSink;
        // Also unblock a device write/drain without making the window wait for the driver.
        if(sink!=null){Thread closer=new Thread(()->{try{sink.close();}catch(RuntimeException ignored){}},"time-escape-frequency-close");closer.setDaemon(true);closer.start();}
        if(!started.get()||disabled)stopped.complete(null);
    }
}
