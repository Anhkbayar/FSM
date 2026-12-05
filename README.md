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

Эх сурвалж: `GumballMachine.java`-ийн толгой дахь спецификаци (код биш).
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

Нийт: 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2.
