# View Package 🎨🖥️

Package `view` chịu trách nhiệm hiển thị trạng thái trực quan của thế giới mô phỏng ra màn hình thông qua giao diện đồ họa **JavaFX**.

Mục tiêu thiết kế của package này là áp dụng nguyên lý tách biệt hiển thị (Separation of Concerns). Toàn bộ dữ liệu logic mô phỏng nằm ở thế giới ảo (`World`) được chiếu vẽ trực quan lên Canvas đồ họa mà không làm thay đổi hay can thiệp vào logic tính toán vật lý/AI.

## 📂 Thành phần package

```text
view/
  └── FXRenderer.java       # Bộ dựng hình đồ họa sử dụng GraphicsContext của JavaFX
```

---

## 🎨 Cơ chế Vẽ và hiển thị của FXRenderer

Lớp [`FXRenderer.java`](file:///D:/OOP/Prj/OOP_Wildlife_Eco_Simulation/src/view/FXRenderer.java) vẽ trực tiếp lên đối tượng `javafx.scene.canvas.Canvas` thông qua bộ ngữ cảnh đồ họa `GraphicsContext`.

### 1. Phân tầng dựng hình (Render Layering)
Để tránh các đối tượng đè lên nhau gây mất thẩm mỹ hoặc sai lệch hình ảnh, hệ thống thực hiện vẽ theo thứ tự từ dưới lên trên (phân tầng layer):

1.  **Nền đất**: Xóa toàn bộ màn hình và phủ một lớp màu cỏ nền (`BG_COLOR` - Màu xanh lá cây mượt mà).
2.  **Vùng địa hình (Terrain Zones)**: Vẽ các vùng đa giác tự do đại diện cho Rừng cây (`FOREST_COLOR` - Xanh rêu mờ) và Bùn lầy (`MUD_COLOR` - Nâu đất mờ).
3.  **Hồ nước (Lakes)**: Vẽ đa giác hồ nước uốn lượn với tông màu xanh dương đậm (`LAKE_FILL`) kèm viền sáng nhạt (`LAKE_STROKE`).
4.  **Thực vật (Plants)**:
    *   *Cỏ*: Vẽ dạng hình tròn màu xanh lục tươi nhỏ.
    *   *Cây ăn quả*: Vẽ chi tiết thân cây hình chữ nhật nâu, tán cây tròn và các chấm quả chín màu cam.
5.  **Vật cản (Obstacles - Rocks)**: Vẽ các tảng đá bầu dục màu xám có đổ viền nổi 3D.
6.  **Xác thú chết (Dead Animals / Corpses)**: Vẽ các hình tròn đỏ sẫm để thu hút động vật ăn thịt tiến lại gần tiêu thụ.
7.  **Động vật sống (Animals)**:
    *   Vẽ vòng tròn màu đại diện riêng cho từng loài (Sói: Đỏ cam; Thỏ: Xanh nhạt; Nai: Cam đất; Voi: Xám rêu).
    *   Có viền bao quanh rõ nét.
    *   Nếu cờ `showDebug` bật, hệ thống vẽ tên loài vật kèm trạng thái hiện tại (Ví dụ: `Deer-1 [SEEKING_WATER]`) ngay phía trên đầu con thú.

---

### 2. Quản lý Camera & Tỷ lệ hiển thị (Zooming)
Hệ thống hiển thị hỗ trợ tính năng phóng to / thu nhỏ bản đồ bằng cách lưu trữ/phục hồi trạng thái ma trận biến đổi của `GraphicsContext`:

```java
// Bắt đầu áp dụng ma trận scale của Camera
gc.save();
gc.scale(viewScale, viewScale);

// --- Thực hiện vẽ toàn bộ bản đồ và các thực thể ---
// ...

// Phục hồi lại ma trận mặc định trước khi vẽ các thành phần HUD cố định
gc.restore();
```

Việc gọi `gc.restore()` cực kỳ quan trọng, đảm bảo bảng thông tin HUD và phím tắt điều khiển luôn cố định ở góc màn hình chứ không bị phóng to, thu nhỏ hay di chuyển theo Camera mô phỏng.

---

### 3. Bảng điều khiển Debug HUD (Heads-Up Display)
Khi chế độ Debug được kích hoạt (Phím `[D]`), một bảng điều khiển mờ bán trong suốt (Semi-transparent black overlay) sẽ xuất hiện ở góc trái màn hình:
*   Hiển thị thống kê số lượng động vật sống (`Animals`).
*   Hiển thị số lượng thực vật hiện có (`Plants`).
*   Hiển thị số lượng xác thú phân hủy (`Corpses`).
*   Gợi ý phím tắt tương tác (`Controls: [Z] Zoom | [D] Toggle Debug`).
