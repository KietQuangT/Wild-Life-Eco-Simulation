# Wild-Life Eco Simulation - Bao Cao Thay Doi Local

Tai lieu nay ghi lai tinh trang project sau khi clone va cac thay doi local hien co tren nhanh `feature/animation`. Cac thay doi nay chua duoc commit/push.

## 1. Tong Quan Project

Project la ung dung Java Swing/AWT mo phong he sinh thai:

- `Main` tao UI fullscreen, dieu huong giua menu/setup/game.
- `SimulationEngine` chay game loop, cap nhat logic entity va goi renderer.
- `Environment/Map` quan ly ban do, dia hinh dat/nuoc.
- `Entity` la lop goc cho animal, plant, stone.
- `Animal` va cac lop con xu ly hunger/thirst/eat/move/reproduce.
- `SurvivalStrategy` dieu khien hanh vi di dao, tim nuoc, san moi, hoang so.
- `UIandRender/Card/BasicRenderer` ve map, entity, vision, highlight, popup/sidebar.

Project hien khong dung Maven/Gradle. Build bang `javac` truc tiep.

## 2. Huong Dan Cai Dat Va Chay Local

Yeu cau:

- Cai JDK co `javac` va `java`.
- Chay lenh trong PowerShell tai root repo: `E:\code\Wild-Life-Eco-Simulation`.

Compile:

```powershell
cd E:\code\Wild-Life-Eco-Simulation

New-Item -ItemType Directory -Force -Path out\classes
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out\classes $sources
```

Run:

```powershell
java -cp "out\classes;src" Main
```

Ghi chu:

- Can co `src` trong classpath de Java load duoc anh trong `src/images`.
- App mo fullscreen. Co the thoat bang nut trong game hoac `Alt+F4`.
- Thu muc `out/` da nam trong `.gitignore`.

## 3. Bao Cao Thay Doi Tu Luc Clone Den Hien Tai

Tinh trang local hien tai:

- Nhanh hien tai: `feature/animation`.
- Da sua `src/UIandRender/Card/BasicRenderer.java`.
- Da them:
  - `src/Entity/Plant/Apple.java`
  - `src/UIandRender/Card/AnimalAnimationState.java`
  - `src/UIandRender/Card/AnimalSpriteRenderer.java`
  - `src/UIandRender/Card/PlantSpriteRenderer.java`
- Da them bo asset PNG vao `src/images`, gom cac file animal sprite va mot so UI/environment asset.
- Chua commit, chua push.

Thay doi chinh:

- Tach logic ve animal sprite ra khoi `BasicRenderer`.
- Them animation theo 4 trang thai dau tien: `IDLE`, `WALK`, `EAT`, `DRINK`.
- Them render sprite cho grass/tree/rock/alga.
- Them logic qua cho `Tree`: mua thuong toi da 2 qua, mua sinh san toi da 3 qua.
- Them render qua tao tren cay bang layer rieng trong `BasicRenderer`.
- Dung truc tiep cac PNG hien co trong `src/images`, khong yeu cau doi ten asset.
- Renderer tu crop frame tren canvas PNG 1920x1080 nen trong suot.
- Neu sprite thieu hoac crop loi, game fallback ve hinh ve cu bang `fillOval/fillRect`.
- Tang kich thuoc hien thi cua animal bang `visual size`, nhung khong doi `Animal.size`.

## 4. Cac Class Da Thay Doi Va Vai Tro

### `AnimalAnimationState`

File: `src/UIandRender/Card/AnimalAnimationState.java`

Enum trang thai animation:

- `IDLE`: dung yen.
- `WALK`: dang di chuyen.
- `EAT`: dang an.
- `DRINK`: dang uong nuoc.

Class nay chi phuc vu renderer, khong can logic simulation biet den.

### `AnimalSpriteRenderer`

File: `src/UIandRender/Card/AnimalSpriteRenderer.java`

Day la class moi quan trong nhat cua phan animation.

Trach nhiem:

- Map animal + state sang file sprite trong `src/images`.
- Load va cache anh bang `ImageIO`.
- Tu tach frame dua tren alpha cua PNG.
- Ho tro frame crop thu cong cho sheet an co ca do an nam tach roi.
- Chon frame theo thoi gian render.
- Ve sprite theo `visual size`.
- Fallback ve hinh cu neu khong co sprite.

Mapping hien tai:

| Animal | IDLE | WALK | EAT | DRINK |
| --- | --- | --- | --- | --- |
| Rabbit | `rabbitwalk.png` frame dau | `rabbitwalk.png` | `rabbiteat.png` | `rabbitwalk.png` frame dau |
| Wolf | `wolfrun.png` frame dau | `wolfrun.png` | `wolfeat.png` | `wolfdrink.png` |
| Elephant | `elephantwalk.png` frame dau | `elephantwalk.png` | `elephanteat.png` | `elephantdrink.png` |
| Fish | `fish.png` frame dau | `fish.png` | fallback | fallback |

Visual size hien tai:

| Animal | Logic size | Visual size |
| --- | ---: | ---: |
| Rabbit | 15 | 33 |
| Wolf | 22 | 41 |
| Elephant | 45 | 61 |
| Fish | 12 | 25 |

Quan trong: `visual size` chi anh huong ve hinh va click/highlight. Khong anh huong collision, spawn, eat range, speed, vision.

### `PlantSpriteRenderer`

File: `src/UIandRender/Card/PlantSpriteRenderer.java`

Renderer rieng cho thuc vat va vat can tinh:

- `Grass` dung `grass.png`.
- `SeedlingTree` tam dung `grass.png` voi visual size nho.
- `MatureTree` dung `treedryseason.png` khi mua Normal va `treerainseason.png` khi mua Breeding.
- `Stone` dung `rock.png`.
- `Alga` dung `alga.png` voi crop metadata de tranh lay nhung frame khong phu hop.

Renderer nay cung chi thay doi hinh ve/click radius, khong thay doi `Plant.size`, logic va cham, spawn hay update.

### `Apple`

File: `src/Entity/Plant/Apple.java`

Entity moi de dai dien qua tren cay.

Thong so hien tai:

- Ke thua `Entity`.
- `size = 9`.
- Mau do sam de fallback render de nhin ro tren nen co.
- Chua co logic update rieng.

`Apple` duoc tao boi `Tree.update(...)` va duoc `Environment.spawnEntity(...)` dua vao danh sach entity chung.

### `Tree`

File: `src/Entity/Plant/Tree.java`

Da bo sung logic sinh qua theo mua:

- Mua `Normal`: toi da `2` qua song song tren moi cay truong thanh.
- Mua `Breeding`: toi da `3` qua.
- Timer respawn moi qua nam trong khoang xap xi `1200-1400` frame.
- Khi doi tu mua sinh ve mua thuong, neu cay dang co hon `2` qua thi se tu dong remove qua du de cap theo mua thuc su duoc dam bao.

Luu y:

- `SeedlingTree` van override `update(...)`, nen khong sinh qua.
- `MatureTree` dung `Tree.update(...)`, nen day la cay co qua.

### `BasicRenderer`

File: `src/UIandRender/Card/BasicRenderer.java`

Thay doi:

- Them field `AnimalSpriteRenderer animalSpriteRenderer`.
- Them field `PlantSpriteRenderer plantSpriteRenderer`.
- Them render rieng cho `Apple`.
- Khi ve entity:
  - Neu la `Animal` thi goi `animalSpriteRenderer.draw(...)`.
  - Neu la `Plant` thi goi `plantSpriteRenderer.draw(...)`.
  - Neu la `Apple` thi ve mot layer qua nho mau do nam tren cay.
- Vung click chon animal/plant dung `getEntityVisualRadius(...)` de khop voi sprite to hon.
- Vong highlight vang dung visual radius, nen khong bi be hon sprite.

Class nay van giu cac phan cu:

- Ve map.
- Ve vision circle.
- Ve popup/sidebar.
- Ve clock.
- Xu ly zoom/pan/click/spawn toolbar.

## 5. Luong Hoat Dong Animation

Luong render moi:

1. `SimulationEngine.gameLoop()` cap nhat logic entity nhu cu.
2. Engine goi:
   - `renderer.drawMap(env)`
   - `renderer.drawEntities(env.getEntities())`
   - `renderer.updateFrame()`
3. `BasicRenderer.paintComponent(...)` ve map va entity.
4. Voi moi `Animal`, `BasicRenderer` goi `AnimalSpriteRenderer.draw(...)`.
5. `AnimalSpriteRenderer` xac dinh state:
   - `EAT` neu `animal.isEatingInProgress()`.
   - `DRINK` neu `animal.isDrinking()`.
   - `WALK` neu toa do thay doi so voi frame render truoc.
   - `IDLE` neu khong an va khong di chuyen.
6. Renderer lay frame tu cache va ve sprite len map.
7. `Tree.update(...)` tu quan ly danh sach qua va spawn `Apple` vao `Environment`.
8. `BasicRenderer` ve `Plant` truoc, sau do ve `Apple`, roi moi den `Animal` de qua nam ro tren cay va animal van nam tren lop tren cung.

## 6. Huong Dan Cho Thanh Vien Code Tiep

Neu them state moi:

- Them enum trong `AnimalAnimationState`, vi du `DIE`, `RUN`.
- Bo sung rule chon state trong `AnimalSpriteRenderer.determineState(...)`.
- Them asset mapping trong `createSpriteRegistry()`.

Neu them animal moi:

- Tao class animal nhu cu trong `Entity/Animal/...`.
- Them mapping theo simple class name viet thuong trong `createSpriteRegistry()`.
- Neu can phong to/thu nho hien thi, them scale trong `createVisualScales()`.

Neu them sprite sheet moi:

- Uu tien PNG nen trong suot.
- Co the dung canvas lon 1920x1080 nhu bo hien tai.
- Neu moi frame la mot component tach rieng, auto-crop co the tu nhan.
- Neu mot frame gom nhieu component roi nhau, nhu con vat + do an, can khai bao crop thu cong bang `SpriteSpec.manual(...)`.

Neu them plant/obstacle sprite moi:

- Them mapping trong `PlantSpriteRenderer.getSpriteSpec(...)`.
- Chinh kich thuoc hien thi trong `PlantSpriteRenderer.getVisualLongSide(...)`.
- Neu asset co nhieu hinh tren cung canvas, auto-crop se tao danh sach frame va moi entity chon mot frame on dinh theo toa do.

Khong nen:

- Khong tang `animal.size` chi de hinh to hon, vi bien nay dang dung cho collision/spawn/eat/click logic cu.
- Khong load anh moi frame; tiep tuc dung cache trong renderer.
- Khong dua logic animation vao `Animal`, tru khi can state gameplay that su.

## 7. Kiem Tra Da Lam

Da compile thanh cong bang:

```powershell
javac -encoding UTF-8 -d out\classes <all java files>
```

Da smoke test renderer bang `jshell`:

- Tao `Rabbit`, `Wolf`, `Elephant`, `Fish`.
- Goi `AnimalSpriteRenderer.draw(...)` tren canvas tam, gom ca truong hop `isDrinking()`.
- Goi `PlantSpriteRenderer.draw(...)` cho `Grass`, `MatureTree`, `SeedlingTree`, `Alga`, `Stone`.
- Kiem tra visual size:
  - Rabbit: `33`
  - Wolf: `41`
  - Elephant: `61`
  - Fish: `25`

Da smoke test logic cay ra qua bang `jshell`:

- Trong mua `Normal`, sau nhieu lan `update`, dem entity song loai `Apple` thu duoc `2`.
- Ep `GameClock.isBreedingSeason = true` bang reflection, sau nhieu lan `update`, dem entity song loai `Apple` thu duoc `3`.

Chua push len remote.

## 8. Viec Nen Lam Tiep

- Chay game va test bang mat cac state `IDLE/WALK/EAT`.
- Chay game va test bang mat state `DRINK` khi soi/voi toi mep nuoc.
- Neu animal van be/to chua hop ly, chi can chinh scale trong `createVisualScales()`.
- Neu co asset `rabbitdrink.png`, map vao `AnimalSpriteRenderer.createSpriteRegistry()`.
- Them `DIE` neu sau nay game muon hien xac truoc khi remove entity.
- Can nhac tao renderer rieng cho UI/environment asset nhu `Thanhmoitruong.png`, `number.png` neu muon dung trong giao dien.
