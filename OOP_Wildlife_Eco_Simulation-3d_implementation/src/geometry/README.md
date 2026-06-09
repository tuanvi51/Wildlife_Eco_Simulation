# Package `geometry`

Thư viện toán hình học 2D tự viết cho simulation.

## Class chính

- `Vector2`: vector 2D cho position, velocity, direction.
- `Bounds`: hình chữ nhật giới hạn map/canvas.
- `PolygonShape`: polygon dùng cho lake/terrain organic.
- `OrganicShapeFactory`: sinh blob/polygon tự nhiên.
- `GeometryUtils`: hàm phụ trợ khoảng cách, clamp, collision.

Package này không phụ thuộc JavaFX để logic simulation dễ test hơn.
