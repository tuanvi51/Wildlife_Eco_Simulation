# Package `ai`

Package này chứa toàn bộ phần ra quyết định của animal.

## Vai trò

- Chuyển nhu cầu sinh tồn thành hành vi cụ thể: ăn, uống, nghỉ, chạy trốn, săn mồi.
- Kết hợp ba lớp AI:
  - `behavior`: tính điểm Utility AI và steering movement.
  - `state`: trạng thái đang thực thi của animal.
  - `strategy`: chiến thuật ưu tiên theo loài.

## Luồng xử lý

```text
Animal.update()
-> SurvivalStrategy.apply()
-> UtilityAI chọn nhu cầu quan trọng
-> State.execute()
-> Animal movement/combat/eating/drinking
```

## Package con

- [`behavior`](behavior/README.md): utility scoring và steering.
- [`state`](state/README.md): State Pattern.
- [`strategy`](strategy/README.md): Strategy Pattern.
