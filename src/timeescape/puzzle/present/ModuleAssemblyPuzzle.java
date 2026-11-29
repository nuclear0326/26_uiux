package timeescape.puzzle.present;
public final class ModuleAssemblyPuzzle extends CyclicValuesPuzzle {
 private static final int[] TARGET={0,1,2};
 public boolean solved(){return matches(TARGET);}
 public ModuleAssemblyPuzzle(){super("PZ010",4,new int[]{1,2,0});}
 public String title(){return "모듈 조립";}
 public String instruction(){return "교체 모듈을 조립해 과거 이동 기능을 복구하세요. 모듈을 회전해 접점과 소켓의 방향을 맞추세요.";}
 public String label(int i){return new String[]{"케이스","전원 셀","제어 모듈"}[i]+" : "+direction(i);}
}
