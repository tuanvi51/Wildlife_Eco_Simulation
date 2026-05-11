# Geometry Package

Package `geometry` chứa các class toán học nền tảng cho world 2D. Mục tiêu của package này là giúp project không bị phụ thuộc vào grid vuông, mà dùng tọa độ liên tục, shape tự do và kiểm tra va chạm/bao phủ theo hình học.

Trong project eco wildlife, package này đang được dùng cho:

- Vị trí của animal, plant, lake, rock, tree.
- Di chuyển của animal bằng vector.
- Tạo hồ nước dạng organic, không phải hình vuông.
- Kiểm tra một điểm có nằm trong hồ/vùng môi trường không.
- Tính khoảng cách để animal tìm predator, prey, plant, lake.
- Tạo bounds để tối ưu kiểm tra shape.

## Tổng Quan Class

Package hiện có 4 class chính:

```text
geometry/
  Vector2.java
  Bounds.java
  PolygonShape.java
  OrganicShapeFactory.java
```

Vai trò ngắn gọn:

```text
Vector2             Đại diện tọa độ/hướng trong không gian 2D.
Bounds              Hình chữ nhật bao quanh một vùng, dùng để check nhanh.
PolygonShape        Shape đa giác tự do, dùng cho hồ/rừng/vùng terrain.
OrganicShapeFactory Tạo PolygonShape uốn lượn tự nhiên.
```

## Coordinate System

Project dùng hệ tọa độ 2D giống Java2D/Swing:

```text
(0, 0) nằm ở góc trên trái màn hình.
x tăng sang phải.
y tăng xuống dưới.
```

Ví dụ:

```text
Vector2(100, 50)  nằm bên phải 100 pixel và xuống dưới 50 pixel.
Vector2(500, 300) có thể là tâm hồ.
```

Điều này quan trọng khi tính hướng di chuyển:

```java
Vector2 direction = target.subtract(position).normalize();
```

Nếu `target` nằm bên phải `position`, `direction.x` sẽ dương.

Nếu `target` nằm phía trên `position`, `direction.y` sẽ âm.

## Vector2

`Vector2` đại diện cho một vector hoặc một điểm trong không gian 2D.

File:

```text
src/geometry/Vector2.java
```

Fields:

```java
private final double x;
private final double y;
```

`Vector2` là immutable object. Nghĩa là sau khi tạo:

```java
Vector2 position = new Vector2(100, 200);
```

thì `x` và `y` không bị sửa trực tiếp. Các method như `add`, `subtract`, `scale` luôn trả về một `Vector2` mới.

### Vì Sao Vector2 Immutable?

Immutable giúp tránh bug do object bị sửa ngầm.

Ví dụ:

```java
Vector2 a = new Vector2(10, 20);
Vector2 b = a.add(new Vector2(5, 0));
```

Sau đoạn này:

```text
a = (10, 20)
b = (15, 20)
```

`a` không bị thay đổi.

Điều này phù hợp với logic như:

```java
position = position.add(velocity.scale(deltaTime));
```

Vị trí mới được tạo ra rõ ràng, không sửa âm thầm vector cũ.

### Constructor

```java
public Vector2(double x, double y)
```

Tạo vector mới.

Ví dụ:

```java
Vector2 deerPosition = new Vector2(295, 405);
Vector2 wolfPosition = new Vector2(430, 360);
```

### getX() và getY()

```java
public double getX()
public double getY()
```

Đọc tọa độ.

Ví dụ:

```java
double x = position.getX();
double y = position.getY();
```

Dùng nhiều trong render:

```java
g.fillOval((int) position.getX(), (int) position.getY(), 10, 10);
```

### add()

```java
public Vector2 add(Vector2 other)
```

Cộng hai vector.

Ví dụ:

```java
Vector2 a = new Vector2(10, 20);
Vector2 b = new Vector2(5, -3);
Vector2 result = a.add(b);
```

Kết quả:

```text
result = (15, 17)
```

Dùng trong di chuyển:

```java
position = position.add(velocity.scale(deltaTime));
```

Ý nghĩa:

```text
vị trí mới = vị trí cũ + quãng đường đi được
```

### subtract()

```java
public Vector2 subtract(Vector2 other)
```

Trừ hai vector.

Ví dụ:

```java
Vector2 position = new Vector2(100, 100);
Vector2 target = new Vector2(150, 130);
Vector2 directionRaw = target.subtract(position);
```

Kết quả:

```text
directionRaw = (50, 30)
```

Dùng để tìm hướng từ object này tới object khác:

```java
Vector2 direction = target.subtract(position).normalize();
```

Dùng để chạy trốn predator:

```java
Vector2 direction = position.subtract(predatorPosition).normalize();
```

Khác biệt:

```text
target - position            chạy về phía target
position - predatorPosition  chạy ra xa predator
```

### scale()

```java
public Vector2 scale(double factor)
```

Nhân vector với một số.

Ví dụ:

```java
Vector2 direction = new Vector2(1, 0);
Vector2 velocity = direction.scale(60);
```

Kết quả:

```text
velocity = (60, 0)
```

Dùng trong movement:

```java
velocity = direction.scale(speed);
position = position.add(velocity.scale(deltaTime));
```

Nếu `speed = 60`, `deltaTime = 0.5`, thì object đi được 30 đơn vị.

### length()

```java
public double length()
```

Trả về độ dài vector.

Công thức:

```text
sqrt(x*x + y*y)
```

Ví dụ:

```java
new Vector2(3, 4).length();
```

Kết quả:

```text
5
```

Dùng để biết vector dài bao nhiêu.

### distanceTo()

```java
public double distanceTo(Vector2 other)
```

Tính khoảng cách giữa hai điểm.

Ví dụ:

```java
double distance = deer.getPosition().distanceTo(wolf.getPosition());
```

Dùng trong project cho:

- Herbivore phát hiện predator.
- Carnivore phát hiện prey.
- Carnivore kiểm tra attack range.
- World tìm lake/plant/prey/predator gần nhất.
- Lake kiểm tra animal có đủ gần bờ để uống không.

Ví dụ:

```java
return position.distanceTo(predatorPosition) <= detectionRange;
```

### normalize()

```java
public Vector2 normalize()
```

Chuyển vector về độ dài 1 nhưng giữ hướng.

Ví dụ:

```java
Vector2 v = new Vector2(10, 0);
Vector2 n = v.normalize();
```

Kết quả:

```text
n = (1, 0)
```

Ví dụ khác:

```java
Vector2 v = new Vector2(3, 4);
Vector2 n = v.normalize();
```

Kết quả gần đúng:

```text
n = (0.6, 0.8)
```

Dùng trong movement:

```java
Vector2 direction = target.subtract(position).normalize();
velocity = direction.scale(speed);
```

Nếu không normalize, object ở xa sẽ chạy nhanh hơn object ở gần vì vector hướng dài hơn. Normalize đảm bảo hướng có độ dài 1, rồi speed quyết định tốc độ thật.

Trường hợp vector `(0, 0)`:

```java
if (length == 0) {
    return new Vector2(0, 0);
}
```

Điều này tránh chia cho 0.

### dot()

```java
public double dot(Vector2 other)
```

Tính dot product giữa hai vector.

Công thức:

```text
x1*x2 + y1*y2
```

Hiện project chưa dùng nhiều, nhưng method này hữu ích cho:

- Kiểm tra animal có đang nhìn về phía target không.
- Field of view.
- Tính góc giữa hai hướng.
- AI steering behavior.

Ví dụ:

```java
Vector2 facing = new Vector2(1, 0);
Vector2 toTarget = new Vector2(1, 0).normalize();
double dot = facing.dot(toTarget);
```

Nếu `dot` gần `1`, target ở phía trước.

Nếu `dot` gần `0`, target ở ngang bên.

Nếu `dot` gần `-1`, target ở phía sau.

### lerp()

```java
public Vector2 lerp(Vector2 other, double amount)
```

`lerp` là linear interpolation, tức lấy điểm trung gian giữa vector hiện tại và `other`.

Ví dụ:

```java
Vector2 a = new Vector2(0, 0);
Vector2 b = new Vector2(100, 50);
```

Kết quả:

```java
a.lerp(b, 0.0)  // (0, 0)
a.lerp(b, 0.5)  // (50, 25)
a.lerp(b, 1.0)  // (100, 50)
```

Dùng cho:

- Camera follow animal mượt hơn.
- Velocity đổi hướng mượt hơn.
- UI bar thay đổi mượt.
- Animation nội suy giữa hai vị trí.

Ví dụ camera:

```java
cameraPosition = cameraPosition.lerp(deer.getPosition(), 0.08);
```

Nghĩa là mỗi frame camera tiến 8% về phía deer thay vì nhảy thẳng tới deer.

Ví dụ velocity:

```java
velocity = velocity.lerp(newVelocity, 0.15);
```

Animal đổi hướng mềm hơn.

### equals(), hashCode(), toString()

`equals` và `hashCode` giúp so sánh vector và dùng trong collection.

`toString` giúp debug:

```java
System.out.println(position);
```

Kết quả:

```text
Vector2{x=295.0, y=405.0}
```

Nếu không override `toString`, Java sẽ in dạng khó đọc như:

```text
geometry.Vector2@5acf9800
```

## Bounds

`Bounds` là hình chữ nhật bao quanh một vùng.

File:

```text
src/geometry/Bounds.java
```

Fields:

```java
private final double minX;
private final double minY;
private final double maxX;
private final double maxY;
```

`Bounds` không đại diện cho hồ organic thật. Nó chỉ là hình chữ nhật đơn giản bao quanh shape để check nhanh.

Ví dụ:

```text
Một hồ uốn lượn có thể có bounds:
minX = 350
minY = 180
maxX = 700
maxY = 500
```

### Constructor

```java
public Bounds(double minX, double minY, double maxX, double maxY)
```

Validate:

```java
if (maxX < minX || maxY < minY) {
    throw new IllegalArgumentException(...);
}
```

Nghĩa là không cho tạo bounds ngược.

### getWidth() và getHeight()

```java
public double getWidth()
public double getHeight()
```

Tính kích thước bounds:

```text
width = maxX - minX
height = maxY - minY
```

Dùng trong render lake để tính radius gradient:

```java
double radius = Math.max(bounds.getWidth(), bounds.getHeight()) / 2.0;
```

### getCenter()

```java
public Vector2 getCenter()
```

Trả về tâm của bounds.

Ví dụ:

```java
Bounds bounds = new Bounds(0, 0, 100, 60);
Vector2 center = bounds.getCenter();
```

Kết quả:

```text
center = (50, 30)
```

### contains()

```java
public boolean contains(Vector2 point)
```

Kiểm tra point có nằm trong hình chữ nhật không.

Ví dụ:

```java
Bounds bounds = new Bounds(0, 0, 100, 100);
bounds.contains(new Vector2(50, 50));   // true
bounds.contains(new Vector2(150, 50));  // false
```

Lưu ý quan trọng:

```text
Bounds.contains(point) chỉ check hình chữ nhật.
PolygonShape.contains(point) check đúng hình polygon.
```

Với hồ organic, đừng dùng `bounds.contains` để kết luận point nằm trong hồ. Nó có thể sai ở các góc ngoài hồ nhưng vẫn trong rectangle bao quanh.

### intersects()

```java
public boolean intersects(Bounds other)
```

Kiểm tra hai bounds có giao nhau không.

Dùng được cho:

- Broad-phase collision.
- Kiểm tra vùng render có nằm trong camera không.
- Tối ưu tìm object gần.

Ví dụ:

```java
if (animalBounds.intersects(lake.getShape().getBounds())) {
    // Có khả năng đụng lake, check kỹ hơn sau.
}
```

### expand()

```java
public Bounds expand(double amount)
```

Tạo bounds mới rộng hơn.

Ví dụ:

```java
Bounds expanded = lake.getShape().getBounds().expand(20);
```

Nếu bounds gốc:

```text
minX = 100, minY = 100, maxX = 200, maxY = 200
```

expand 20 thành:

```text
minX = 80, minY = 80, maxX = 220, maxY = 220
```

Dùng để:

- Check object có gần hồ không.
- Tạo vùng margin quanh object.
- Broad-phase collision có buffer.

## PolygonShape

`PolygonShape` đại diện cho một shape đa giác bằng danh sách điểm.

File:

```text
src/geometry/PolygonShape.java
```

Fields:

```java
private final List<Vector2> points;
private final Bounds bounds;
```

`points` là danh sách các điểm của polygon theo thứ tự vòng quanh shape.

Ví dụ một hình tam giác:

```java
List<Vector2> points = new ArrayList<Vector2>();
points.add(new Vector2(0, 0));
points.add(new Vector2(100, 0));
points.add(new Vector2(50, 80));

PolygonShape triangle = new PolygonShape(points);
```

### Constructor

```java
public PolygonShape(List<Vector2> points)
```

Yêu cầu:

```text
points != null
points.size() >= 3
```

Vì một polygon cần ít nhất 3 điểm.

Constructor copy list đầu vào:

```java
this.points = Collections.unmodifiableList(new ArrayList<Vector2>(points));
```

Điều này giúp shape không bị sửa từ bên ngoài sau khi tạo.

Ví dụ:

```java
List<Vector2> points = new ArrayList<Vector2>();
points.add(...);

PolygonShape shape = new PolygonShape(points);
points.clear();
```

`shape` vẫn giữ các điểm cũ, không bị clear theo.

### getPoints()

```java
public List<Vector2> getPoints()
```

Trả về danh sách điểm.

List trả về là unmodifiable list, nghĩa là bên ngoài không thể:

```java
shape.getPoints().add(new Vector2(0, 0));
```

Dùng trong render:

```java
for (Vector2 point : shape.getPoints()) {
    // build Path2D
}
```

Dùng trong Lake:

```java
for (Vector2 point : shape.getPoints()) {
    if (position.distanceTo(point) <= range) {
        return true;
    }
}
```

### getBounds()

```java
public Bounds getBounds()
```

Trả về bounds đã tính sẵn của polygon.

Điều này giúp check nhanh:

```java
if (!bounds.contains(point)) {
    return false;
}
```

Trong `PolygonShape.contains`, bounds được dùng trước để tối ưu.

### getCenter()

```java
public Vector2 getCenter()
```

Tính trung bình tọa độ của tất cả point.

Ví dụ:

```java
Vector2 center = lakeShape.getCenter();
```

Dùng để:

- Đặt position đại diện cho lake.
- Render radial gradient.
- Tìm lake gần animal bằng center.

Lưu ý: Đây là trung bình điểm, không phải centroid hình học chính xác tuyệt đối của polygon. Với project hiện tại, nó đủ tốt.

### contains()

```java
public boolean contains(Vector2 point)
```

Kiểm tra point có nằm trong polygon không.

Method này dùng thuật toán ray casting.

Ý tưởng:

```text
Bắn một tia ngang từ point sang một phía.
Đếm số lần tia cắt cạnh polygon.
Nếu số lần cắt là lẻ -> point nằm trong polygon.
Nếu số lần cắt là chẵn -> point nằm ngoài polygon.
```

Code có bước tối ưu đầu:

```java
if (!bounds.contains(point)) {
    return false;
}
```

Nếu point không nằm trong rectangle bao quanh polygon, chắc chắn không nằm trong polygon. Như vậy không cần kiểm tra từng cạnh.

Dùng trong project:

```java
lake.contains(position)
```

Ví dụ:

```java
if (lake.contains(rockPosition)) {
    // Không spawn rock trong nước.
}
```

### movedBy()

```java
public PolygonShape movedBy(Vector2 offset)
```

Tạo polygon mới bằng cách dời tất cả điểm theo `offset`.

Ví dụ:

```java
PolygonShape moved = lakeShape.movedBy(new Vector2(50, 0));
```

Shape mới giống shape cũ nhưng lệch sang phải 50.

Dùng được nếu sau này có:

- Moving area.
- Preview shape.
- Copy lake template sang vị trí khác.

## OrganicShapeFactory

`OrganicShapeFactory` là utility class để tạo shape tự nhiên.

File:

```text
src/geometry/OrganicShapeFactory.java
```

Class này có private constructor:

```java
private OrganicShapeFactory() {
}
```

Nghĩa là không tạo object:

```java
new OrganicShapeFactory(); // không được
```

Mọi thứ dùng qua static method:

```java
OrganicShapeFactory.createBlob(...)
```

### createBlob()

```java
public static PolygonShape createBlob(
        Vector2 center,
        double radius,
        int pointCount,
        double roughness,
        Random random
)
```

Tạo một polygon gần hình tròn nhưng méo tự nhiên.

Dùng cho:

- Lake shoreline.
- Forest area.
- Grass region.
- Mud patch.
- Hill region.

Parameters:

```text
center      Tâm shape.
radius      Bán kính cơ bản.
pointCount  Số điểm quanh shape.
roughness   Độ méo, từ 0 đến 1.
random      Random source.
```

Validate:

```text
radius > 0
pointCount >= 8
0 <= roughness <= 1
random != null
```

### radius

`radius` càng lớn, shape càng to.

Ví dụ:

```java
radius = 80   // hồ nhỏ
radius = 165  // hồ vừa
radius = 300  // hồ lớn
```

### pointCount

`pointCount` càng cao, shape càng chi tiết.

Ví dụ:

```java
pointCount = 12  // thô, nhìn góc cạnh
pointCount = 40  // ổn cho lake
pointCount = 80  // mượt hơn nhưng nhiều điểm hơn
```

Với Swing/Java2D, khoảng `40 - 60` là hợp lý cho hồ.

### roughness

`roughness` quyết định shape méo bao nhiêu.

```text
0.0  gần như tròn đều
0.1  hơi tự nhiên
0.2  organic đẹp cho hồ
0.35 méo rõ
0.6  rất méo, dễ xấu hoặc nhọn
1.0  cực đoan
```

Gợi ý:

```java
PolygonShape lake = OrganicShapeFactory.createBlob(
        new Vector2(520, 330),
        165,
        54,
        0.22,
        new Random()
);
```

### random

Nếu dùng seed cố định:

```java
Random random = new Random(12);
```

map lần nào cũng giống nhau.

Nếu dùng:

```java
Random random = new Random();
```

map mỗi lần chạy sẽ khác.

### Cách createBlob Hoạt Động

Method chia vòng tròn thành nhiều góc:

```java
double angleStep = Math.PI * 2.0 / pointCount;
```

Mỗi point có một radius riêng:

```java
double radiusOffset = (random.nextDouble() * 2.0 - 1.0) * roughness;
double currentRadius = radius * (1.0 + radiusOffset);
```

Nghĩa là nếu:

```text
radius = 100
roughness = 0.2
```

thì radius thực tế mỗi point nằm khoảng:

```text
80 đến 120
```

Sau đó tính tọa độ:

```java
double x = center.getX() + Math.cos(angle) * currentRadius;
double y = center.getY() + Math.sin(angle) * currentRadius;
```

Cuối cùng gọi `smooth(points)` để làm shape mềm hơn.

### smooth()

```java
private static List<Vector2> smooth(List<Vector2> points)
```

Method này làm mượt các điểm bằng cách trộn:

```text
25% point trước
50% point hiện tại
25% point sau
```

Code:

```java
double x = previous.getX() * 0.25 + current.getX() * 0.5 + next.getX() * 0.25;
double y = previous.getY() * 0.25 + current.getY() * 0.5 + next.getY() * 0.25;
```

Kết quả là bờ hồ bớt gãy góc.

## Ví Dụ Tạo Lake Shape

```java
Random random = new Random(12);

PolygonShape lakeShape = OrganicShapeFactory.createBlob(
        new Vector2(520, 330),
        165,
        54,
        0.22,
        random
);
```

Dùng shape này để tạo lake:

```java
Lake lake = new Lake(
        "lake-1",
        lakeShape.getCenter(),
        lakeShape,
        true,
        2000
);
```

Ý nghĩa:

```text
"lake-1"              id
lakeShape.getCenter() position đại diện
lakeShape             vùng thật của hồ
true                  block movement
2000                  lượng nước
```

## Ví Dụ Render PolygonShape Bằng Java2D

`PolygonShape` không tự render. Renderer/demo sẽ chuyển nó thành `Path2D`.

Ví dụ:

```java
private Path2D toPath(PolygonShape polygonShape) {
    List<Vector2> points = polygonShape.getPoints();
    Path2D path = new Path2D.Double();
    path.moveTo(points.get(0).getX(), points.get(0).getY());

    for (int i = 1; i < points.size(); i++) {
        Vector2 point = points.get(i);
        path.lineTo(point.getX(), point.getY());
    }

    path.closePath();
    return path;
}
```

Sau đó:

```java
g.setPaint(waterGradient);
g.fill(path);
g.draw(path);
```

## Ví Dụ Check Rock Không Spawn Trong Lake

```java
Vector2 rockPosition = new Vector2(400, 300);

if (!lake.getShape().contains(rockPosition)) {
    rocks.add(rockPosition);
}
```

Không nên dùng:

```java
if (!lake.getShape().getBounds().contains(rockPosition)) {
    rocks.add(rockPosition);
}
```

Vì bounds là hình chữ nhật, có thể loại nhầm nhiều vị trí hợp lệ quanh hồ.

## Ví Dụ Animal Di Chuyển Tới Target

```java
Vector2 direction = target.subtract(position).normalize();
Vector2 velocity = direction.scale(speed);
position = position.add(velocity.scale(deltaTime));
```

Giải thích:

```text
target - position      hướng từ animal tới target
normalize()            biến hướng về độ dài 1
scale(speed)           biến hướng thành vận tốc
scale(deltaTime)       biến vận tốc thành quãng đường của frame hiện tại
position.add(...)      cập nhật vị trí
```

## Ví Dụ Herbivore Flee Predator

```java
Vector2 direction = position.subtract(predatorPosition).normalize();
velocity = direction.scale(speed * fleeSpeedMultiplier);
move(deltaTime);
```

Khác với chase:

```java
preyPosition.subtract(position)
```

Flee dùng:

```java
position.subtract(predatorPosition)
```

Vì animal cần chạy ra xa predator.

## Bounds vs PolygonShape

Đây là điểm rất quan trọng.

### Bounds

```text
Nhanh
Dễ tính
Nhưng chỉ là hình chữ nhật
Không chính xác với shape uốn lượn
```

### PolygonShape

```text
Chậm hơn Bounds
Nhưng chính xác theo polygon
Dùng cho contains thật
```

Nên dùng theo quy tắc:

```text
Check nhanh/tối ưu: Bounds
Check đúng object nằm trong hồ/vùng shape: PolygonShape
```

Trong `PolygonShape.contains`, project đã dùng cả hai:

```java
if (!bounds.contains(point)) {
    return false;
}

// Nếu qua bounds, mới ray-casting polygon.
```

Đây là pattern tốt:

```text
Broad phase: Bounds
Narrow phase: Polygon
```

## Common Mistakes

### Gọi method instance như static

Sai:

```java
return geometry.Bounds.contains(point);
```

Vì `contains` không phải static method.

Đúng:

```java
return bounds.contains(point);
```

hoặc:

```java
return shape.contains(point);
```

### Dùng bounds để check hồ

Sai nếu muốn chính xác:

```java
lake.getShape().getBounds().contains(position);
```

Đúng:

```java
lake.getShape().contains(position);
```

### Quên normalize direction

Sai:

```java
velocity = target.subtract(position).scale(speed);
```

Nếu target ở xa, vector rất dài, animal chạy cực nhanh.

Đúng:

```java
velocity = target.subtract(position).normalize().scale(speed);
```

### Nhầm hướng chase và flee

Chase:

```java
Vector2 direction = preyPosition.subtract(position).normalize();
```

Flee:

```java
Vector2 direction = position.subtract(predatorPosition).normalize();
```

Nếu viết ngược, predator sẽ chạy ra xa prey hoặc prey chạy về phía predator.

### Roughness quá cao

Không nên bắt đầu với:

```java
roughness = 0.8;
```

Vì shape dễ méo quá mạnh.

Gợi ý:

```java
roughness = 0.15 đến 0.35
```

## Design Notes

Package `geometry` không nên biết về:

- Animal.
- Plant.
- Lake.
- World.
- Renderer.
- Simulation.

Nó chỉ nên cung cấp toán học và hình học.

Điều này giúp các package khác dùng lại được geometry mà không tạo dependency vòng.

Ví dụ dependency đúng:

```text
entities -> geometry
environment -> geometry
world -> geometry
render/demo -> geometry
simulation -> geometry indirectly through entities/world
```

Không nên có:

```text
geometry -> entities
geometry -> world
geometry -> environment
```

## Khi Nào Cần Mở Rộng Geometry?

Sau này có thể thêm:

```text
CircleShape
LineSegment
GeometryUtils
RectangleShape
PathSmoothing
NoiseGenerator
```

Những thứ có thể hữu ích:

```java
distancePointToSegment(...)
clamp(...)
randomPointInBounds(...)
randomPointInPolygon(...)
```

Đặc biệt `distancePointToSegment` sẽ giúp `Lake.canDrinkFrom` chính xác hơn, vì hiện tại nó chỉ check khoảng cách tới các point của shoreline, chưa check khoảng cách tới cạnh giữa hai point.

## Recommended Usage In This Project

Tạo vị trí:

```java
Vector2 position = new Vector2(100, 200);
```

Di chuyển:

```java
Vector2 direction = target.subtract(position).normalize();
Vector2 velocity = direction.scale(speed);
position = position.add(velocity.scale(deltaTime));
```

Tạo lake organic:

```java
PolygonShape lakeShape = OrganicShapeFactory.createBlob(
        new Vector2(520, 330),
        165,
        54,
        0.22,
        new Random()
);
```

Check điểm nằm trong lake:

```java
boolean inLake = lakeShape.contains(position);
```

Check khoảng cách:

```java
double distance = deer.getPosition().distanceTo(wolf.getPosition());
```

Render polygon:

```java
Path2D path = toPath(lakeShape);
g.fill(path);
```

## Summary

`geometry` là package nền của toàn bộ world 2D.

```text
Vector2             xử lý tọa độ, hướng, vận tốc, khoảng cách.
Bounds              check nhanh bằng rectangle.
PolygonShape        shape tự do chính xác hơn bounds.
OrganicShapeFactory tạo shape tự nhiên cho lake/forest/terrain.
```

Nếu hiểu rõ package này, các phần sau như `Entity`, `Lake`, `World`, `InteractionSystem`, renderer và collision sẽ dễ thiết kế hơn nhiều.
