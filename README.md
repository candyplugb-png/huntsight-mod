# 🌑 HuntSight — Dark Sight & Bounty Mod for Minecraft 1.20.1

> Механики Dark Sight и Bounty Token из Hunt: Showdown 1896, перенесённые в Minecraft.  
> **Сборка полностью в облаке через GitHub Actions — ничего не нужно устанавливать кроме Git.**

[![Build](https://github.com/YOUR_USERNAME/huntsight-mod/actions/workflows/build.yml/badge.svg)](https://github.com/YOUR_USERNAME/huntsight-mod/actions)
[![Forge](https://img.shields.io/badge/Forge-1.20.1--47.3.0-orange)](https://files.minecraftforge.net/)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)

---

## 🎮 Что делает мод

| Механика | Описание |
|---|---|
| **Dark Sight** | Нажми **[Z]** — фиолетовый тинт + ночное зрение |
| **Dark Sight Boost** | Пока несёшь Bounty Token + нажал Z — все враги/игроки в **60 блоках** светятся сквозь стены (Glowing) |
| **Dark Sight Instinct** | Пассивно: оранжевое предупреждение на HUD если враг ближе **30 блоков** |
| **Bounty Token** | Дроп с Визера (2 шт.) и Старшего стражника (1 шт.). ПКМ → стать Bounty Carrier, +5с Boost |
| **Sealed Dark Sight Boost** | Расходник +1с к бусту. Крафт: Nether Star + Blaze Rod крестом |
| **Kill reward** | Убил монстра с Bounty → +1с Dark Sight Boost |

### HUD (левый верхний угол)
```
◉ DARK SIGHT
⚡ BOUNTY CARRIER
[████████░░] 4.0s
⚠ THREAT NEARBY
```

---

## 🚀 Установка за 5 шагов (только Git нужен локально)

### Шаг 1 — Скачать этот репозиторий

```bash
git clone https://github.com/YOUR_USERNAME/huntsight-mod.git
cd huntsight-mod
```

Или просто скачай ZIP с GitHub → "Code → Download ZIP", распакуй.

---

### Шаг 2 — Создать свой репозиторий на GitHub

1. Зайди на **https://github.com/new**
2. Имя: `huntsight-mod`
3. Видимость: **Public** (обязательно — Actions бесплатны только для публичных)
4. **Не** добавляй README/gitignore — они уже есть
5. Нажми **Create repository**

---

### Шаг 3 — Скачать Forge MDK и положить gradlew

GitHub Actions запускает `./gradlew build`, но сам файл `gradlew` идёт только в Forge MDK.

1. Зайди на https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.3.0/
2. Скачай файл `forge-1.20.1-47.3.0-mdk.zip` (около 1.5 МБ)
3. Из архива скопируй **только эти два файла** в папку `huntsight-mod/`:
   - `gradlew` (файл без расширения)
   - `gradlew.bat`

> Больше ничего из MDK не нужно — все остальные файлы уже в этом репо.

**Итоговая структура:**
```
huntsight-mod/
├── gradlew          ← из MDK
├── gradlew.bat      ← из MDK
├── build.gradle     ← уже есть
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties  ← уже есть
├── .github/
│   └── workflows/
│       └── build.yml   ← уже есть (это и есть CI)
└── src/
    └── ...             ← весь код мода
```

---

### Шаг 4 — Добавить текстуры (16×16 PNG)

Мод запустится без текстур, но предметы будут фиолетово-чёрными квадратами.

Создай два PNG 16×16 пикселей и положи в:
```
src/main/resources/assets/huntsight/textures/item/
    bounty_token.png
    sealed_dark_sight_boost.png
```

Нарисовать можно на https://www.piskelapp.com/ — бесплатно, в браузере, экспорт PNG.

---

### Шаг 5 — Запушить и дождаться JAR

```bash
# Первый раз — привязать к своему репо:
git remote set-url origin https://github.com/YOUR_USERNAME/huntsight-mod.git

# Добавить gradlew и текстуры:
git add .
git commit -m "feat: initial HuntSight mod"
git push origin main
```

Дальше:

1. Открой свой репозиторий на GitHub
2. Вкладка **Actions** → видишь запущенный workflow "Build HuntSight Mod"
3. Ждёшь ~5–10 минут (первая сборка дольше из-за загрузки Forge)
4. Зелёная галочка → кликаешь на run → внизу раздел **Artifacts**
5. Скачиваешь `huntsight-mod-jar.zip` → внутри `huntsight-1.0.0.jar`
6. Кидаешь JAR в папку `mods/` своего Minecraft с Forge 1.20.1

---

## 📦 Создать релиз с JAR одной командой

```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions автоматически создаст релиз с JAR во вкладке **Releases**.

---

## ⚠️ Частые проблемы

**Actions упал на шаге "Build with Gradle" с `Permission denied`**
→ Файл `gradlew` не исполняемый. Workflow уже делает `chmod +x gradlew`, но если у тебя Windows — при добавлении файла в git выполни:
```bash
git update-index --chmod=+x gradlew
git commit -m "fix: make gradlew executable"
git push
```

**Ошибка `Could not find net.minecraftforge:forge:1.20.1-47.3.0`**
→ Forge Maven иногда тупит. Просто перезапусти workflow: Actions → выбери упавший run → кнопка **Re-run all jobs**.

**Ошибка `NoClassDefFoundError: ClientRegistry`**
→ Это Forge 47+ API. Уже учтено в коде через правильный `RegisterKeyMappingsEvent`.

**Предметы без текстур (фиолетовый квадрат)**
→ Добавь PNG-файлы (см. Шаг 4). Мод при этом работает без крашей.

**Capability сбрасывается после смерти**
→ Уже исправлено в `DarkSightEvents.onPlayerClone`.

---

## 📜 Лицензия

MIT — используй как хочешь.
