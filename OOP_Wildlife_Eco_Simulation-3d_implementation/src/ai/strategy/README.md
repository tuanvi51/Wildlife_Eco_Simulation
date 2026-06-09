# Package `ai.strategy`

Triển khai **Strategy Pattern** cho phong cách sinh tồn của từng nhóm animal.

## Class chính

- `SurvivalStrategy`: interface chiến thuật.
- `BaseStrategy`: logic sinh tồn chung.
- `ScaredStrategy`: ưu tiên flee cho animal yếu như rabbit/deer/fish.
- `PassiveStrategy`: dùng cho animal ít chủ động tấn công như elephant.
- `HunterStrategy`: dùng cho predator như wolf.
- `AmbushStrategy`: chiến thuật phục kích, đứng im hoặc vờ đi dạo đến khi mồi áp sát (dùng cho Tiger).
- `AggressiveStrategy`: chiến thuật liều lĩnh cho con mồi khi đói (phớt lờ kẻ địch ở xa để tập trung ăn).
- `HumanHunterStrategy`: chiến thuật săn bắn có vũ khí tầm xa (dùng cho Hunter).

## Rule quan trọng

Wolf ưu tiên săn prey nhỏ trong vision. Elephant không tự chase wolf nếu chưa bị attack thật.
