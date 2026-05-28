# Package `entities.plants`

Chứa plant làm nguồn thức ăn cho herbivore.

## Class chính

- `Plant`: base class cho thực vật.
- `Grass`: cỏ, có thể spawn nhiều trên grassland.
- `FruitTree`: cây lớn, thường bias spawn ở forest.

## Ghi chú

Plant vẫn là entity trong world nên cần tránh lake/rock và hạn chế overlap khi spawn.
