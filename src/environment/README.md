# Package `environment`

Chứa các object và vùng môi trường trong map.

## Class chính

- `Lake`: hồ nước dạng polygon organic, dùng cho drinking và collision.
- `Rock`: obstacle chặn movement/spawn.
- `TerrainZone`: vùng terrain ảnh hưởng tốc độ/spawn/render.
- `TerrainType`: enum loại terrain như grass, forest, mud, water.
- `EnvironmentObject`: base class cho object môi trường.

## Ghi chú

Lake không chỉ là hình vẽ; nó còn là vùng cấm spawn/movement và nguồn nước.
