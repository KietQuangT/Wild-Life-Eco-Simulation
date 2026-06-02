# Wild Life — Hệ Sinh Thái Hoang Dã

Mô phỏng hệ sinh thái 2D (Java Swing): thỏ, sói, voi, cá, cây cối, mùa sinh sản, hai chế độ hiển thị (Basic / Graphic).

## Yêu cầu

- JDK 17+
- Windows / macOS / Linux
- Working directory = **thư mục gốc repo** (để load `src/images`, `src/sounds`, …)

## Chạy nhanh (PowerShell)

```powershell
cd "E:\eclipse (java)\WildLife"

Remove-Item -Recurse -Force bin -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path bin | Out-Null

$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d bin $sources

java -cp "bin;src" wildlife.Main
```

## Eclipse / VS Code

- **Main class:** `wildlife.Main`
- **Source folder:** `src`
- **Working directory:** project root (`WildLife`)

## Cấu trúc package (OOP)

```
src/
├── wildlife/
│   ├── Main.java                 # Entry, CardLayout (Menu → Setup → Game)
│   ├── config/
│   │   └── SimulationBalance.java # Hằng số cân bằng (spawn, metabolism, cỏ)
│   ├── entity/
│   │   ├── Entity.java           # Lớp gốc thực thể
│   │   ├── animal/
│   │   │   ├── Animal.java       # Đói/khát, sinh sản, vật lý
│   │   │   ├── TerrestrialAnimal.java  # Đẻ con trên cạn (dùng chung)
│   │   │   ├── Fish.java
│   │   │   ├── herbivore/
│   │   │   │   ├── Herbivore.java  # Marker (ăn thực vật)
│   │   │   │   ├── Rabbit.java     # AI thỏ + ăn cỏ
│   │   │   │   └── Elephant.java   # AI voi + táo, húc sói
│   │   │   └── carnivore/
│   │   │       ├── Carnivore.java  # Marker (săn mồi)
│   │   │       └── Wolf.java       # AI sói + săn thỏ
│   │   ├── plant/ …
│   │   └── obstacle/Stone.java
│   ├── environment/              # Map, GameClock
│   ├── simulation/SimulationEngine.java
│   ├── strategy/                 # SurvivalStrategy + các chiến thuật
│   ├── event/                    # EventManager, log sự kiện
│   ├── util/Vector2D.java
│   └── ui/
│       ├── card/                 # Menu, Setup, BasicRenderer, GraphicRenderer
│       ├── tool/                 # ZoomCamera, StatPanel, SpawnToolbar
│       ├── sound/SoundManager.java
│       └── dashboard/            # Bảng sự kiện
├── images/ …
├── sounds/ …
└── map/ …
```

### Bốn trụ cột OOP trong project

| Trụ cột | Ví dụ trong code |
|--------|------------------|
| **Đóng gói** | `hunger`, `thirst`, `isGrabbed` trong `Animal`; UI tách `StatPanel`, `SoundManager` |
| **Kế thừa** | `Rabbit extends Herbivore extends TerrestrialAnimal extends Animal` |
| **Đa hình** | `SurvivalStrategy.executeAction()`, `Entity.update()`, `IRenderer` Basic vs Graphic |
| **Trừu tượng** | `Animal`, `Plant`, `Herbivore`, `Carnivore`, `SurvivalStrategy` |

Logic **chỉ dành cho thỏ** nằm trong `Rabbit` (sợ sói, ăn cỏ). Logic **chỉ dành cho sói** nằm trong `Wolf` (săn herbivore, sợ voi). `Elephant` có AI riêng (không kế thừa AI thỏ).

## Luồng game

1. **Menu** — nhạc `Backgr.wav`, PLAY → Setup (im lặng).
2. **Setup** — tỷ lệ rừng/hồ, số lượng loài; Enter → game + `game_music.wav`.
3. **Game** — `SimulationEngine` ~30 ms/tick; ☰ pause; 🎨 đổi Basic ↔ Graphic.

## Cân bằng (quần thể sống lâu hơn)

Chỉnh tại `wildlife.config.SimulationBalance` (không đổi cơ chế cốt lõi):

| Tham số | Mặc định mới | Ghi chú |
|---------|--------------|---------|
| Thỏ / Sói | 35 / 4 | Ít áp lực săn hơn |
| Cỏ | 120 | Nhiều nguồn sống cho thỏ |
| Đói / khát | 0.008 / 0.018 | Giảm nhẹ metabolism |
| Cỏ mọc lại | 1.5–3.2 s | Nhanh hơn khi dưới target |
| Sói `reproductionRate` | 0.15 | Ít bầy đàn hơn |

## Điều khiển trong game

| Thao tác | Hiệu ứng |
|----------|----------|
| Chuột trái kéo | Pan map |
| Con lăn | Zoom |
| Click entity | Sidebar thống kê |
| Chuột phải (spawn mode) | Đặt mầm cây / đá |
| ☰ | Pause, volume, về menu |
| 🎨 | Graphic renderer (sprite) |

## API Setup (getter)

- `getForestRatio()`, `getLakeRatio()`
- `getRabbitCount()`, `getWolfCount()`, `getTreeCount()`
- `getGrassCount()` (thay `getGlassCount()` — deprecated)

## Khắc phục sự cố

- **Không thấy ảnh/nhạc:** kiểm tra working directory = root repo; classpath có `src`.
- **Lỗi compile BOM:** chạy lại build; file `.java` phải UTF-8 **không** BOM.
- **Class not found `Main`:** dùng `wildlife.Main`, không phải `Main` default package.

## Phát triển thêm

- Thêm loài mới: extends `Herbivore` / `Carnivore` hoặc `Animal`, đăng ký spawn trong `SimulationEngine`.
- Chỉnh balance: một file `SimulationBalance.java`.
- Renderer: cả hai implement `IRenderer`; có thể tách `AbstractGameRenderer` để gom toolbar/chuột/pause.

---

Dự án học thuật — mô phỏng sinh thái đơn giản, không phải mô hình khoa học đầy đủ.
