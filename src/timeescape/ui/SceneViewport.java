package timeescape.ui;

import java.awt.Rectangle;
import java.util.EnumMap;
import timeescape.model.Era;
import timeescape.scene.HotspotCatalog;

/** Shared aspect-preserving scene placement for gameplay and its cutscenes. */
final class SceneViewport {
    private static final int W=1920,H=1080,PADDING=32;
    // Visual landmark only: preserve the full case, crown and pendulum without adding a hotspot.
    private static final Rectangle PAST_WALL_CLOCK=new Rectangle(1152,18,252,510);
    private static final EnumMap<Era,Rectangle> PROTECTED=new EnumMap<>(Era.class);
    static {
        for(Era era:Era.values()){
            Rectangle bounds=null;
            for(var hotspot:HotspotCatalog.of(era))bounds=bounds==null?hotspot.bounds():bounds.union(hotspot.bounds());
            if(bounds==null)bounds=new Rectangle(0,0,W,H);
            if(era==Era.PAST)bounds=bounds.union(PAST_WALL_CLOCK);
            bounds.grow(PADDING,PADDING);
            PROTECTED.put(era,bounds.intersection(new Rectangle(0,0,W,H)));
        }
    }
    private SceneViewport() {}
    /** Includes future/locked objects: progressing or revisiting never changes the camera. */
    static Rectangle protectedBounds(Era era){return new Rectangle(PROTECTED.get(era));}
    static Rectangle safeZoom(int width,int height,Era era){
        if(width<=0||height<=0)return new Rectangle();
        Rectangle safe=PROTECTED.get(era);
        double cover=Math.max(width/(double)W,height/(double)H);
        // Reserve one screen pixel so an integer camera origin exists at fractional scales.
        double limit=Math.min(Math.max(1,width-1)/(double)safe.width,Math.max(1,height-1)/(double)safe.height);
        double scale=Math.min(cover,limit);
        // Floor prevents rounding from cropping a protected edge by one pixel.
        int w=Math.max(1,(int)Math.floor(W*scale+1e-9));
        int h=Math.max(1,(int)Math.floor(H*scale+1e-9));
        return new Rectangle(position(width,w,safe.x,safe.x+safe.width,W),
                position(height,h,safe.y,safe.y+safe.height,H),w,h);
    }
    private static int position(int screen,int image,int start,int end,int logical){
        int centered=(screen-image)/2;
        if(image<=screen)return centered;
        int min=Math.max(screen-image,(int)Math.ceil(-start*image/(double)logical));
        int max=Math.min(0,(int)Math.floor(screen-end*image/(double)logical));
        return Math.max(min,Math.min(max,centered));
    }
    /** Keep every interactive object visible at narrow and ultrawide sizes. */
    static Rectangle fit(int width,int height){
        if(width<=0||height<=0)return new Rectangle();
        double scale=Math.min(width/1920.0,height/1080.0);
        int w=Math.min(width,(int)Math.round(1920*scale));
        int h=Math.min(height,(int)Math.round(1080*scale));
        return new Rectangle((width-w)/2,(height-h)/2,w,h);
    }
}
