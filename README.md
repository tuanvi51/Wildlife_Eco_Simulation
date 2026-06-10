# OOP Wildlife Eco Simulation 🌿🐺🐇🐯🐘🐟🤠

Dự án mô phỏng hệ sinh thái hoang dã thời gian thực bằng **Java + JavaFX**. Đây là bài tập lớn thể hiện áp dụng các nguyên lý lập trình hướng đối tượng (OOP) thông qua kế thừa, đa hình, State Pattern, Strategy Pattern, Utility AI, mô phỏng va chạm vật lý, địa hình đa dạng, và các thuật toán hiển thị nâng cao.

---

## 🌟 Các Tính Năng Nổi Bật Mới Được Nâng Cấp

### 1. 🎨 Ba Chế Độ Đồ Họa Cực Kỳ Sắc Nét (Graphic Modes)
Người dùng dễ dàng chuyển đổi chế độ đồ họa thông qua ComboBox được thiết kế theo phong cách Glassmorphism tại Menu chính:
*   **Basic Shapes (Đồ họa cơ bản)**: Tối giản hóa thế giới thành các hình khối 2D phẳng (Tròn cho thú ăn cỏ & cá, Vuông cho thú săn mồi & thợ săn) kèm các vạch chỉ hướng di chuyển. Màu sắc quy chuẩn: Thỏ (Xanh lá), Sói (Đỏ), Hổ (Cam), Hươu (Nâu), Voi (Xám), Thợ săn (Tím), Cá (Neon Cyan).
*   **Stylized 2D Vector (Cách điệu cao cấp - Mặc định)**: Sử dụng thuật toán vẽ vector thủ công tỉ mỉ với mô hình **Đầu + Thân** độc đáo giúp nhận diện hình dáng đặc trưng của từng loài từ góc nhìn trên cao xuống (đôi tai thỏ, đuôi sói vẫy tự nhiên, sọc hổ vằn oai vệ, tai quạt voi khổng lồ, sừng hươu phân nhánh, vành mũ thợ săn có lông vũ đỏ).
*   **Sprite Animation (Hoạt ảnh Sprite Pixel Art)**: Tải và giải mã 7 bộ tệp Sprite Sheets khác nhau. Sử dụng thuật toán loại bỏ màu nền trắng (White-keying) và bo viền 2% để nhân vật hiển thị hòa hợp vào thảm rừng. Hoạt ảnh chuyển động theo trạng thái của AI (Đi/Chạy, Ăn/Uống, Nằm ngủ) kèm ràng buộc **luôn đứng thẳng** và tự động lật ngang đối xứng khi di chuyển sang trái.

### 2. 🌌 Hệ Sinh Thái & Hoạt Ảnh Môi Trường Sống Động
*   **Hoạt ảnh gió thổi & cây cối**: Cây táo, bụi cỏ và tảo biển dưới lòng hồ tự động đung đưa cành lá theo các tần số sin khác nhau. Thỉnh thoảng có các vệt gió trắng mờ quét qua bản đồ.
*   **Gợn sóng nước hồ**: Mặt hồ tự động phát sinh các gợn sóng lan tỏa tròn mờ nhạt từ tâm rồi tan biến theo nhịp.
*   **Hiệu ứng tia nắng & Đom đóm ban đêm**: Ban ngày có tia nắng lung linh rọi xuống qua tán lá rừng. Khi hoàng hôn buông xuống, màn đêm bao phủ với **40 chú đom đóm phát sáng** bay dạt tự do và nhấp nháy phát quang huyền ảo.
*   **Menu động cao cấp (Ambient Background Menu)**: Menu khởi đầu được thiết kế hiệu ứng Glassmorphism phủ mờ, đổ bóng chiều sâu. Nền menu có bóng cây rừng đung đưa, lá rơi xoay tròn lãng mạn và đom đóm lấp lánh (được clamp giá trị chặn lỗi âm opacity).

### 3. 👆 Tương Tác 3D Trực Quan & HUD Canvas
*   **Inspect & Raycast trong 3D**: Người dùng có thể xoay camera 3D và click chuột trực tiếp để chọn thú, cá bơi dưới nước, bia mộ động vật đã khuất, hoặc cây cối, đá, bụi cây.
*   **Highlight Vòng Tròn Vàng (Selection Ring)**: Một vòng tròn vàng phát sáng xuất hiện dưới chân thực thể được chọn trong cả 2D và 3D để phản hồi trực quan.
*   **Transparent HUD Overlay**: Màn hình hiển thị chi tiết chỉ số thực thể (HP, Hunger, Thirst, Energy, Strength) và tích hợp nút bấm **"Delete Entity"** hoạt động hoàn hảo ở cả hai chế độ xem.

### 4. 🎵 Hệ Thống Âm Thanh Sinh Thái Thông Minh (Sound Design)
Tích hợp 8 loại âm thanh sinh động (BGM rừng xanh, tiếng hổ gầm, sói hú, thỏ nhai cỏ, cá sủi bọt, voi gầm, thợ săn bắn súng) đi kèm thuật toán tối ưu hóa:
*   **Âm thanh cục bộ (Selected SFX)**: Tiếng nhai cỏ, gầm rú, sủi bọt hay tiếng súng thợ săn chỉ phát ra khi người dùng **đang click chọn (Inspect) thực thể đó**. Giúp loại bỏ hoàn toàn hiện tượng ô nhiễm tiếng ồn khi bản đồ có hàng trăm con vật.
*   **Ngăn chặn nghẽn âm thanh**: Giới hạn khoảng phát tối thiểu (cooldown 80ms-150ms) giữa các âm thanh cùng loại để tránh lỗi treo Driver CoreAudio trên macOS.

---

## 📂 Cấu Trúc Thư Mục Source Code

```text
src/
├── ai/                  # Máy trạng thái hữu hạn (FSM) và hành vi AI
│   ├── behavior/         # Tính toán lực lái (Steering) và chấm điểm Utility AI
│   ├── state/            # State Pattern: wander, flee, chase, attack, eat, drink, rest...
│   └── strategy/         # Strategy Pattern định hình phong cách sống loài thú
├── config/               # Các tham số cấu hình hệ thống và chỉ số loài vật
├── core/                 # Entry point JavaFX, Game Loop và Spawner
├── entities/             # Các lớp thực thể trong game
│   ├── animals/          # Thỏ, Sói, Hươu, Voi, Hổ, Cá, Thợ săn
│   ├── interfaces/       # Các interface giao tiếp (Edible, Interactable)
│   └── plants/           # Thực vật: cỏ nền, tảo hồ, cây táo
├── environment/          # Các thực thể môi trường (Lake, Rock, Bush, Terrain Zone)
├── geometry/             # Hình học Vector2, Polygon và các phép tính va chạm
├── simulation/           # Công cụ mô phỏng chính, Spatial Hash Grid tối ưu va chạm
├── util/                 # Logger và trình quản lý âm thanh SoundManager
├── view/                 # Công cụ kết xuất 2D (FXRenderer) và 3D (FXEnvironment3DRenderer)
└── world/                # Mô hình thế giới World chứa thực thể
```

---

## 🛠️ Yêu Cầu Môi Trường & Hướng Dẫn Cài Đặt

### 1. Yêu cầu tối thiểu
*   **JDK 17+** (Khuyên dùng JDK 21 hoặc mới hơn để tương thích tốt nhất).
*   **JavaFX SDK 26.0.1** (Đã cấu hình mặc định trỏ vào `/Users/mars/Downloads/javafx-sdk-26.0.1/lib`).

### 2. Thiết lập VS Code Local (Tạo thủ công trong thư mục `.vscode/`)

**Tệp tin `.vscode/settings.json`**:
```json
{
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "bin",
  "java.project.referencedLibraries": [
    "/Users/mars/Downloads/javafx-sdk-26.0.1/lib/*.jar"
  ]
}
```

**Tệp tin `.vscode/launch.json`**:
```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Run Wildlife Eco Simulation",
      "request": "launch",
      "mainClass": "core.FXGameLoop",
      "vmArgs": "--enable-native-access=javafx.graphics --module-path /Users/mars/Downloads/javafx-sdk-26.0.1/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media"
    }
  ]
}
```

---

## 🚀 Hướng Dẫn Biên Dịch & Khởi Chạy Bằng Terminal (macOS/zsh)

Bạn có thể tự động dọn dẹp, biên dịch, copy tài nguyên âm thanh/hình ảnh và khởi chạy ứng dụng trực tiếp bằng tập lệnh Bash đi kèm:

```bash
chmod +x run_macos.sh
./run_macos.sh
```

## 🚀 Hướng Dẫn Biên Dịch & Khởi Chạy Bằng Terminal (Windows/PowerShell)

Chạy các lệnh sau từ thư mục gốc project. `javafx.media` là bắt buộc vì project có `SoundManager`.

```powershell
javac --% --module-path D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media -d bin @sources.txt
```

```powershell
java --enable-native-access=javafx.graphics --module-path "D:/sv_it/kiencode/oop/javafx-sdk-25.0.3/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media -cp bin core.FXGameLoop
```

Tài nguyên trong `src/images` và `src/sounds` được loader tự fallback khi chạy bằng `-cp bin`, nên không cần copy thủ công vào `bin`.

---

## 🎮 Các Phím Điều Khiển Trong Trò Chơi

*   `[D]`: Bật/Tắt hiển thị bảng thông tin kỹ thuật debug (Debug Overlay).
*   `[R]`: Quay trở lại Menu chính để cấu hình lại số lượng cá thể và tải lại màn chơi mới.
*   **Click chuột trái vào thực thể**: inspect (chọn) thực thể để xem vòng tròn highlight vàng, nghe âm thanh cá nhân và xem panel thông số chi tiết kèm nút **Delete**.
*   **Click chuột trái vào vùng đất trống**: bỏ chọn thực thể.
*   **Click chuột phải & Kéo (chế độ 3D)**: xoay góc nhìn camera xung quanh bản đồ.
*   **Scroll chuột**: thu nhỏ/phóng to góc nhìn (zoom in/out).
