# Lab12 — Загварт суурилсан тест ба мини model checker

- Оюутан: Z.Ankhbayar
- Код: B232270029

## Орчин

```
$ java -version
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-44-generic", arch: "amd64", family: "unix"
```


## Хэсэг A: FSM диаграм
Шошгоны хэлбэр: `event [guard] / activity (буцаах утга)`.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    %% IDLE — 4 шилжилт
    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    %% READY — 5 шилжилт
    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    %% SOLD_OUT — 4 шилжилт
    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

### Шилжилтийн хүснэгт

| # | Эх төлөв | Event | Guard | Activity | Зорилтот төлөв | Буцаах |
|---|----------|-------|-------|----------|----------------|--------|
| 1 | IDLE | insertCoin | — | hasCoin = true | READY | true |
| 2 | IDLE | ejectCoin | — | үл тоомсорлоно | IDLE | false |
| 3 | IDLE | turnCrank | — | үл тоомсорлоно | IDLE | false |
| 4 | IDLE | refill(n) | n > 0 | gumballs += n | IDLE | true |
| 5 | READY | insertCoin | — | илүү зоосыг буцаана | READY | false |
| 6 | READY | ejectCoin | — | зоос буцаана, hasCoin = false | IDLE | true |
| 7 | READY | turnCrank | gumballs > 1 | бохь гаргана, hasCoin = false | IDLE | true |
| 8 | READY | turnCrank | gumballs == 1 | бохь гаргана, hasCoin = false | SOLD_OUT | true |
| 9 | READY | refill(n) | n > 0 | gumballs += n | READY | true |
| 10 | SOLD_OUT | insertCoin | — | зоосыг шууд буцаана | SOLD_OUT | false |
| 11 | SOLD_OUT | ejectCoin | — | үл тоомсорлоно | SOLD_OUT | false |
| 12 | SOLD_OUT | turnCrank | — | үл тоомсорлоно | SOLD_OUT | false |
| 13 | SOLD_OUT | refill(n) | n > 0 | gumballs += n | IDLE | true |
| — | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | (өөрчлөгдөхгүй) | false |


## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `s1_init_positiveCount_toIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `s2_init_zeroCount_toSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `t01_idle_insertCoin_toReady` |
| 2 | IDLE | ejectCoin | — | IDLE | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `t04_idle_refillPositive_staysIdle` |
| 5 | READY | insertCoin | — | READY | `t05_ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `t06_ready_ejectCoin_toIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `t07_ready_turnCrank_moreThanOne_toIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `t08_ready_turnCrank_lastOne_toSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `t09_ready_refillPositive_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `t10_soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `t13_soldOut_refillPositive_toIdle` |
| — | дурын | refill(n) | n <= 0 | өөрчлөгдөхгүй (false) | `t14_any_refillNonPositive_noChange` |

### Үр дүн

```
mvn -B clean test 2>&1 | tee results/mvn-test-B.txt
```

`results/mvn-test-B.txt`: **Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS** (13 шилжилт + эхлэлийн 2 + refill(n <= 0) 1).

**Юуг баталж байна:** спецификацийн 13 шилжилт ба эхлэлийн 2 шилжилт тус бүрийг дор хаяж нэг удаа гүйцэтгэж, очих төлөв, буцаах утга, үлдэгдэл/dispensed нь спецификацитай таарч байгааг баталж байна — шилжилтийн 100% хамралт.

**Юуг баталж чадахгүй вэ:** тест бүр нэг шилжилтийг богино бэлтгэлээс эхлэн тусад нь шалгадаг тул олон шилжилтийн урт ДАРААЛЛЫН дараа (жишээ нь SOLD_OUT → refill → дахин зарах) машин зөв ажилласаар байх эсэхийг шалгахгүй. Мөн I1–I3 инвариантыг (ялангуяа `hasCoin` ба төлөвийн уялдааг) алхам бүрийн дараа шалгаагүй тул «зөв төлөвт очсон» ч дотоод төлөв нь эвдэрсэн алдаа нуугдаж үлдэж болно — ногоон тест нь алдаа байхгүйг батлахгүй.

## Хэсэг C: Мини bounded model checker

`results/checker-bug.txt` (**BUILD FAILURE**):

| Гүн | Дараалал × эхлэл | Гүйцэтгэл | Зөрчилтэй |
|-----|------------------|-----------|-----------|
| 0 | 1 × 3 | 3 | 0 |
| 1 | 4 × 3 | 12 | 0 |
| 2 | 16 × 3 | 48 | 1 |
| 3 | 64 × 3 | 192 | 7 |
| 4 | 256 × 3 | 768 | 35 |
| 5 | 1024 × 3 | 3072 | 153 |
| **Нийт** | 1365 × 3 | **4095** (хоосонгүй: **4092**) | **196** |

### Хамгийн богино сөрөг жишээ

```
эхний бохь = 1
дараалал   = [insertCoin, turnCrank]   (гүн 2)
зөрчил     = I3: hasCoin == true <=> state == READY
эцсийн төлөв: state=SOLD_OUT, hasCoin=true, gumballs=0, dispensed=1
```

Сүүлийн бохийг зарж SOLD_OUT болсны дараа машин `hasCoin=true` хэвээр үлдэж байна: төлөв нь READY биш ч зоос «орсон» гэж тооцогдож байна.

### Яагаад Хэсэг B үүнийг алдсан бэ

Энэ дараалал бол яг 8-р шилжилт (READY + turnCrank [gumballs == 1] → SOLD_OUT), түүнийг `t08_ready_turnCrank_lastOne_toSoldOut` тест гүйцэтгэдэг. Гэхдээ тэр тест зөвхөн очих төлөв (`SOLD_OUT`), буцаах утга (`true`), `gumballs == 0`, `dispensed == 1`-ийг assert хийдэг — эдгээр бүгд зөв. `hasCoin`-ийг assert хийгээгүй тул эвдэрсэн дотоод төлөв тестэд харагдаагүй. Шилжилтийн 100% хамралт нь шилжилт бүрийг *гүйцэтгэсэн* гэдгийг л баталдаг; шилжилт бүрийн дараа *бүх* инвариант биелж байгааг батлахгүй. Model checker нь дараалал бүрийн дараа I1–I3-ыг бүхэлд нь шалгадаг тул үүнийг шууд барьсан.


## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()` нь `gumballs > 0` салбарт `hasCoin = false` хийдэг ч SOLD_OUT руу орох салбарт `hasCoin` талбарыг «мартсан» — сүүлийн бохийг зарсны дараа зоос орсон хэвээр үлдэж I3 зөрчигддөг.

**D1 — регресс тест (засахаас өмнө, УЛААН):** `regression_start1_insertCoin_turnCrank_soldOutHasNoCoin` (эхний бохь=1, `[insertCoin, turnCrank]`, `hasCoin == false` гэж assert).

```
mvn -B test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```

`results/mvn-test-regression-red.txt`: **Tests run: 17, Failures: 1** — `expected: <false> but was: <true>`, **BUILD FAILURE**.

**D2 — засвар:** `hasCoin = false`-ийг `if`-ийн өмнө шилжүүлж хоёр салбарт хамааруулав (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн).

```diff
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос аль ч салбарт зарцуулагдана (SOLD_OUT-д ч)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

**Регресс тест: улаан → ногоон.** Засварын өмнө `mvn-test-regression-red.txt`-д GumballMachineTest **17 тестээс 1 унасан** (`regression_start1_insertCoin_turnCrank_soldOutHasNoCoin`); засварын дараа `mvn-test-final.txt`-д GumballMachineTest **17/17 ногоон** (Failures: 0).

```
mvn -B test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
mvn -B clean test 2>&1 | tee results/mvn-test-final.txt
```

| Файл | Үр дүн |
|------|--------|
| `results/checker-clean.txt` | Шалгасан дараалал **4095** (хоосонгүй **4092**), зөрчилтэй **0** — гүн 5 хүртэл зөрчилгүй, **BUILD SUCCESS** |
| `results/mvn-test-final.txt` | **Tests run: 18, Failures: 0, Errors: 0, Skipped: 0** (GumballMachineTest 17 + ExplorerTest 1), **BUILD SUCCESS** |

### «Гүн 5-д зөрчилгүй» = баталгаа мөн үү?

«Гүн 5 хүртэл зөрчилгүй» гэдэг нь «алдаагүй» гэсэн баталгаа БИШ — зөвхөн шалгасан хязгаарлагдмал орон зайд (4 event, `refill(2)` гэсэн ганц аргумент, эхний бохь 0/1/3, 5-аас ихгүй алхам) инвариант зөрчигдөөгүйг л харуулна. Илүү урт дараалал, өөр эхний бохь эсвэл `refill`-ийн өөр утга (жишээ нь маш том n-ээр overflow), мөн инвариант I1–I3-аар илэрхийлэгдээгүй алдаа (буруу буцаах утга, `dispensed`-ийн тоо гэх мэт) энэ хайлтад огт орохгүй. Гэхдээ «жижиг хүрээний таамаглал»-аар ихэнх алдаа богино дараалалд илэрдэг тул энэ нь нэг шилжилтийн тестээс хамаагүй хүчтэй нотолгоо юм — энэ алдаа ч 2 алхамд илэрсэн.

## Дүгнэлт

Загвараас тест гаргах арга (Хэсэг B) нь FSM-ийн 13 шилжилт тус бүрийг дор хаяж нэг удаа гүйцэтгэж, шилжилтийн 100% хамралт өгсөн бөгөөд «код спецификацийн аль шилжилтийг хэрэгжүүлсэн бэ» гэдгийг шилжилт бүрээр баримтжуулсан. Гэхдээ тест бүр зөвхөн бидний assert хийхээр сонгосон талбаруудыг шалгадаг тул `hasCoin`-ийг шалгаагүй 16 тест бүгд ногоон гарч, алдааг огт хараагүй. Инвариант шалгалт (Хэсэг C) нь «юу гарах ёстой вэ» гэхийн оронд «ямар ч үед юу үргэлж үнэн байх ёстой вэ» (I1–I3) гэдгийг асуудаг тул 4092 дарааллыг автоматаар туулж, 196 зөрчлийг олж, хамгийн богино сөрөг жишээг 2 алхамаар гаргаж өгсөн. Иймд хоёр арга бие биеэ нөхдөг: загвараас гаргасан тест нь шилжилт бүрийн зөв үр дүнг (буцаах утга, `dispensed`) шалгадаг бол инвариант шалгалт нь тестийн зохиогчийн бодоогүй дарааллууд дахь дотоод төлөвийн эвдрэлийг барьдаг. Сөрөг жишээ олдсоны дараа түүнийг энгийн регресс тест болгосон нь хоёр аргыг холбож, алдаа дахин гарахаас хамгаалсан. TLA+ (TLC model checker) шиг багаж энэ лабын Хэсэг C-г «том» болгоно: бид Java дээр гараар бичсэн, гүн 5, 4 event, 3 эхлэл гэсэн хязгаартай хайлтын оронд системийг математик спецификацаар бичиж, хүрч болох БҮХ төлөвийн орон зайг (дарааллыг биш, давхардалгүй төлөвүүдийг) бүрэн туулж, инвариантыг ямар ч урттай гүйцэтгэлд шалгадаг. Мөн TLA+ нь олон машин зэрэг ажиллах, зоос хоёр талаас нэгэн зэрэг орох зэрэг конкуррент тохиолдол, «эцэст нь бохь гарна» гэх мэт liveness шинж чанарыг шалгах боломж олгодог бөгөөд энэ нь бидний мини checker-т огт байхгүй. Гэхдээ TLA+ нь кодыг биш загварыг шалгадаг тул загвар ба Java кодын хоорондын зөрүүг дахин загвараас гаргасан тест, регресс тестээр хаах шаардлагатай хэвээр үлдэнэ.
