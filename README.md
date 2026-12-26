# Infernal Greatsword (Fabric 1.20.1) — Готовый проект для GitHub

В этом архиве уже есть всё необходимое для автоматической сборки `.jar` через **GitHub Actions** — отдельные файлы `gradlew` качать не нужно, так как workflow сам ставит Gradle 8.3 и Java 17.

## Как собрать мод на GitHub
1. Распакуйте архив.
2. Залейте все файлы и папки (включая скрытую папку `.github/`) в корень вашего репозитория на GitHub.
3. Перейдите на вкладку **Actions**, дождитесь завершения сборки **Build Fabric Mod**.
4. Скачайте готовый `.jar` из раздела **Artifacts** → `infernal-greatsword-jar`.
5. Положите `.jar` в `.minecraft/mods/` вместе с **Fabric API** для 1.20.1.
