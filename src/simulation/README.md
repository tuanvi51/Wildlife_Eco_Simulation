# Package `simulation`

Chứa engine cập nhật world theo thời gian.

## Class chính

- `SimulationEngine`: fixed timestep update loop.
- `InteractionSystem`: xử lý tương tác như ăn, uống, attack, corpse.
- `SpatialHashGrid`: tối ưu query entity gần nhau, tránh duyệt O(N²).

## Vai trò

Package này là tầng runtime logic, nằm giữa `core` và `world/entities`.
