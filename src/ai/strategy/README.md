# Package `ai.strategy`

Triển khai **Strategy Pattern** cho phong cách sinh tồn của từng nhóm animal.

## Class chính

- `SurvivalStrategy`: interface chiến thuật.
- `BaseStrategy`: logic sinh tồn chung.
- `ScaredStrategy`: ưu tiên flee cho animal yếu như rabbit/deer.
- `PassiveStrategy`: dùng cho animal ít chủ động tấn công như elephant.
- `HunterStrategy`: dùng cho predator như wolf.
- `AmbushStrategy`: biến thể phục kích/săn mồi nếu cần mở rộng.

## Rule quan trọng

Wolf ưu tiên săn prey nhỏ trong vision. Elephant không tự chase wolf nếu chưa bị attack thật.
