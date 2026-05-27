package geometry;

public class GeometryUtils {

    private GeometryUtils() {
        // Private constructor để ngăn chặn việc khởi tạo đối tượng (Utility Class chuẩn)
    }

    /**
     * Tính khoảng cách ngắn nhất từ một điểm P đến đoạn thẳng nối giữa hai điểm A và B
     * @param p Điểm cần kiểm tra (Ví dụ: vị trí Animal)
     * @param a Điểm đầu của đoạn thẳng (Đỉnh đa giác thứ i)
     * @param b Điểm cuối của đoạn thẳng (Đỉnh đa giác thứ i+1)
     * @return Khoảng cách thực tế ngắn nhất đến cạnh
     */
    public static double distancePointToSegment(Vector2 p, Vector2 a, Vector2 b) {
        if (p == null || a == null || b == null) return Double.MAX_VALUE;

        Vector2 ab = b.subtract(a);
        Vector2 ap = p.subtract(a);

        double abLengthSq = ab.getX() * ab.getX() + ab.getY() * ab.getY();
        
        // Nếu hai đầu mút trùng nhau (Đoạn thẳng biến thành 1 điểm)
        if (abLengthSq == 0) {
            return p.distanceTo(a);
        }

        // Tính toán tỷ lệ hình chiếu t
        double t = ap.dot(ab) / abLengthSq;

        // Giới hạn giới hạn chặt chẽ trong phạm vi đoạn thẳng [0, 1]
        t = Math.max(0.0, Math.min(1.0, t));

        // Xác định tọa độ điểm hình chiếu gần nhất C
        Vector2 closestPoint = a.add(ab.scale(t));

        // Trả về khoảng cách từ điểm P đến điểm gần nhất C trên cạnh
        return p.distanceTo(closestPoint);
    }
    public static Vector2 closestPointOnSegment(Vector2 p, Vector2 a, Vector2 b) {
        Vector2 ab = b.subtract(a);
        double abLenSq = ab.dot(ab);

        if (abLenSq == 0) {
            return a;
        }

        double t = p.subtract(a).dot(ab) / abLenSq;
        t = Math.max(0.0, Math.min(1.0, t));

        return a.add(ab.scale(t));
    }
}