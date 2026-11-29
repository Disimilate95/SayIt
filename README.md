# SayIt (Android)

[Русский](#русский) | [English](#english)

---

## Русский

**SayIt** — это тихое, безопасное и приватное Android-приложение для людей, испытывающих тревожность, руминацию или перегруз мыслями. Приложение решает одну простую задачу: написать или наговорить то, что держишь в себе, адресовать воображаемому получателю (в пустоту, себе из прошлого, близкому) и **отпустить**. Сообщение появляется в виде облачка, растворяется без следа через пару секунд и навсегда стирается из памяти устройства.

### 🖼️ Скриншоты
<!-- Скриншоты-заглушки -->
```
+---------------------------+    +---------------------------+
|  SayIt           RU  🌙 ☰ |    |  SayIt           RU  🌙 ☰ |
|     🔒 Кому: В пустоту    |    |     🔒 Кому: В пустоту    |
|                           |    |                           |
| +-----------------------+ |    |    +--------------------+ |
| | Скажи вслух то, что   | |    |    | 🔒 Кому: В пустоту | |
| | держишь в себе...     | | -> |    | Тяжело на душе...  | |
| |                       | |    |    |          21:16 ✓✓  | |
| +-----------------------+ |    |    +--------------------+ |
|                           |    |  ✦ Растворяется навсегда  |
| (🎤)  Не сохраняется [✈]  |    |                           |
+---------------------------+    +---------------------------+
         Главный экран                 Анимация растворения
```

### 🛡️ Принципы приватности (Zero Data Retention)
1. **Никакой сети**: в манифесте отсутствует разрешение `android.permission.INTERNET`. Ни один байт информации никогда не покидает ваше устройство.
2. **Никаких аккаунтов и аналитики**: нет регистрации, логинов, SDK трекеров, рекламы или баз данных.
3. **Эфемерный звук**: временные аудиозаписи существуют только в оперативной памяти/кэше во время воспроизведения и гарантированно стираются при запуске приложения, при сворачивании (`onStop`) и при отпускании мысли.
4. **Защита в списке недавних**: включён `FLAG_SECURE` / `setRecentsScreenshotEnabled(false)` — снимок экрана скрыт в списке переключения приложений.
5. **Приватная клавиатура**: для поля ввода отключена автокоррекция и сохранение персонализированного словаря клавиатуры (`autoCorrectEnabled = false`).
6. **Запрет резервных копий**: `android:allowBackup="false"` и полная изоляция от системного бэкапа.

### ⚠️ Дисклеймер
SayIt **не является** медицинской, психологической или психотерапевтической помощью. Это инструмент для быстрого эмоционального облегчения и выражения чувств.

### 🆘 Где найти помощь
Если вы или ваши близкие переживают кризис или думают о причинении себе вреда:
- **111** — Бесплатная круглосуточная линия психологической помощи и доверия (Кыргызстан).
- **112** — Единая служба экстренных вызовов (спасатели, скорая медицинская помощь, милиция).
- **102** — Служба правоохранительных органов и экстренной безопасности.
- **Международная база кризисных центров**: [https://www.iasp.info/resources/Crisis_Centres/](https://www.iasp.info/resources/Crisis_Centres/)

### 🛠️ Сборка проекта
Для сборки требуется Android SDK (API 34+) и Java 17+:
```bash
# Сборка debug APK
gradle assembleDebug

# Запуск юнит-тестов (TriggerSystem и др.)
gradle :app:testDebugUnitTest
```

---

## English

**SayIt** is a calm, minimal, and completely ephemeral Android space for people carrying unspoken words, rumination, or overwhelming emotional tension. Its sole purpose is to allow you to write or voice what you are holding inside, address it to an imaginary recipient (into the void, to your past self, to someone you miss), and **let it go**. The thought manifests as a gentle message bubble, dissolves into peaceful nothingness, and is permanently wiped from device memory.

### 🖼️ Screenshots
<!-- Placeholder previews -->
```
+---------------------------+    +---------------------------+
|  SayIt           EN  🌙 ☰ |    |  SayIt           EN  🌙 ☰ |
|     🔒 To: Into the void  |    |     🔒 To: Into the void  |
|                           |    |                           |
| +-----------------------+ |    |    +--------------------+ |
| | Speak out what you    | |    |    | 🔒 To: The void    | |
| | keep inside...        | | -> |    | Heavy on my mind.. | |
| |                       | |    |    |          21:16 ✓✓  | |
| +-----------------------+ |    |    +--------------------+ |
|                           |    |  ✦ Dissolves in moments   |
| (🎤)  Never saved   [✈]   |    |                           |
+---------------------------+    +---------------------------+
          Main Screen                 Evaporation Sequence
```

### 🛡️ Privacy by Design
1. **Zero Network**: `android.permission.INTERNET` is completely absent. No traffic ever leaves your device.
2. **No Accounts, No Trackers**: No accounts, logins, telemetry SDKs, or cloud databases.
3. **Ephemeral Audio**: Temporary voice recordings exist solely in memory during preview and are strictly wiped on application startup, on backgrounding (`onStop`), and upon releasing.
4. **Recents Protection**: Enabled `FLAG_SECURE` / `setRecentsScreenshotEnabled(false)` prevents preview screenshots in Android's recent apps switcher.
5. **No Keyboard Learning**: `autoCorrectEnabled = false` ensures private input without personalized keyboard history logging.
6. **No Device Backups**: `android:allowBackup="false"` with strict zero-extraction rules prevents extraction to Google Drive or local backups.

### ⚠️ Disclaimer
SayIt is **not** a healthcare provider, psychiatric service, or medical emergency facility. It is a self-care emotional release journal.

### 🆘 Where to find help
If you are struggling with overwhelming distress or having thoughts of self-harm:
- **111** — Free confidential mental health helpline (Kyrgyzstan).
- **112** — Integrated Emergency Services (Ambulance, Rescue, Police).
- **102** — Police and urgent safety services.
- **International Association for Suicide Prevention (IASP)**: [https://www.iasp.info/resources/Crisis_Centres/](https://www.iasp.info/resources/Crisis_Centres/)

### 🛠️ Building
Requires Android SDK (API 34+) and Java 17+:
```bash
# Build debug APK
gradle assembleDebug

# Run unit tests
gradle :app:testDebugUnitTest
```
