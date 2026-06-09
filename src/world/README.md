# Package `world`

Chứa model tổng thể của map và các query API.

## Class chính

- `World`: lưu danh sách animals/plants/rocks/lakes/terrain zones và cung cấp API tìm kiếm.

## Trách nhiệm

- Add/remove entity.
- Validate spawn/movement với land, lake, rock, bush, bounds (hỗ trợ cản đường chọn lọc theo Bụi rậm và phân loại di chuyển của Cá/loài trên cạn).
- Query visible prey/food/water/corpse theo vision (hỗ trợ chia sẻ tầm nhìn và cộng điểm ưu tiên săn bầy đàn đồng loại).
- Cung cấp dữ liệu cho simulation và renderer.
