package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import timeescape.model.Era;
import timeescape.system.ImageAssets;

/** Fixed geometry built once off the EDT; published data is read-only to renderers. */
final class BackgroundMotionData {
    static final int W=960,H=540,N=W*H;
    static final class Fixed {
        int[] base,ringIndices;
        float[][] masks;
        float[] ring,halo,ca,sa,cyan;
        double[][] lamps;
        private Fixed() { }
    }
    private static CompletableFuture<Map<Era,Fixed>> preparation;
    private BackgroundMotionData() { }
    static synchronized CompletableFuture<Map<Era,Fixed>> prepareAsync(){
        if(preparation==null){
            var result=new CompletableFuture<Map<Era,Fixed>>();preparation=result;
            Thread worker=new Thread(()->{
                try{
                    var data=new EnumMap<Era,Fixed>(Era.class);
                    for(Era era:Era.values())data.put(era,compute(era));
                    result.complete(Map.copyOf(data));
                }catch(Throwable failure){result.completeExceptionally(failure);}
            },"time-escape-background-data");
            worker.setDaemon(true);worker.start();
        }
        return preparation;
    }
    static Fixed forEra(Era era){return prepareAsync().join().get(era);}
    private static double clamp(double a,double lo,double hi){return Math.max(lo,Math.min(hi,a));}
    private static double gauss(double x,double y,double cx,double cy,double sx,double sy){return Math.exp(-.5*(Math.pow((x-cx)/sx,2)+Math.pow((y-cy)/sy,2)));}
    private static Fixed compute(Era era){
        Fixed data=new Fixed();
        BufferedImage sample=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=sample.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(ImageAssets.background(era),0,0,W,H,null);g.dispose();
        data.base=((DataBufferInt)sample.getRaster().getDataBuffer()).getData();
        data.lamps=switch(era){
            case PAST->new double[][]{{200,112,65,85},{555,115,60,85},{730,115,55,80},{441,266,95,100},{771,343,65,80},{403,20,105,110}};
            case PRESENT->new double[][]{{334,80,110,110},{641,44,120,130},{87,234,85,100},{405,249,65,80},{903,233,70,100}};
            case FUTURE->new double[][]{{240,85,160,100},{710,68,130,100},{536,230,165,165},{535,455,130,75}};
        };
        data.masks=new float[data.lamps.length][N];
        for(int j=0;j<data.lamps.length;j++)for(int y=0;y<H;y++)for(int x=0;x<W;x++){
            double[] l=data.lamps[j];data.masks[j][y*W+x]=(float)gauss(x,y,l[0],l[1],l[2],l[3]);
        }
        if(era==Era.FUTURE){
            data.cyan=new float[N];data.ring=new float[N];data.halo=new float[N];data.ca=new float[N];data.sa=new float[N];int[] indices=new int[N];int count=0;
            for(int y=0;y<H;y++)for(int x=0;x<W;x++){
                int i=y*W+x,c=data.base[i],r=c>>16&255,b=c&255,green=c>>8&255;
                data.cyan[i]=(float)(clamp((green-r-12)/55.,0,1)*clamp((b-r-12)/55.,0,1));
                double dx=(x-539)/87.,dy=(y-231)/85.,rr=Math.hypot(dx,dy),a=Math.atan2(dy,dx);
                data.ring[i]=(float)(Math.exp(-Math.pow((rr-1)/.075,2))*data.cyan[i]);
                data.halo[i]=(float)(Math.exp(-Math.pow((rr-1)/.15,2))*data.cyan[i]);
                data.ca[i]=(float)Math.cos(a);data.sa[i]=(float)Math.sin(a);
                if(data.halo[i]>.0001)indices[count++]=i;
            }
            data.ringIndices=Arrays.copyOf(indices,count);
        }
        return data;
    }
}
