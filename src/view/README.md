# Package `view`

Chứa phần render JavaFX.

## Class chính

- `FXRenderer`: vẽ terrain, lake, plants, rocks, animals, HUD và debug overlay.
- `FXEnvironment3DRenderer`: dựng sandbox 3D bằng JavaFX `SubScene`, bao gồm map mặt đất, map dưới nước, camera, zoom, fit, day/night, model động vật và các hiệu ứng môi trường.
- `Camera`: camera 2D dùng cho renderer top-down.
- `SimpleObjModelLoader`: loader đơn giản cho asset `.obj` nếu cần nạp mesh ngoài vào view.

## Dự án render 3D

Phần 3D nằm chủ yếu trong `FXEnvironment3DRenderer`. Mục tiêu của renderer này là biểu diễn cùng một trạng thái simulation từ `World` nhưng dưới dạng sandbox 3D: có mặt đất, rừng, hồ, đá, bụi cây, động vật, hunter, corpse, map dưới nước và chu kỳ ngày/đêm. Renderer chỉ đọc dữ liệu model/simulation; các hành vi như di chuyển, ăn, uống, săn mồi, chết hoặc spawn vẫn thuộc về logic ngoài `view`.

### Kiến trúc scene graph

Renderer dùng JavaFX 3D với một `SubScene` riêng để tách world 3D khỏi UI overlay. Scene graph được chia thành nhiều root nhỏ để dễ cập nhật và tránh rebuild toàn bộ:

- `sceneRoot`: root tổng của scene 3D.
- `atmosphereRoot`: nền trời, mặt trời/mặt trăng và star sky khi ban đêm.
- `cameraOrbit`: group chứa camera yaw/pitch/distance, dùng để xoay và fit camera quanh map.
- `worldRoot`: group scale theo tỉ lệ map 3D, chứa toàn bộ nội dung sandbox.
- `environmentRoot`: ground, cliff, forest zone, lake, rock, bush và các object tĩnh.
- `plantRoot`: cây và thực vật surface, được tách riêng để đồng bộ theo nhịp riêng.
- `entityRoot`: động vật, hunter, fish, algae và corpse.

Cách chia này giúp renderer chỉ clear/rebuild những phần thật sự thay đổi, còn entity runtime được cập nhật bằng transform trên node sẵn có.

### Camera, zoom, fit và pan

Camera 3D là `PerspectiveCamera`. Người dùng có thể xoay bằng chuột, zoom bằng scroll/slider/nút `+` `-`, fit bằng nút `Fit`, và pan bằng arrow keys.

- `Fit` đưa camera về góc nhìn bao quát toàn bộ content sandbox, không zoom quá xa so với nhu cầu nhìn thấy map.
- Zoom slider map từ phần trăm UI sang `fieldOfView` và camera distance, giúp zoom có cảm giác mượt hơn.
- Arrow keys dùng pan theo hướng màn hình thông qua `moveCameraScreen`, không còn bị clamp theo bounding box của trạng thái zoom-out. Khi zoom sâu vào rìa map, camera vẫn có thể trỏ đúng điểm ở góc/rìa sandbox.
- `Surface` đưa người dùng từ underwater map quay lại surface map.
- Camera reset/fit vẫn giữ behavior ổn định: recenter vào sandbox, đặt pitch/yaw hợp lý, sau đó áp dụng zoom mặc định.

### Surface map

Surface map là bản 3D của map 2D top-down. Tỉ lệ đặt object đã được chỉnh để cảm giác khoảng cách giữa động vật, cây, hồ, rừng và đá gần với map 2D hơn, tránh việc map 3D nhìn quá chật chội.

Các thành phần chính:

- Ground và cliff mesh: tạo cảm giác sandbox có độ dày, không chỉ là một plane phẳng.
- Grass terrain: dùng texture procedural để mặt đất có chi tiết cỏ.
- Forest zone: dựng theo polygon forest từ world, dùng material riêng để phân biệt thảm rừng với cỏ thường.
- Lake mesh: dựng theo polygon hồ, có material nước và highlight nhẹ.
- Rock, tree, bush, grass tuft: object môi trường low-poly.
- Bush đã được chỉnh lại để nhô cao hơn, có nhiều lớp lá hơn và không bị dẹp/mỏng hoặc render lệch so với thảm cỏ.

Surface environment chỉ rebuild khi world hoặc số lượng terrain/lake/rock/bush thay đổi. Cây/thực vật surface được sync theo nhịp riêng để giảm chi phí mỗi frame.

### Underwater map

Khi click vào hồ, renderer chuyển sang underwater mode cho đúng hồ đó. Underwater map không phải world mới, mà là view 3D riêng của cùng dữ liệu hồ:

- `activeUnderwaterLake` giữ hồ đang được xem.
- Nền đáy hồ dùng sediment mesh/material riêng.
- Fish và algae được convert sang tọa độ local quanh tâm hồ.
- Bubble, sediment rock và màu nền underwater giúp phân biệt rõ với surface map.
- Khi thoát underwater, các node runtime của fish/algae/corpse dưới nước được clear hoặc ẩn đúng trạng thái.

Fish chết trong underwater map dùng fish dead corpse model riêng, không dùng chung corpse model của động vật trên cạn.

### Entity render states

Mỗi loại entity có render-state cache riêng thay vì tạo node mới mỗi frame:

- `rabbitRenderStates`
- `deerRenderStates`
- `elephantRenderStates`
- `wolfRenderStates`
- `tigerRenderStates`
- `hunterRenderStates`
- `fishRenderStates`
- `algaeRenderStates`
- `corpseRenderStates`

Render state chứa `Group`, các body part quan trọng, motion state và metadata cần cho animation. Update loop chỉ thay đổi translate/rotate/scale/opacity/visibility. Entity biến mất khỏi world thì state tương ứng mới được remove.

### Model động vật và animation

Model hiện tại là low-poly procedural bằng JavaFX primitives, ưu tiên nhẹ và dễ kiểm soát hơn asset nặng. Các loài chính gồm rabbit, deer, elephant, wolf, tiger, fish và hunter.

Animation được điều khiển theo state của simulation:

- Di chuyển: dùng `SurfaceMotionState` để smooth vị trí, yaw và gait.
- Chân: quadruped/biped leg animation dựa trên tốc độ và gait blend.
- Nghỉ: giảm chuyển động, giữ pose tĩnh hơn.
- Ăn/uống: đầu và miệng cúi xuống sát level bàn chân hoặc mặt nước.
- Cổ khi ăn/uống: dùng bridge/joint block phụ để nối thân, cổ và đầu, tránh lỗi đầu cúi xuống nhưng cổ bị mất hoặc các block bị lệch rời nhau.

Các phần head/neck có tag riêng để update pose có kiểm soát. Cách này giữ model cân đối nhưng vẫn rẻ về hiệu suất vì chỉ thêm vài primitive đơn giản cho joint/bridge thay vì rig phức tạp.

### Corpse và fish dead corpse

Corpse trên cạn và corpse của cá đã được tách model:

- Động vật trên cạn chết dùng corpse placeholder dạng thân nằm.
- Cá chết dùng fish dead corpse model riêng dựa trên hình dáng cá, nằm quay nghiêng.
- Fish corpse được dùng cả ở surface lake view và underwater map.
- Khi hunter bắn cá, corpse sinh ra vẫn được render bằng fish dead corpse model, không dùng model corpse chung.

Việc chọn model corpse dựa trên loại `DeadAnimal`, nên phần hiển thị không làm thay đổi logic chết/săn mồi của simulation.

### Day/night và background ban đêm

Renderer đọc thời gian từ `World` để blend ánh sáng ngày/đêm:

- Ban ngày dùng nền trời xanh và ánh sáng mạnh hơn.
- Ban đêm chuyển sang nền trời tối.
- Starry sky dùng texture procedural có nhiều sao, được bọc lên dome lớn quanh scene.
- Mặt trời/mặt trăng và ambient light được blend theo `nightBlend`.

Star texture được cache, không generate lại mỗi frame. Khi thời gian thay đổi, renderer chủ yếu chỉ update opacity/material/light.

### Texture và material

Các texture chính được chia thành hai nhóm: PNG asset đặt trong `src/view/material/` và texture procedural fallback được tạo bằng code. Nếu PNG không load được, renderer vẫn dùng fallback procedural để tránh crash hoặc mất material.

- `src/view/material/plaingrasspattern.png`: texture cỏ thường cho mặt đất.
- `src/view/material/forestpattern.png`: texture cỏ/rừng cho forest zone.
- `src/view/material/sediment.png`: texture đáy hồ trong underwater map.
- Water texture cho hồ được tạo procedural.
- Rock/bark texture cho đá và thân cây được tạo procedural.
- Star sky texture cho background ban đêm được tạo procedural.

Các material chính đều được cache lại:

- Grass material cho mặt đất.
- Forest material cho vùng rừng.
- Water material và water highlight material cho hồ.
- Underwater floor material cho đáy hồ.
- Rock material và bark material cho đá và thân cây.
- Star sky material cho background ban đêm.

Material tĩnh được cache để tránh tạo nhiều `PhongMaterial` trùng nhau. Object runtime chỉ đổi transform hoặc một vài thuộc tính cần thiết.

### Tối ưu render 3D

Các nguyên tắc đang được dùng trong renderer 3D:

- Không rebuild toàn bộ scene mỗi frame.
- Object tĩnh và object động được tách root riêng.
- Entity dùng render-state map để reuse JavaFX node.
- Active ID set được reuse trong update loop để giảm allocation.
- `setUniformScale` tránh set scale lại nếu giá trị không đổi.
- Plant/environment sync theo nhịp hoặc theo count change, không clear/recreate liên tục.
- Model low-poly được giữ bằng primitive đơn giản để phù hợp với số lượng entity lớn.
- Những phép tính phục vụ render được cache ở model layer khi hợp lý, ví dụ center polygon, distance squared và spatial query.

### Quy tắc bảo trì

- Không đặt logic simulation vào `FXEnvironment3DRenderer`; renderer chỉ phản ánh state hiện có.
- Nếu thêm entity mới, nên tạo render-state riêng và update transform thay vì recreate node liên tục.
- Nếu thêm object tĩnh mới, nên đưa vào `environmentRoot` hoặc root chuyên biệt, đồng thời chỉ rebuild khi dữ liệu nguồn thay đổi.
- Nếu thêm animation mới, ưu tiên primitive transform nhẹ trước khi dùng mesh/rig phức tạp.
- Nếu chỉnh camera, cần kiểm tra cả fit, zoom 0%, zoom sâu, arrow pan ở rìa map, surface map và underwater map.

## Ghi chú

Renderer chỉ đọc dữ liệu từ `World`; không nên tự thay đổi logic simulation hoặc spawn entity.

## Tối ưu ngoài folder `view/` phục vụ render 3D

Các thay đổi dưới đây nằm ngoài package `view`, nhưng được thực hiện để giảm chi phí runtime cho `FXEnvironment3DRenderer`. Mục tiêu là giữ nguyên chức năng, chỉ giảm allocation, giảm tính toán lặp, và giúp render loop ổn định hơn khi số lượng entity/map object tăng.

### `world/World.java`

- Cache sẵn các unmodifiable view của list entity:
  - `animalsView`
  - `plantsView`
  - `lakesView`
  - `rocksView`
  - `bushesView`
  - `terrainZonesView`
  - `treePositionsView`
  - `corpsesView`
- Trước đó, các getter như `getAnimals()`, `getPlants()`, `getLakes()` tạo `Collections.unmodifiableList(...)` mới mỗi lần gọi.
- `FXEnvironment3DRenderer` gọi các getter này rất thường xuyên trong:
  - `renderWorld(...)`
  - `needsRebuild(...)`
  - `updateSurfacePlantEntities(...)`
  - `updateAnimalEntities(...)`
  - các pass underwater fish/algae/corpse
- Sau tối ưu, getter vẫn trả về list chỉ đọc như cũ, nhưng không tạo wrapper mới mỗi frame.
- Tác động: giảm garbage allocation trong render loop và giảm áp lực GC khi map 3D có nhiều animal, plant, lake, corpse.

### `entities/animals/FamilyGroup.java`

- Cache `membersView = Collections.unmodifiableList(members)` một lần khi tạo `FamilyGroup`.
- `getMembers()` trả về view đã cache thay vì tạo wrapper mới.
- Dù file này không render trực tiếp, family logic được dùng trong simulation/AI và có thể được inspect bởi UI.
- Tác động: giảm allocation nhỏ nhưng đều đặn trong các vòng update liên quan tới family/pack behavior.

### `geometry/PolygonShape.java`

- Thêm field `center` và tính center một lần trong constructor.
- `getCenter()` giờ trả về center đã cache.
- Polygon là immutable vì `points` được copy và bọc bằng `Collections.unmodifiableList(...)`, nên cache center là an toàn.
- Render 3D gọi center của polygon nhiều lần, đặc biệt ở:
  - tính tâm lake khi vào underwater map
  - đặt fish/algae/corpse theo local coordinate của lake
  - tạo mesh lake/sediment/terrain
  - tính camera footprint/fit cho underwater map
- Tác động: tránh tính tổng toàn bộ point của polygon lặp lại, đồng thời giảm `Vector2` tạm khi mỗi frame underwater cần lake center.

### `geometry/Vector2.java`

- Tối ưu `distanceTo(Vector2 other)`.
- Trước đó:
  - `distanceTo(...)` gọi `subtract(other).length()`
  - cách này tạo một `Vector2` trung gian cho mỗi phép đo khoảng cách
- Sau tối ưu:
  - tính trực tiếp `dx`, `dy`
  - trả về `Math.sqrt(dx * dx + dy * dy)`
- Tác động tới render 3D/simulation:
  - giảm allocation trong các phép kiểm tra khoảng cách của AI, corpse, fish/algae feeding, camera focus, chase/flee logic
  - giúp frame ổn định hơn vì simulation update chạy cùng nhịp với render JavaFX

### `simulation/SpatialHashGrid.java`

- Tối ưu `queryRadius(...)`.
- Trước đó:
  - dùng `HashSet<Entity>` để gom kết quả
  - sau đó copy sang `new ArrayList<>(results)`
  - kiểm tra khoảng cách bằng `distanceTo(...)`, tức có `sqrt`
- Sau tối ưu:
  - dùng `ArrayList<Entity>` trực tiếp
  - bỏ bước copy kết quả
  - so sánh bình phương khoảng cách bằng `dx * dx + dy * dy <= radius * radius`
- Lý do bỏ `HashSet` là mỗi entity chỉ được lưu trong một grid cell tại một thời điểm, nên query qua các cell lân cận không sinh duplicate trong điều kiện hiện tại.
- `World` dùng `queryRadius(...)` trong các hàm tìm prey/threat gần nhất, nên tối ưu này giảm chi phí cho AI update.
- Tác động tới render 3D:
  - giảm thời gian simulation update trước khi frame render tiếp theo được vẽ
  - giảm spike GC do bớt `HashSet`, bớt copy list, và bớt phép `sqrt`

### Nguyên tắc của các tối ưu này

- Không đổi kết quả gameplay hoặc render output.
- Không đổi public contract của các getter.
- Không thay đổi cách entity được spawn, update, hay remove.
- Chỉ tối ưu các điểm được gọi nhiều hoặc tạo object tạm trong hot path.
