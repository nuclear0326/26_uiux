package timeescape.puzzle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Local puzzle state only; completion rewards belong to PuzzleRunner. */
public final class FutureLadderPuzzle {
    public static final int LANES=5, ROWS=8, TARGET=2;
    private static final int[] FIXED={5,0,10,0,5,0,10,0};
    private final int[] placed=new int[ROWS];
    public FutureLadderPuzzle(){reset();}
    public void reset(){Arrays.fill(placed,-1);}
    public boolean fixed(int row,int gap){return valid(row,gap)&&(FIXED[row]&(1<<gap))!=0;}
    public boolean editable(int row){return row>=0&&row<ROWS&&FIXED[row]==0;}
    public boolean present(int row,int gap){return fixed(row,gap)||(valid(row,gap)&&placed[row]==gap);}
    public boolean toggle(int row,int gap){
        if(!valid(row,gap)||!editable(row))return false;
        placed[row]=placed[row]==gap?-1:gap;return true;
    }
    private static boolean valid(int row,int gap){return row>=0&&row<ROWS&&gap>=0&&gap<LANES-1;}
    public record Point(double lane,double row){}
    public record Route(List<Point> points,int receiver){
        public Route{points=List.copyOf(points);}
        public double length(){double length=0;for(int i=1;i<points.size();i++)length+=distance(points.get(i-1),points.get(i));return length;}
        public Point at(double distance){
            double remaining=Math.max(0,distance);
            for(int i=1;i<points.size();i++){
                Point a=points.get(i-1),b=points.get(i);double span=distance(a,b);
                if(remaining<=span){double t=remaining/span;return new Point(a.lane+(b.lane-a.lane)*t,a.row+(b.row-a.row)*t);}
                remaining-=span;
            }
            return points.get(points.size()-1);
        }
        private static double distance(Point a,Point b){return Math.abs(b.lane-a.lane)+Math.abs(b.row-a.row);}
    }
    public Route route(){
        ArrayList<Point> points=new ArrayList<>();int lane=0;points.add(new Point(lane,0));
        for(int row=0;row<ROWS;row++){
            points.add(new Point(lane,row+1));
            int next=present(row,lane)?lane+1:present(row,lane-1)?lane-1:lane;
            if(next!=lane){lane=next;points.add(new Point(lane,row+1));}
        }
        points.add(new Point(lane,ROWS+1));return new Route(points,lane);
    }
}
