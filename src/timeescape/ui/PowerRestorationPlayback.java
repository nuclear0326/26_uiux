package timeescape.ui;

import java.util.function.LongSupplier;
import timeescape.system.GameAudio;

/** Audio-clock follower. Owns no game progress, rewards or saves. */
final class PowerRestorationPlayback {
    interface Sound {void start();double seconds();void stop();}
    private final Sound sound;
    private final LongSupplier clock;
    private boolean active,fallback;
    private long last,started,progressAt;
    private double time,previous=-1;
    PowerRestorationPlayback(){this(new Sound(){
        public void start(){GameAudio.get().startPowerRestoration();}
        public double seconds(){return GameAudio.get().powerRestorationSeconds();}
        public void stop(){GameAudio.get().stopPowerRestoration();}
    },System::nanoTime);}
    PowerRestorationPlayback(Sound sound,LongSupplier clock){this.sound=sound;this.clock=clock;}
    void start(){if(active)return;active=true;fallback=false;time=0;previous=-1;last=started=progressAt=clock.getAsLong();sound.start();}
    double seconds(){
        if(!active)return time;
        long now=clock.getAsLong();double elapsed=Math.max(0,(now-last)/1e9);last=now;
        double audio=fallback?-1:sound.seconds();
        if(audio==-2){if((now-started)/1e9<2)return 0;fallback=true;sound.stop();audio=-1;}
        if(audio>=0&&audio>previous){time=Math.max(time,audio);previous=audio;progressAt=now;}
        else if(audio<0)time+=elapsed;
        else if((now-progressAt)/1e9>.5){fallback=true;sound.stop();time+=elapsed;}
        return time;
    }
    void cancel(){if(!active)return;active=false;sound.stop();}
}
