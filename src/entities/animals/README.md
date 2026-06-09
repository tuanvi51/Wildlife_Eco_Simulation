# Package `entities.animals`

Chứa toàn bộ animal trong simulation.

## Class chính

- `Animal`: base class cho động vật, quản lý chỉ số sống, movement, state, memory, attacker.
- `Herbivore`: animal ăn plant.
- `Carnivore`: animal săn prey và ăn corpse.
- `Rabbit`, `Deer`, `Elephant`, `Tiger`, `Wolf`, `Hunter`, `Fish`: các loài cụ thể với tập tính sinh học và di chuyển khác nhau.
- `DeadAnimal`: corpse sau khi animal chết (thú ăn thịt có thể ăn).
- `AnimalState`: enum state dùng cho render/debug.

## Ghi chú

Collision/movement nên đi qua API của `World` để tránh xuyên lake/rock/bounds.
