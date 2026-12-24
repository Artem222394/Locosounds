Loconautics Train Sounds — Minecraft 1.21.1, NeoForge 21.1.267

СБОРКА (проект ещё не компилировался!)
Вариант 1, через GitHub: загрузите все файлы (включая папку .github) в свой репозиторий,
откройте вкладку Actions, дождитесь сборки и скачайте артефакт locosounds.
Вариант 2, локально: нужны JDK 21 и Gradle 8.10.2; в папке проекта выполните: gradle build
Готовый jar: build/libs/. Положите его в mods вместе с Create, Sable, Create Simulated и Loconautics.

ЗВУКИ
src/main/resources/assets/locosounds/sounds/*.ogg — синтезированные заглушки.
Замените на свои записи с теми же именами: OGG Vorbis, МОНО, зацикленные.
  *_roll  — стук и гул колёс (скорость)
  *_motor — двигатель (газ)
  *_brake — тормоза
ffmpeg -i запись.wav -ac 1 -c:a libvorbis metro_motor.ogg

КАК РАБОТАЕТ
Поставьте блок на вагон. Скорость считается по перемещению блока в мире,
газ = разгон, тормоз = замедление. Рычаги Loconautics напрямую не читаются.
Пороги настраиваются в начале ClientSounds.java.
