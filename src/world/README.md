# Package `world`

Chứa model tổng thể của map và các query API.

## Class chính

- `World`: lưu danh sách animals/plants/rocks/lakes/terrain zones và cung cấp API tìm kiếm.

## Trách nhiệm

- Add/remove entity.
- Validate spawn/movement với land, lake, rock, bounds.
- Query visible prey/food/water/corpse theo vision.
- Cung cấp dữ liệu cho simulation và renderer.
