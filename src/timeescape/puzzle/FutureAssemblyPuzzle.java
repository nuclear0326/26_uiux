package timeescape.puzzle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/** A connected 5x5 circuit is built first, then its modules are rotated in place. */
public final class FutureAssemblyPuzzle {
    public static final int SIZE=5, COUNT=SIZE*SIZE;
    public static final int NORTH=1,EAST=2,SOUTH=4,WEST=8;
    private final int[] solution=new int[COUNT];
    private final int[] initial=new int[COUNT];
    private final int[] modules=new int[COUNT];

    public FutureAssemblyPuzzle(){
        Random random=new Random(0x54494d45313237L);
        ArrayList<int[]> edges=new ArrayList<>();
        for(int r=0;r<SIZE;r++)for(int c=0;c<SIZE;c++){
            int a=r*SIZE+c;
            if(c+1<SIZE)edges.add(new int[]{a,a+1,EAST,WEST});
            if(r+1<SIZE)edges.add(new int[]{a,a+SIZE,SOUTH,NORTH});
        }
        Collections.shuffle(edges,random);
        int[] parent=new int[COUNT];for(int i=0;i<COUNT;i++)parent[i]=i;
        for(int[] edge:edges){
            int a=root(parent,edge[0]),b=root(parent,edge[1]);
            if(a!=b){parent[a]=b;solution[edge[0]]|=edge[2];solution[edge[1]]|=edge[3];}
        }
        if(!isComplete(solution))throw new IllegalStateException("Invalid assembly circuit");
        for(int i=0;i<COUNT;i++){initial[i]=solution[i];for(int n=random.nextInt(4);n>0;n--)initial[i]=clockwise(initial[i]);}
        if(isComplete(initial))for(int i=0;i<COUNT;i++)if(initial[i]!=15){initial[i]=clockwise(initial[i]);break;}
        reset();
    }
    private static int root(int[] parent,int n){while(parent[n]!=n){parent[n]=parent[parent[n]];n=parent[n];}return n;}
    public static int clockwise(int ports){return ((ports<<1)&15)|((ports>>>3)&1);}
    public int ports(int index){return modules[index];}
    public int[] snapshot(){return modules.clone();}
    public void reset(){System.arraycopy(initial,0,modules,0,COUNT);}
    public boolean rotate(int index){if(index<0||index>=COUNT)return false;modules[index]=clockwise(modules[index]);return true;}
    public boolean solved(){return isComplete(modules);}
    public static boolean isComplete(int[] ports){
        if(ports==null||ports.length!=COUNT)return false;
        for(int r=0;r<SIZE;r++)for(int c=0;c<SIZE;c++){
            int i=r*SIZE+c,p=ports[i];if(p<=0||p>15)return false;
            if(r==0&&(p&NORTH)!=0||r==SIZE-1&&(p&SOUTH)!=0||c==0&&(p&WEST)!=0||c==SIZE-1&&(p&EAST)!=0)return false;
            if(c+1<SIZE&&((p&EAST)!=0)!=((ports[i+1]&WEST)!=0))return false;
            if(r+1<SIZE&&((p&SOUTH)!=0)!=((ports[i+SIZE]&NORTH)!=0))return false;
        }
        boolean[] seen=new boolean[COUNT];ArrayDeque<Integer> todo=new ArrayDeque<>();todo.add(0);seen[0]=true;int reached=0;
        int[] direction={NORTH,EAST,SOUTH,WEST},offset={-SIZE,1,SIZE,-1};
        while(!todo.isEmpty()){
            int i=todo.removeFirst();reached++;
            for(int d=0;d<4;d++)if((ports[i]&direction[d])!=0){int next=i+offset[d];if(!seen[next]){seen[next]=true;todo.add(next);}}
        }
        return reached==COUNT;
    }
}
