package timeescape.puzzle;

/** Local interaction state only; inventory and saving belong to PuzzleRunner. */
public final class CoreSeparationPuzzle {
    private static final int[] ORDER={2,0,3,1};
    public static final int LATCH_TRAVEL=112, EXTRACTION_TRAVEL=250;
    private final boolean[] released=new boolean[4];
    private boolean connected,extracted;
    public void reset(){java.util.Arrays.fill(released,false);connected=false;extracted=false;}
    public boolean connected(){return connected;}
    public void connect(){if(!extracted)connected=true;}
    public int count(){int n=0;for(boolean b:released)if(b)n++;return n;}
    public boolean released(int i){return released[i];}
    public boolean canRelease(int i){return connected&&!extracted&&!released[i]&&ORDER[count()]==i;}
    public boolean release(int i,double travel){if(!canRelease(i)||travel<LATCH_TRAVEL-8)return false;released[i]=true;return true;}
    public boolean canExtract(){return connected&&count()==4&&!extracted;}
    public boolean extract(double travel){if(!canExtract()||travel<EXTRACTION_TRAVEL-10)return false;extracted=true;return true;}
    public boolean solved(){return extracted;}
    public static int direction(int i){return i%2==0?-1:1;}
}
