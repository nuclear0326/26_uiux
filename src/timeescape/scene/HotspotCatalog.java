package timeescape.scene;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.List;
import timeescape.model.Era;
/** Background silhouettes in original image coordinates. */
public final class HotspotCatalog {
    private HotspotCatalog() { }
    private static final List<Hotspot> PAST = List.of(
        new Hotspot("PAST_PRECISION", "정밀 조정대", precisionShape()),
        new Hotspot("PAST_BLUEPRINT", "과거 설계 작업대", polygon(1260,850, 1370,865, 1335,934, 1260,914)),
        // Upper-left desk drawer front; shared silhouette for click detection and Shift reveal.
        new Hotspot("PAST_ARCHIVE", "작업대 아래 서류 보관함", polygon(516,822, 726,889, 726,973, 516,904)),
        new Hotspot("PAST_SPARE", "황동 부품 장치",
            polygon(1088,714, 1127,696, 1238,713, 1236,844, 1211,871, 1086,849)),
        // Only the upright book group immediately right of the globe is interactive.
        new Hotspot("PAST_BOOKSHELF", "연구 기록서 정리", bookshelfShape()),
        // Follow the tilted leather notebook cover, including its upper edge and lower spine.
        new Hotspot("PAST_MEMO", "책상 위 연구 메모", polygon(1472,830, 1669,858, 1683,875, 1666,927, 1645,1008, 1629,1030, 1400,990, 1383,972, 1388,943, 1443,864))
    );
    private static final List<Hotspot> PRESENT = List.of(new Hotspot("PRESENT_PC", "진단 컴퓨터",
        polygon(873,489, 999,487, 1007,500, 1006,581, 995,591, 878,589, 872,580)),
        new Hotspot("PRESENT_CLOCK", "연구실 벽시계", new Ellipse2D.Double(325,160,105,125)),
        new Hotspot("POWER", "벽면 철제 배전함", polygon(773,325, 830,320, 844,326, 844,410, 773,413)),
        new Hotspot("MEMO", "연구 메모", new java.awt.Rectangle(294,340,62,113)),
        new Hotspot("WORKBENCH", "설계도 · 조립 작업대", new java.awt.Rectangle(960,751,225,62)),
        new Hotspot("USB", "서랍 · USB", new java.awt.Rectangle(1117,635,118,100)),
        new Hotspot("CASE", "보관 상자", new java.awt.Rectangle(5,508,74,91)),
        new Hotspot("CELL", "선반 · 전원 셀", new java.awt.Rectangle(480,218,66,66)),
        new Hotspot("MODULE", "서랍 · 제어 모듈", new java.awt.Rectangle(1565,610,143,64)));
    private static final List<Hotspot> FUTURE = List.of(new Hotspot("FUTURE_CORE", "시간 실험 장치", futureShape()));
    private static Shape polygon(int... xy) {
        Polygon p = new Polygon();
        for (int i=0; i<xy.length; i+=2) p.addPoint(xy[i], xy[i+1]);
        return p;
    }
    private static Shape precisionShape() {
        Area a=new Area(polygon(1534,530,1550,516,1622,550,1640,599,1647,747,1570,746,1574,602,1610,597,1608,565));
        a.add(new Area(new Ellipse2D.Double(1662,565,80,91)));
        a.add(new Area(new Ellipse2D.Double(1743,553,123,127)));
        a.add(new Area(new java.awt.Rectangle(1689,641,20,74)));
        a.add(new Area(new java.awt.Rectangle(1790,669,20,47)));
        a.add(new Area(polygon(1630,700,1710,700,1710,675,1762,675,1762,704,1820,704,1820,694,1900,694,1918,744,1917,788,1812,783,1790,748,1640,743)));
        return a;
    }
    private static Shape bookshelfShape() {
        // Separate book silhouettes preserve dark gaps and exclude the shelf and horizontal stack.
        Area books = new Area();
        int[][] outlines = {
            {755,220, 769,219, 770,313, 755,314},
            {773,231, 784,230, 787,312, 776,313},
            {787,231, 798,231, 802,312, 790,312},
            {798,230, 808,228, 814,310, 804,312},
            {810,220, 828,217, 841,307, 822,311},
            {832,216, 842,216, 855,306, 845,308},
            {848,237, 858,234, 873,307, 862,309},
            {861,236, 871,235, 885,306, 875,308}
        };
        for (int[] outline : outlines) books.add(new Area(polygon(outline)));
        return books;
    }
    private static Shape futureShape() {
        Area ring = new Area(new Ellipse2D.Double(895,280,375,380));
        ring.subtract(new Area(new Ellipse2D.Double(942,325,281,290)));
        ring.add(new Area(new Ellipse2D.Double(1007,391,151,158)));
        return ring;
    }
    public static List<Hotspot> of(Era era) {
        return switch(era) { case PAST -> PAST; case PRESENT -> PRESENT; case FUTURE -> FUTURE; };
    }
}
