# Package `ai.behavior`

Chứa các thuật toán hỗ trợ AI ra quyết định và di chuyển.

## Class chính

- `UtilityAI`: chấm điểm nhu cầu như đói, khát, mệt, nguy hiểm, săn mồi.
- `SteeringBehaviors`: tạo vector di chuyển như seek/flee/arrive/wander/avoid.
- `SteeringOutput`: object kết quả steering gồm hướng và lực di chuyển.

## Ghi chú thiết kế

Utility AI không trực tiếp vẽ hoặc spawn entity. Nó chỉ đánh giá tình huống hiện tại trong `World` và gợi ý hành vi phù hợp cho state/strategy.
