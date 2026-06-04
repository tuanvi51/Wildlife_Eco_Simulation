# Package `entities.plants`

Chứa plant làm nguồn thức ăn cho herbivore.

## Class chính

- `Plant`: base class cho thực vật.
- `Grass`: cỏ, có thể spawn nhiều trên grassland.
- `FruitTree`: cây lớn, thường bias spawn ở forest.
- `Algae`: tảo, chỉ spawn và sinh trưởng trong hồ nước (thức ăn duy nhất của Cá).

## Ghi chú

Plant vẫn là entity trong world nên cần tránh lake/rock và hạn chế overlap khi spawn.
