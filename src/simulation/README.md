# Package `simulation`

Chứa engine cập nhật world theo thời gian.

## Class chính

- `SimulationEngine`: fixed timestep update loop.
- `SpatialHashGrid`: tối ưu query entity gần nhau, tránh duyệt O(N²).

## Vai trò

Package này là tầng runtime logic, nằm giữa `core` và `world/entities`.
