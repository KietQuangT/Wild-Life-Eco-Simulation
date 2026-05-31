# Wild-Life-Eco-Simulation

README này áp dụng cho nhánh `feature/animation`.

## 1. Clone đúng nhánh

Nếu chỉ `git clone` bình thường, nhiều máy sẽ vào nhánh mặc định của repo chứ không phải nhánh animation này.

Chạy theo thứ tự:

```powershell
git clone https://github.com/KietQuangT/Wild-Life-Eco-Simulation
cd Wild-Life-Eco-Simulation
git checkout feature/animation
git pull origin feature/animation
```

Kiểm tra lại:

```powershell
git branch --show-current
```

Kết quả phải là:

```text
feature/animation
```

## 2. Yêu cầu môi trường

- Windows
- JDK 17 trở lên
- PowerShell

Kiểm tra Java:

```powershell
java -version
javac -version
```

## 3. Chạy bằng PowerShell

Quan trọng:

- phải đứng ở thư mục root của repo
- working directory phải là:
  - `E:\code\Wild-Life-Eco-Simulation`
- game đọc ảnh từ `src/images`, nên nếu chạy sai thư mục sẽ dễ lỗi resource

### Build sạch và chạy

```powershell
cd <duong-dan-repo-cua-ban>

Remove-Item -Recurse -Force out\classes -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path out\classes | Out-Null

$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out\classes $sources

java -cp "out\classes;src" Main
```

### Nếu chỉ muốn build lại nhanh

```powershell
cd <duong-dan-repo-cua-ban>
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out\classes $sources
```

Ví dụ:

```powershell
cd D:\Wild-Life-Eco-Simulation
```

## 4. Chạy bằng VS Code

### Cách khuyên dùng

1. Mở folder repo:
   - `File > Open Folder...`
   - chọn thư mục repo bạn vừa clone về
2. Cài extension:
   - `Extension Pack for Java`
3. Đảm bảo VS Code nhận đúng JDK
4. Mở file:
   - `src/Main.java`
5. Chạy class `Main`

### Cấu hình quan trọng

- Main class: `Main`
- Working directory: root repo
  - thư mục repo bạn vừa clone về

Nếu VS Code chạy sai working directory, ảnh trong `src/images` có thể không load đúng.

### Nếu gặp lỗi build trong VS Code

Mở terminal của VS Code và chạy lại bằng PowerShell:

```powershell
Remove-Item -Recurse -Force out\classes -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path out\classes | Out-Null
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out\classes $sources
java -cp "out\classes;src" Main
```

## 5. Chạy bằng IntelliJ IDEA

### Import project

1. `Open`
2. chọn folder:
   - thư mục repo bạn vừa clone về
3. Chọn JDK 17+

### Tạo Run Configuration

- Run > Edit Configurations
- Add new configuration: `Application`

Điền:

- Name: `Main`
- Main class: `Main`
- Use classpath of module: module Java chính của project
- Working directory:
  - thư mục repo bạn vừa clone về

### Nếu IntelliJ chưa nhận source

- Right click `src`
- `Mark Directory as > Sources Root`

### Nếu chạy lên nhưng thiếu ảnh

Kiểm tra lại:

- Working directory phải là root repo
- chương trình đang chạy trên đúng nhánh `feature/animation`

## 6. Chạy bằng Eclipse

### Import project

1. `File > Open Projects from File System...`
2. chọn folder:
   - thư mục repo bạn vừa clone về
3. Chọn JDK đúng

### Run

1. Mở:
   - `src/Main.java`
2. Right click
3. `Run As > Java Application`

### Nếu Eclipse chạy sai thư mục

Vào:

- `Run Configurations...`

Kiểm tra:

- Main class: `Main`
- Working directory:
  - thư mục repo bạn vừa clone về

## 7. Những thay đổi chính trên nhánh `feature/animation`

Nhánh này hiện có:

- animation theo trạng thái cho animal
  - `IDLE`
  - `WALK`
  - `RUN`
  - `EAT`
  - `DRINK`
- render sprite riêng cho:
  - rabbit
  - wolf
  - elephant
  - fish
- hướng chạy `UP` cho:
  - rabbit
  - wolf
  - elephant
- cây theo giai đoạn:
  - `SeedlingTree`
  - `YoungTree`
  - `MatureTree`
- cây theo mùa:
  - mùa thường: `treedryseason` / tối đa 2 quả
  - mùa sinh sản: `treerainseason` / tối đa 3 quả
- AI animal bớt lao biên map:
  - có edge recovery
  - strategy có ghi nhớ hướng xấu ngắn hạn

## 8. Các class quan trọng

### Animation / Render

- `src/UIandRender/Card/AnimalSpriteRenderer.java`
- `src/UIandRender/Card/PlantSpriteRenderer.java`
- `src/UIandRender/Card/AbstractSpriteSheetRenderer.java`
- `src/UIandRender/Card/GraphicRenderer.java`

### AI / Movement

- `src/Entity/Animal/Animal.java`
- `src/SurvivalStrategy/PassiveStrategy.java`
- `src/SurvivalStrategy/FindFoodStrategy.java`
- `src/SurvivalStrategy/FindWaterStrategy.java`

### Plant growth

- `src/Entity/Plant/SeedlingTree.java`
- `src/Entity/Plant/YoungTree.java`
- `src/Entity/Plant/Tree.java`

## 9. Lỗi hay gặp

### Clone về chạy lỗi dù trên máy khác chạy được

Nguyên nhân hay gặp nhất:

- đang ở nhánh `main`, không phải `feature/animation`

Kiểm tra:

```powershell
git branch --show-current
```

### Chạy được nhưng không thấy ảnh

Nguyên nhân thường là:

- working directory không phải root repo

### IDE báo lỗi nhưng PowerShell build được

Nguyên nhân thường là:

- cache IDE cũ
- chưa refresh project
- output cũ đang lẫn với class mới

Khi đó hãy build lại bằng PowerShell trước.

## 10. Gợi ý cho thành viên khác

Khi thêm animation mới:

1. ưu tiên thêm ở `AnimalSpriteRenderer` hoặc `PlantSpriteRenderer`
2. giữ working directory ở root repo khi test
3. nếu thêm asset mới, đặt vào `src/images`
4. nếu sprite theo hướng mới như `DOWN`, nên gắn qua hướng render thay vì sửa logic AI

