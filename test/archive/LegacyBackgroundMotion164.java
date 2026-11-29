package timeescape.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;
import timeescape.model.Era;
import timeescape.system.ImageAssets;

/** Frozen v164 renderer for offline pixel and preparation-cost comparisons only. */
final class LegacyBackgroundMotion164 {
    private static final int W=960,H=540,N=W*H;
    private Era loaded;
    private BufferedImage layer;
    private int[] base,pixels;
    private float[][] masks;
    private final float[] dr=new float[N],dg=new float[N],db=new float[N];
    private float[] ring,halo,ca,sa,cyan;
    private int[] ringIndices;
    private double[][] lamps;
    private long frame=Long.MIN_VALUE;
    private static final double[][] DUST={ {445.571552977425,265.629715662216,5.273525121940,4.330127300658,1.307048138423},{442.576411419228,191.441340727632,5.761099628032,2.723886871129,1.307842784550},{338.067732585604,389.422797146672,4.976976413008,2.663841301813,1.121460824356},{561.261836570940,334.946442767393,5.759866761069,0.130352897559,1.648014203248},{403.860618293508,234.071029366416,3.543401513902,1.188666664784,1.188836009577},{394.466712504773,324.869601547014,3.740978436975,0.437631918357,1.498765770103},{536.702016854413,218.857921010675,5.524810376140,5.364762082920,1.193151414338},{551.236027304960,303.919455668688,3.969082903864,4.393426485697,1.626957904800},{476.716436447602,349.578645148674,4.827714106312,5.910505664276,1.032937263238},{375.937529292285,262.628363983710,3.553282485739,3.347432929902,1.175691761072},{563.141241795071,239.516942051477,5.041437726125,2.649892684466,1.017023705275},{398.324188145208,367.124483744689,3.872443160781,2.991854304321,1.535043207473},{537.940243041762,308.396393804082,5.267129690070,0.858734185974,1.256016002438},{414.864053054611,286.134289891524,4.270045426752,3.958237990109,1.462447084491},{371.262302729768,222.278274894917,3.930148570091,3.211676369469,1.135449896361},{374.023205219709,283.189352116195,5.229658461819,4.518386933865,1.603764106770},{477.297060057562,333.870261043202,3.672023061384,4.679671858046,1.631360000841},{384.429627324350,359.137576044364,5.538780786823,1.638914483632,1.597089146542},{560.939270772913,207.665605873951,3.937689717047,3.589555235507,1.036557307312},{413.613781190853,361.960032471533,3.933228693634,0.937563135773,1.315558645263},{462.866279540701,393.187383210236,4.137647697551,4.213637141158,1.170219935659},{532.212372712039,235.217474184830,4.045080122262,1.378440357279,1.526577688420},{500.492883769281,193.151896448299,5.005744429821,2.440622410134,1.021185316116},{454.530330246894,399.032873866391,5.639587770373,2.413074762571,1.242493474387},{397.959891035732,369.165165167944,5.226691070256,5.318938642723,1.198393352512},{364.601908888796,311.572414059115,3.614609257888,2.516403595441,1.309496332096},{432.184108582197,320.943078472260,5.201351097310,5.008366912747,1.297882533864},{553.987340427884,259.904544251968,3.905428343319,2.728119394667,1.299479840114} };
    private static final Polygon[] PANELS={
        new Polygon(new int[]{29,169,169,29},new int[]{145,164,253,252},4),
        new Polygon(new int[]{146,257,269,158},new int[]{256,257,324,321},4),
        new Polygon(new int[]{848,935,912,817},new int[]{45,83,138,98},4)};
    void clear(){loaded=null;layer=null;base=null;pixels=null;masks=null;ring=null;halo=null;ca=null;sa=null;cyan=null;ringIndices=null;frame=Long.MIN_VALUE;}
    private static double clamp(double a,double lo,double hi){return Math.max(lo,Math.min(hi,a));}
    private static double gauss(double x,double y,double cx,double cy,double sx,double sy){return Math.exp(-.5*(Math.pow((x-cx)/sx,2)+Math.pow((y-cy)/sy,2)));}
    private void prepare(Era era){
        if(loaded==era)return;
        clear();loaded=era;
        BufferedImage sample=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=sample.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(ImageAssets.background(era),0,0,W,H,null);g.dispose();
        base=((DataBufferInt)sample.getRaster().getDataBuffer()).getData();
        layer=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);pixels=((DataBufferInt)layer.getRaster().getDataBuffer()).getData();
        lamps=switch(era){
            case PAST->new double[][]{{200,112,65,85},{555,115,60,85},{730,115,55,80},{441,266,95,100},{771,343,65,80},{403,20,105,110}};
            case PRESENT->new double[][]{{334,80,110,110},{641,44,120,130},{87,234,85,100},{405,249,65,80},{903,233,70,100}};
            case FUTURE->new double[][]{{240,85,160,100},{710,68,130,100},{536,230,165,165},{535,455,130,75}};
        };
        masks=new float[lamps.length][N];
        for(int j=0;j<lamps.length;j++)for(int y=0;y<H;y++)for(int x=0;x<W;x++){
            double[] l=lamps[j];masks[j][y*W+x]=(float)gauss(x,y,l[0],l[1],l[2],l[3]);
        }
        if(era==Era.FUTURE){
            cyan=new float[N];ring=new float[N];halo=new float[N];ca=new float[N];sa=new float[N];int[] indices=new int[N];int count=0;
            for(int y=0;y<H;y++)for(int x=0;x<W;x++){
                int i=y*W+x,c=base[i],r=c>>16&255,b=c&255,green=c>>8&255;
                cyan[i]=(float)(clamp((green-r-12)/55.,0,1)*clamp((b-r-12)/55.,0,1));
                double dx=(x-539)/87.,dy=(y-231)/85.,rr=Math.hypot(dx,dy),a=Math.atan2(dy,dx);
                ring[i]=(float)(Math.exp(-Math.pow((rr-1)/.075,2))*cyan[i]);
                halo[i]=(float)(Math.exp(-Math.pow((rr-1)/.15,2))*cyan[i]);
                ca[i]=(float)Math.cos(a);sa[i]=(float)Math.sin(a);
                if(halo[i]>.0001)indices[count++]=i;
            }
            ringIndices=Arrays.copyOf(indices,count);
        }
    }
    private void spot(double cx,double cy,double sx,double sy,double strength,double red,double green,double blue){
        for(int y=Math.max(0,(int)(cy-5*sy));y<Math.min(H,(int)(cy+5*sy)+1);y++)
            for(int x=Math.max(0,(int)(cx-5*sx));x<Math.min(W,(int)(cx+5*sx)+1);x++){
                int i=y*W+x;double v=gauss(x,y,cx,cy,sx,sy)*strength;
                dr[i]+=v*red;dg[i]+=v*green;db[i]+=v*blue;
            }
    }
    private void update(double seconds){
        long next=(long)Math.floor(seconds*24);if(next==frame)return;frame=next;
        double t=next/24.;Arrays.fill(dr,0);Arrays.fill(dg,0);Arrays.fill(db,0);
        for(int j=0;j<lamps.length;j++){
            double v=loaded==Era.PAST?.6*Math.sin(2*Math.PI*t/(3.1+j*.31)+j*1.7)+.4*Math.sin(t*5.1+j*2.3):Math.sin(2*Math.PI*t/(6+j*.4)+j*1.1);
            float r=(float)(23*v*(loaded==Era.FUTURE?.35:1)),g=(float)(23*v*(loaded==Era.FUTURE?.88:.77)),b=(float)(23*v*(loaded==Era.FUTURE?1:.42));
            float[] mask=masks[j];for(int i=0;i<N;i++){float m=mask[i];dr[i]+=m*r;dg[i]+=m*g;db[i]+=m*b;}
        }
        if(loaded==Era.PAST){
            for(int j=0;j<lamps.length;j++)spot(lamps[j][0]+Math.sin(t*4+j)*.65,j==3?273:lamps[j][1],1.5,5+Math.sin(t*3+j)*.7,5+3*Math.sin(t*4.5+j),1,.8,.4);
            for(double[] p:DUST){double cy=185+((p[1]-185-t*p[2])%215+215)%215,cx=p[0]+Math.sin(t*.65+p[3])*11;
                double visibility=Math.pow(Math.sin(Math.PI*(cy-185)/215),2);spot(cx,cy,p[4],p[4],visibility*100,1,.87,.63);}
        }
        if(loaded==Era.FUTURE){
            double c=Math.cos(2*Math.PI*t/6),s=Math.sin(2*Math.PI*t/6);
            for(int i:ringIndices){double arc=Math.exp((ca[i]*c+sa[i]*s-1)*6),v=ring[i]*arc*112,h=halo[i]*arc*16;int rgb=base[i];
                dr[i]+=v*.95+h*.3-ring[i]*(rgb>>16&255)*.16;
                dg[i]+=v+h*.85-ring[i]*(rgb>>8&255)*.16;
                db[i]+=v+h-ring[i]*(rgb&255)*.16;
            }
            for(int j=0;j<PANELS.length;j++){
                double scan=40+(t*17+j*93)%300;Rectangle bounds=PANELS[j].getBounds();
                for(int y=Math.max(bounds.y,(int)scan-10);y<Math.min(bounds.y+bounds.height,(int)scan+11);y++)for(int x=bounds.x;x<bounds.x+bounds.width;x++)if(PANELS[j].contains(x,y)){
                    int i=y*W+x;double v=Math.exp(-Math.pow((y-scan)/2.4,2))*cyan[i]*24;dr[i]+=v*.3;dg[i]+=v*.9;db[i]+=v;
                }
            }
        }
        // Encode a signed additive change as a translucent overlay, retaining the full-resolution background.
        for(int i=0;i<N;i++){
            int rgb=base[i],r=rgb>>16&255,g=rgb>>8&255,b=rgb&255;
            double rr=clamp(dr[i],-r,255-r),gg=clamp(dg[i],-g,255-g),bb=clamp(db[i],-b,255-b);
            double a=Math.max(required(rr,r),Math.max(required(gg,g),required(bb,b)));
            int alpha=(int)Math.ceil(a*255);if(alpha==0){pixels[i]=0;continue;}a=alpha/255.;
            pixels[i]=(alpha<<24)|((int)clamp(Math.round(r+rr/a),0,255)<<16)|((int)clamp(Math.round(g+gg/a),0,255)<<8)|(int)clamp(Math.round(b+bb/a),0,255);
        }
    }
    private static double required(double d,int base){return d==0?0:d>0?d/Math.max(1,255-base):-d/Math.max(1,base);}
    void draw(Graphics2D target,Era era,double seconds,float power){
        if(era==Era.PRESENT && power<=0)return;
        prepare(era);update(seconds);Graphics2D g=(Graphics2D)target.create();
        if(era==Era.PRESENT)g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0,Math.min(1,power))));
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(layer,0,0,1920,1080,null);g.dispose();
    }
}
