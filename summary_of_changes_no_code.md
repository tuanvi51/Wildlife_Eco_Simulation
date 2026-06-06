# Tổng Hợp Chi Tiết Các Thay Đổi Và Tính Năng Mới (Không Kèm Mã Nguồn)

Tài liệu này tổng hợp đầy đủ và chi tiết toàn bộ các thay đổi, tính năng mới, cơ chế cân bằng, và các lỗi thuật toán đã được khắc phục trong dự án mô phỏng sinh thái hoang dã. Nội dung được trình bày dưới góc nhìn chức năng và hành vi của hệ thống để teammate dễ dàng nắm bắt mà không bị rối bởi các đoạn mã nguồn.

---

## 1. Cải Tiến Giao Diện Menu Khởi Tạo Mô Phỏng (2 Lớp)
*   **Settings Menu (Lớp 1)**: Tách biệt màn hình cấu hình chung để người dùng thiết lập kích thước bản đồ (`Map Width` và `Map Height`) bằng menu chọn trực quan. Người dùng chọn giữa hai chế độ chạy:
    *   *Default Mode*: Chạy mô phỏng ngay với số lượng thực thể mặc định đã được cân bằng sẵn.
    *   *Advanced Mode*: Mở ra màn hình cấu hình nâng cao để tự cấu hình số lượng thực thể.
*   **Advanced Menu (Lớp 2)**: Chỉ xuất hiện khi chọn chế độ nâng cao. Cung cấp các thanh trượt (slider) chi tiết để người dùng tùy ý điều chỉnh số lượng ban đầu của từng loài động vật (thỏ, nai, sói, voi, hổ, cá), con người (thợ săn) và các yếu tố môi trường (cỏ, cây ăn quả, đá, bụi cây, hồ nước, rừng cây). Có thêm nút quay lại (Back) để điều chỉnh kích thước bản đồ nếu muốn.
*   **Kích thước bản đồ động**: Thế giới mô phỏng sẽ được tạo lập dựa trên đúng kích thước mà người dùng chọn ở menu, thay vì sử dụng kích thước cố định như trước.

---

## 2. Cân Bằng Bản Đồ Và Tạo Địa Hình Thuật Toán (Procedural Terrain)
*   **Bản đồ mặc định tối ưu**: Kích thước bản đồ mặc định được giảm xuống vừa phải (2400x1600) giúp người dùng dễ dàng quan sát toàn bộ diễn biến sinh thái mà không cần di chuyển camera quá xa.
*   **Phân bổ địa hình thông minh (Terrain Footprint)**: Sửa đổi cơ chế sinh hồ nước (Lake) và rừng cây (Forest) tự động. Thay vì chọn vị trí hoàn toàn ngẫu nhiên (dễ dẫn đến việc các hồ nước hoặc cánh rừng đè lên nhau hoặc quá sát nhau), thuật toán mới tính toán khoảng cách an toàn tối thiểu giữa các khu vực địa hình. Nếu bản đồ quá chật, hệ thống sẽ tự động tìm kiếm vị trí có không gian thoáng nhất để đặt địa hình.
*   **Giới hạn tỷ lệ bao phủ**: Giảm tỷ lệ diện tích hồ nước xuống còn khoảng 10% và rừng cây xuống còn 28% diện tích bản đồ để tạo các khoảng không gian di chuyển rộng rãi cho động vật.
*   **Chống tràn biên bản đồ**: Thiết lập vùng đệm an toàn xung quanh rìa bản đồ để các khối địa hình tự nhiên (organic blobs) không bị tràn hoặc cắt cụt thô cứng ở viền ngoài khi chọn kích thước bản đồ nhỏ.

---

## 3. Điều Khiển Camera Và Viewport
*   **Mượt mà và linh hoạt**: Giữ nguyên các thao tác di chuyển camera bằng phím mũi tên hoặc kéo chuột phải, phóng to/thu nhỏ bằng tổ hợp phím điều khiển và cuộn chuột.
*   **Phóng to tại vị trí con trỏ (Zoom at Cursor)**: Nâng cấp thuật toán phóng to/thu nhỏ. Khi người dùng cuộn chuột, camera sẽ di chuyển tiêu điểm hướng về tọa độ con trỏ chuột của người dùng, thay vì luôn luôn bắt buộc phóng to vào tâm bản đồ như trước đây.
*   **Tự động giới hạn biên**: Giới hạn di chuyển của camera được cập nhật tự động tương ứng theo kích thước bản đồ được chọn từ menu cấu hình, ngăn camera trôi ra ngoài vùng không gian mô phỏng.

---

## 4. Hệ Thống Ảnh Hưởng Của Địa Hình Lên Tốc Độ Theo Loài
*   **Tách biệt quản lý**: Toàn bộ quy luật ảnh hưởng của địa hình lên tốc độ di chuyển được quy hoạch tập trung vào một hệ thống riêng biệt, giúp mã nguồn sạch đẹp hơn.
*   **Tác động của Rừng cây (Forest)**: 
    *   *Thỏ*: Được tăng mạnh tốc độ di chuyển khi ở trong rừng do kích thước nhỏ nhắn dễ luồn lách.
    *   *Thú ăn cỏ khác (Nai, Voi)*: Được tăng nhẹ tốc độ.
    *   *Thú săn mồi (Hổ, Sói) và Thợ săn*: Bị giảm tốc độ di chuyển đáng kể do cây cối rậm rạp cản trở khả năng săn bắt và chạy nhanh.
*   **Tác động của Thảo nguyên (Grassland)**:
    *   *Thú săn mồi và Thợ săn*: Có lợi thế tăng tốc độ tối đa để rượt đuổi mục tiêu trên địa hình bằng phẳng.
    *   *Thỏ*: Bị giảm tốc độ nhẹ so với lúc ở trong rừng.
*   **Đồng bộ hành vi di chuyển**: Hệ số tốc độ địa hình được áp dụng đồng bộ vào mọi hành vi di chuyển của động vật, bao gồm: đi dạo lang thang, di chuyển tìm kiếm thức ăn/nước uống, thú săn mồi đuổi bắt, và thú ăn cỏ chạy trốn.

---

## 5. Cơ Chế Thú Ăn Cỏ Chạy Vào Rừng Trú Ẩn Khi Bị Săn
*   **Chủ động tìm nơi trú ẩn**: Khi bị thú săn mồi truy đuổi, thay vì chỉ chạy theo hướng ngược lại một cách máy móc, thú ăn cỏ trên cạn sẽ quét tìm các khu rừng gần đó.
*   **Thuật toán chọn rừng tối ưu**: Con vật sẽ chọn cánh rừng thỏa mãn hai điều kiện tốt nhất: gần vị trí của nó nhất để nhanh chóng chạy vào, và xa hướng di chuyển của kẻ đi săn nhất.
*   **Tận dụng lợi thế tốc độ**: Khi chạy vào rừng, thú ăn cỏ sẽ nhận được bonus tăng tốc độ, đồng thời kẻ săn mồi bám đuổi phía sau sẽ bị làm chậm tốc độ do địa hình rừng, giúp thú ăn cỏ tăng tỷ lệ trốn thoát thành công.
*   **Loại trừ sinh vật nước**: Cơ chế này không áp dụng cho cá hoặc các sinh vật chỉ di chuyển dưới nước.

---

## 6. Bộ Nhớ Nguồn Nước (Water Memory)
*   **Ghi nhớ nguồn nước**: Động vật khi uống nước tại bất kỳ hồ nước nào sẽ tự động ghi nhớ tọa độ mép nước gần nhất mà nó vừa tiếp xúc.
*   **Tìm nước thông minh**: Khi khát nước nhưng hồ nước nằm ngoài tầm nhìn hiện tại, thay vì đi lang thang ngẫu nhiên vô định để tìm hồ nước mới, động vật sẽ chủ động di chuyển thẳng về vị trí hồ nước cũ đã ghi nhớ trong bộ não của nó.
*   **Tự động xóa kẹt**: Nếu vị trí hồ nước cũ đã bị chặn hoặc biến mất do hạn hán, động vật sẽ tự động xóa trí nhớ về vị trí đó để tránh việc bị kẹt di chuyển vĩnh viễn tại một điểm.

---

## 7. Khắc Phục Tình Trạng Bùng Nổ Số Lượng Cá
*   **Kiểm soát số lượng**: Vì cá trong hồ không có thiên địch tự nhiên nào ngoài thợ săn (thú săn mồi trên cạn không thể xuống hồ), số lượng cá trước đây tăng trưởng quá nhanh gây quá tải hệ thống (lag).
*   **Cân bằng sinh sản**:
    *   Giảm số lượng cá spawn ban đầu xuống tối thiểu (mặc định là 2 con).
    *   Tăng chu kỳ chờ sinh sản của cá lên mức rất dài (360 giây).
    *   Rút ngắn khung thời gian có thể sinh sản của cá xuống cực ngắn (chỉ còn 4 giây).
    *   Giới hạn nghiêm ngặt mỗi lần sinh sản cá chỉ đẻ đúng 1 con non duy nhất.
    *   Giới hạn số lượng cá tối đa có thể chọn trong Advanced Menu là 40 con.

---

## 8. Thanh Công Cụ Sinh Thực Thể Thủ Công (Creative Toolbar)
*   **Thao tác nhanh trên màn hình**: Khi bước vào mô phỏng, một thanh công cụ nằm ở phía trên cùng giữa màn hình sẽ hiển thị các nút biểu tượng của các loài động vật và thực thể môi trường.
*   **Chế độ Click-to-Spawn**: Người dùng nhấp chọn một loại thực thể trên thanh công cụ (nút chọn sẽ sáng lên màu vàng để báo hiệu), sau đó click chuột trái vào bất kỳ vị trí nào trên bản đồ để sinh ngay thực thể đó tại tọa độ vừa click.
*   **Sinh thực thể liên tục**: Người dùng có thể nhấn giữ chuột và click liên tục để tạo ra số lượng lớn thực thể một cách nhanh chóng nhằm mục đích thử nghiệm sinh thái. Các thực thể sinh thủ công có mã định danh riêng biệt để dễ dàng theo dõi.

---

## 9. Chu Kỳ Ngày & Đêm Sinh Học (Day/Night Cycle)
*   **Luân chuyển tự động**: Bản đồ mô phỏng tự động luân chuyển ngày và đêm liên tục theo chu kỳ thời gian thực kéo dài 90 giây (60 giây đầu là ban ngày, 30 giây sau là ban đêm).
*   **Ảnh hưởng lên Tầm nhìn (Vision Range)**:
    *   *Loài ăn ngày (Diurnal - Thỏ, Nai, Voi)*: Khi đêm xuống, tầm nhìn thực tế của chúng bị giảm đi 50% do bóng tối cản trở.
    *   *Loài ăn đêm (Nocturnal - Hổ, Sói) và Thợ săn*: Giữ nguyên 100% tầm nhìn xuyên suốt đêm tối, tạo lợi thế đi săn vượt trội vào ban đêm.
*   **Nhịp sinh học ngủ nghỉ (Biological Sleep Phase)**:
    *   Thú ăn ngày có xu hướng muốn ngủ sâu (trạng thái Rest) vào ban đêm.
    *   Thú ăn đêm có xu hướng đi ngủ vào ban ngày và hoạt động cực kỳ tích cực vào ban đêm.
    *   Trong pha ngủ sinh học của loài, điểm ưu tiên hành vi đi ngủ được cộng thêm một lượng rất lớn (+3000 điểm) và động vật dễ buồn ngủ hơn nhiều (chỉ cần năng lượng giảm xuống dưới 70% là sẽ tìm chỗ ngủ, thay vì phải đợi kiệt quệ dưới 15% như lúc bình thường).

---

## 10. Sửa Lỗi Hồi Chiêu Tấn Công (Combat Cooldown Reset)
*   **Nguyên nhân lỗi cũ**: Thời gian hồi chiêu tấn công của thú săn mồi được lưu trữ cục bộ ngay trong trạng thái tấn công (`AttackState`). Khi thú săn mồi rượt đuổi và khoảng cách dao động liên tục quanh tầm đánh, trạng thái AI bị hủy và khởi tạo lại liên tục, dẫn đến việc bộ đếm hồi chiêu bị reset về 0 mỗi khung hình. Thú săn mồi có thể cắn liên hoàn mỗi frame gây sát thương cực lớn bất thường.
*   **Giải pháp khắc phục**: Di chuyển bộ đếm hồi chiêu tấn công về lưu trữ lâu dài tại bản thân thực thể động vật (`Animal`). Bộ đếm này được cập nhật trừ dần liên tục theo thời gian thực của game. Trạng thái tấn công chỉ truy vấn và ghi nhận hồi chiêu trực tiếp từ thực thể, đảm bảo giãn cách đòn đánh đúng theo tốc độ tấn công được thiết kế của loài.

---

## 11. Sửa Lỗi Dao Động Trạng Thái Ngủ / Chạy Trốn (Rest <-> Flee Oscillation)
*   **Nguyên nhân lỗi cũ**: Động vật đang ngủ nhưng phát hiện kẻ săn mồi ở rất xa (vừa chạm rìa tầm nhìn) sẽ bật dậy chạy trốn (`FleeState`). Tuy nhiên, do kẻ săn mồi ở quá xa (nằm ngoài khoảng cách an toàn thoát chạy trốn), động vật ngay lập tức thoát trạng thái chạy trốn chuyển sang đi dạo (`WanderState`) hoặc quay lại đi ngủ tiếp (`RestState`), tạo thành vòng lặp bật dậy - đi ngủ liên tục mỗi giây.
*   **Giải pháp khắc phục**: Thiết lập vùng nguy hiểm thực tế để kích hoạt phản xạ chạy trốn. Khoảng cách này nhỏ hơn nhiều so với tầm nhìn tối đa và thay đổi linh hoạt theo trạng thái đói (khi đói động vật sẽ liều lĩnh hơn và khoảng cách nguy hiểm thu hẹp lại). Động vật đang ngủ chỉ bị đánh thức để chạy trốn khi kẻ săn mồi thực sự bước vào vùng nguy hiểm sát sườn này.
*   **Khoảng cách trễ an toàn (Hysteresis)**: Khi chạy trốn, động vật sẽ chỉ dừng lại khi khoảng cách với kẻ săn mồi lớn hơn hẳn 25% so với tầm kích hoạt chạy trốn ban đầu, đảm bảo nó đã thực sự an toàn và không bị dao động trạng thái.

---

## 12. Cải Tiến Khóa Trạng Thái Kiệt Sức (Rest Lock Alignment)
*   **Nguyên nhân lỗi cũ**: Khi động vật đi ngủ, một chiếc khóa trạng thái nghỉ ngơi (`REST_CHAIN`) được thiết lập để giữ nó nằm yên. Tuy nhiên, khi kết thúc pha ngủ sinh học (trời sáng đối với thú ăn ngày), lớp Chiến thuật AI tự động phá khóa này để gọi thú dậy, trong khi con vật vẫn đang kiệt sức (thể lực dưới 50%) và lớp Trạng thái AI muốn nó ngủ tiếp. Sự xung đột này khiến động vật bị giật lag và đứng im đổi trạng thái liên tục.
*   **Giải pháp khắc phục**: Đồng bộ hoàn toàn điều kiện mở khóa trạng thái ngủ giữa lớp Chiến thuật AI và lớp Trạng thái AI. Động vật bị kiệt sức sẽ tiếp tục ngủ sâu và giữ khóa trạng thái ngủ ngay cả khi pha ngủ sinh học kết thúc. Nó chỉ thức dậy khi hết pha ngủ sinh học VÀ không bị kiệt sức, hoặc khi đã hồi phục hoàn toàn cả thể lực và năng lượng đạt trên 95%.

---

## 13. Sửa Lỗi Tránh Vật Cản Lớn (Steering Obstacle Avoidance)
*   **Nguyên nhân lỗi cũ**: Khi động vật di chuyển đối mặt với các chướng ngại vật tĩnh có kích thước lớn (như các tảng đá khổng lồ trên bản đồ), lực né tránh sinh ra lực vuông góc đẩy con vật sang một bên, nhưng lực quán tính di chuyển vẫn kéo nó về phía trước, dẫn đến việc con vật bị kẹt góc vĩnh viễn hoặc bị rung giật vật lý liên tục tại mép vật cản.
*   **Giải pháp khắc phục**: Cải tiến thuật toán tránh vật cản bằng mô hình cảm biến kép trái và phải (Left & Right Probes) giống như hai chiếc ăng-ten quét đường phía trước. Khi phát hiện vật cản lớn, thuật toán sẽ kiểm tra khoảng cách từ vật cản đến hai cảm biến này. Bên nào có khoảng cách lớn hơn nghĩa là hướng đi thoáng hơn, lực né tránh sẽ kéo con vật rẽ hẳn sang bên đó một cách mượt mà, giải quyết dứt điểm lỗi kẹt góc và rung lắc.

---

## 14. Các Cơ Chế Nền Tảng Cốt Lõi Được Giữ Nguyên
*   **Săn mồi theo bầy**: Thú săn mồi cùng loài chia sẻ tầm nhìn và thông tin mục tiêu với nhau để tổ chức vây bắt con mồi hiệu quả hơn.
*   **Sát thương phản hồi**: Khi bị tấn công, con mồi có cơ hội gây sát thương phản hồi ngược lại kẻ đi săn dựa trên tương quan sức mạnh và thể trạng của hai bên.
*   **Giới hạn di chuyển theo địa hình**: Hồ nước chỉ cho phép cá bơi lội và chặn tuyệt đối các động vật trên cạn. Bụi cây rậm rạp ngăn chặn chọn lọc các động vật có kích thước lớn đi qua.
*   **Xác động vật phân hủy**: Khi động vật chết đi, xác của chúng trở thành nguồn thức ăn có sẵn (corpse) cho các loài thú ăn thịt mà không cần đi săn.
*   **Thuật toán nhường đường**: Khi các thực thể di chuyển chồng chéo hoặc chen chúc nhau, các loài có cấp bậc nhỏ hơn sẽ chủ động né sang một bên nhường đường cho thực thể lớn hơn để tránh ùn tắc di chuyển.

---

## 15. Khắc Phục Lỗi Tự Vệ Của Con Non Và Sự Gián Đoạn Của Giấc Ngủ Sinh Học
*   **Cơ chế tự vệ độc lập của con non (Follower Self-Defense & Sleep Recovery)**:
    *   *Lỗi cũ*: Khi động vật con hoặc thành viên đàn bị kẻ săn mồi tấn công, do cơ chế đồng bộ cứng với con đầu đàn nên chúng không tự thực hiện hành vi chạy trốn, dẫn đến việc đứng im tại chỗ chịu cắn. Nếu con non bị kiệt sức và đi ngủ để hồi thể lực, nó cũng bị kẹt ngủ vĩnh viễn và không thể tự tỉnh dậy.
    *   *Giải pháp*: Cải tiến logic để con non/thành viên đàn có quyền tự chủ thực thi hành vi chạy trốn và ngủ hồi phục khi cần thiết. Chúng sẽ tự vệ linh hoạt để thoát khỏi nguy hiểm và tự động tỉnh dậy ngay khi thể lực/năng lượng sạc đầy để tiếp tục đi theo đàn.
*   **Ngăn giấc ngủ sinh học cắt ngang việc đi săn/tìm nước (Biological Sleep Interruption)**:
    *   *Lỗi cũ*: Khi động vật đang tích cực đi tìm thức ăn hoặc nguồn nước uống, nếu chu kỳ ngày/đêm chuyển sang pha ngủ sinh học của loài đó, con vật sẽ đột ngột lăn ra ngủ bất kể nó đang rượt đuổi con mồi hay đi tìm hồ nước. Nó sẽ ngủ lịm đi và chỉ tỉnh dậy khi đói/khát chạm ngưỡng nguy kịch 90%.
    *   *Giải pháp*: Khóa giấc ngủ sinh học khi động vật đang trong chuỗi hành vi khẩn cấp (đi săn, kiếm ăn, tìm nước, chạy trốn) và chưa bị kiệt sức hoàn toàn. Động vật sẽ tiếp tục hoàn thành mục tiêu kiếm ăn/uống nước của mình để giảm cơn đói khát xuống mức an toàn, sau đó mới tự giác đi ngủ bình yên theo chu kỳ sinh học.

