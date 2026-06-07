# Tong hop cac thay doi hien tai

Tai lieu nay tong hop trang thai moi nhat cua du an sau cac dot chinh sua gan day.

---

## 1. Menu khoi tao mo phong 2 lop va map preset 16:9

*   **Settings menu**:
    *   Tach menu dau tien thanh lop cau hinh tong quat.
    *   Nguoi dung chon kich thuoc map bang dropdown preset 16:9, khong nhap so tuy y.
    *   Cac preset hien co:
        *   `Compact 16:9 (1600 x 900)`
        *   `Balanced 16:9 (1920 x 1080)`
        *   `Default 16:9 (2400 x 1350)`
        *   `Large 16:9 (3200 x 1800)`
        *   `Huge 16:9 (3840 x 2160)`
    *   Co hai che do:
        *   `Default Mode`: dung so luong entity mac dinh trong `SpawnConfig`.
        *   `Advanced Mode`: chuyen sang lop cau hinh nang cao.
*   **Advanced menu**:
    *   Chi hien khi nguoi dung chon `Advanced Mode`.
    *   Cho phep chinh so luong entity bang slider: rabbit, deer, wolf, elephant, tiger, hunter, fish, grass, tree, rock, bush, lake, forest.
    *   Fish slider gioi han toi da `40`.
    *   Hunter slider gioi han toi da `1`.
    *   Co nut `Back` de quay lai settings.
*   **Map default**:
    *   `GameConfig.WORLD_WIDTH = 2400`.
    *   `GameConfig.WORLD_HEIGHT = 1350`.
    *   `SpawnConfig` cung dung default `2400 x 1350`.

---

## 2. Camera, zoom va viewport

*   Camera van cho pan/zoom:
    *   Phim mui ten pan camera.
    *   Chuot phai + keo pan camera.
    *   Scroll thuong pan camera.
    *   `Ctrl + scroll` zoom.
    *   Pinch zoom native tren touchpad.
*   `Camera.zoomAt(...)` giup zoom theo vi tri con tro, khong ep zoom ve tam map.
*   Khi map size thay doi tu menu, camera constraint cap nhat theo world moi.

---

## 3. Terrain procedural va can bang map

*   `WorldSpawner.java` dung placement footprint de dat lake/forest thoang hon.
*   Lake/forest khong con spawn doc lap kieu random de dan sat nhau qua muc.
*   Neu map qua chat, thuat toan chon vi tri co clearance tot nhat thay vi dat bua.
*   Coverage hien tai:
    *   Lake coverage khoang `10%`.
    *   Forest coverage khoang `28%`.
*   Lake/forest dung placement radius lon hon render radius de giam nguy co blob organic tran khoi map.

---

## 4. Terrain effect theo loai

*   Them `TerrainEffectSystem.java` de tach rule terrain khoi state/animal.
*   **Forest**:
    *   Rabbit nhanh hon ro ret.
    *   Herbivore khac duoc loi nhe.
    *   Carnivore va hunter bi giam toc.
*   **Grassland**:
    *   Predator va hunter co loi the toc do.
    *   Rabbit hoi bat loi hon so voi forest.
*   `WATER` khong con speed rule rieng.
*   Modifier terrain duoc ap dung vao:
    *   Wander.
    *   Move/search chung.
    *   Predator chase.
    *   Herbivore flee.
    *   Herbivore move toward plant.

---

## 5. Herbivore chu dong chay vao forest

*   `World.findBestForestRefuge(...)` chon forest refuge dua tren:
    *   Khoang cach tu herbivore toi forest.
    *   Khoang cach tu predator toi forest.
*   `FleeState` cho herbivore tren can uu tien chay ve forest khi bi predator duoi.
*   Fish/aquatic khong dung co che nay.
*   Neu khong co forest phu hop, animal dung flee logic binh thuong.

---

## 6. Bo nho nguon nuoc

*   `DrinkingState` luu shore point cua lake bang `rememberWaterPosition(...)`.
*   `SearchWaterState` dung `knownWaterPosition` khi animal khong thay lake trong tam nhin.
*   Neu diem memory bi blocked, memory bi clear de tranh ket.

---

## 7. Can bang fish va nguon thuc an duoi nuoc

*   Fish spawn ban dau thap hon (`SpawnConfig.fish = 2`).
*   Fish slider gioi han toi da `40`.
*   `AnimalSpecies.FISH`:
    *   Breeding cycle `360s`.
    *   Breeding window `4s`.
    *   Moi lan sinh san chi sinh `1` fish.
*   `Algae` khong con sinh ra `Grass`.
*   `Plant.update(...)` tao `Algae` offspring cho algae, va `World.addPlant(...)` validate de algae chi duoc dat trong lake.

---

## 8. Lake unlimited

*   Ho nuoc khong con can vinh vien:
    *   `Lake.isDry()` luon tra `false`.
    *   `Lake.drink(amount)` tra ve luong nuoc da uong nhung khong tru `waterAmount`.
*   `World.update(...)` khong con goi bay hoi nuoc trong mua drought.
*   Tac dong gameplay:
    *   Terrestrial animal khong con chet hang loat vi lake can qua nhieu chu ky.
    *   Fish/algae khong bi pha ecosystem do nuoc mat vinh vien.

---

## 9. Toolbar spawn entity trong game

*   Khi simulation dang chay, toolbar hien o top center.
*   Nguoi dung chon tool roi click vao map de spawn:
    *   Rabbit, Deer, Wolf, Elephant, Tiger, Hunter.
    *   Grass, Tree.
    *   Rock, Bush.
*   Tool dang chon doi mau de de nhin.
*   Click lai tool dang chon de huy chon.
*   ID entity spawn thu cong co dang `manual-[type]-[sequence]`.
*   Fish/lake/terrain khong nam trong toolbar spawn hien tai.
*   Toolbar cung co speed controls `1x`, `2x`, `4x`.
*   Phim tat `1`, `2`, `4` doi toc do mo phong tuong ung.
*   `FXGameLoop` nhan `deltaTime` voi `simulationSpeed` truoc khi goi `SimulationEngine.update(...)`.

---

## 10. Select va delete entity trong info panel

*   Selection duoc mo rong tu chi `Animal` sang:
    *   Animal.
    *   Plant (`Grass`, `FruitTree`, `Algae` neu click trung).
    *   Rock.
    *   Bush.
    *   DeadAnimal/corpse.
*   Khong cho select/delete:
    *   Lake.
    *   TerrainZone.
*   Info panel co nut `Delete Entity`.
*   `World.removeEntity(...)` xoa entity khoi list tuong ung va remove animal khoi spatial grid neu can.
*   Tree hit-test da sua de click vao tan cay hoac than cay deu select duoc.
*   Panel info da tang chieu cao de nut delete khong de len dong thong tin cuoi.

---

## 11. Render day/night va visual feedback

*   `FXRenderer` co night overlay dua tren chu ky ngay/dem cua `World`.
*   Dem bat dau o giay `60` trong chu ky `90s`, khop `World.isNight()`.
*   Overlay dung mau den-xanh trong suot va fade `6s` khi vao/ra dem.
*   HUD/debug va info panel duoc ve sau overlay nen van ro, khong bi toi theo world.

---

## 12. Sua cac loi AI va logic nghiep vu

*   **Mating lock loop**:
    *   `Animal` co `breedingCooldown`.
    *   `reproduceWith(...)` tra ve `boolean`.
    *   Neu sinh san fail vi khong spawn duoc offspring, cap bo me bi cooldown de khong lap lai lien tuc.
*   **One-sided mating chase**:
    *   `World.findNearestMate(...)` chi chon mate dang available.
    *   Mate dang ban an/uong/chay/trang thai khac khong bi khoa lam target giao phoi.
*   **Flee distance**:
    *   `UtilityAI` giu flee score toi `1.45 * visionRange`, dong bo voi `FleeState`.
*   **Drink range**:
    *   `UtilityAI` dung `animal.getSize() + 5.0`, khop voi `SearchWaterState` va `DrinkingState`.
*   **Non-herbivore flee physics**:
    *   `Animal.fleeFrom(..., world, deltaTime)` dung steering + obstacle avoidance.
    *   `FleeState` khong con goi ham flee gan thang velocity cho non-herbivore.
*   **Family follower bi tan cong**:
    *   Follower neu co `lastAttacker` se chuyen sang flee.
    *   Leader cung duoc bao nguy va chuyen sang flee.
*   **Predator awareness khi chase/attack**:
    *   `World.findNearestVisibleThreatFor(...)` tim threat manh hon trong tam nhin.
    *   `ChaseState` va `AttackState` co the bo target hien tai de flee threat.
*   **Hunter chase/attack target**:
    *   `HumanHunterStrategy` khong giu mai target cu khi dang chase.
    *   Hunter retarget con gan nhat hop le va chuyen sang `AttackState` neu target da vao range.
*   **Health recovery**:
    *   Animal hoi mau nhe khi khong doi/khong khat nang va con energy.

---

## 13. Cac co che nen van giu

*   Pack hunting va chia se muc tieu/tam nhin giua predator cung loai.
*   Retaliatory damage dua tren tuong quan suc manh.
*   Dynamic vision scaling theo doi/khat.
*   Xoa mud terrain.
*   Lake chan terrestrial, fish/algae chi hop le trong lake.
*   Bush chan chon loc theo loai/kich thuoc thuc the.
*   Dead animal/corpse la nguon thuc an cho carnivore.
*   Movement unstuck va hierarchy yielding.

---
