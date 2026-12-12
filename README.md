# Rtp world (Minecraft 1.20.1, Fabric)

Команды: `/rtp` (радиус 1000) и `/rtp <радиус>`.

## Как собрать .jar на компьютере
1. Нужен JDK 17 (проверка: `java -version`).
2. Распакуй архив и открой терминал в папке `rtp-world`.
3. Windows: `.\gradlew build`, Linux/Mac: `./gradlew build`.
   Первый раз нужен интернет и несколько минут.
4. Мод появится в `build/libs/rtp-world-1.0.0.jar` (файл `-sources` не нужен).

## Как установить в игру
1. Установи Fabric Loader для 1.20.1.
2. Положи в папку `mods` два файла: этот мод и Fabric API для 1.20.1.
