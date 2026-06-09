# Package `ai.state`

Triển khai **State Pattern** cho hành vi tức thời của animal.

## State chính

- `WanderState`: đi lang thang, quét môi trường.
- `SearchFoodState`: tìm food trong vision và di chuyển tới food.
- `EatingState`: ăn plant/corpse.
- `SearchWaterState`: tìm nước trong vision hoặc đi tới memory water.
- `DrinkingState`: uống nước ở lake.
- `RestState`: hồi phục energy/stamina, nhưng phải bật dậy nếu predator xuất hiện.
- `FleeState`: chạy trốn predator.
- `ChaseState`: đuổi target.
- `AttackState`: tấn công target khi vào bite range.
- `MateSearchState`: tìm bạn đời tương thích để kết đôi sinh sản.
- `DeadState`: trạng thái chết.

## Nguyên tắc

State chỉ xử lý hành vi đang diễn ra. Việc chọn state nên nằm ở `UtilityAI` và `strategy` để tránh chồng logic.
