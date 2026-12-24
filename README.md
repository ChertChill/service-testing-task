# UI-тесты сайта и Wikipedia для Android

Тестовый проект на Java 17, Maven, Selenium WebDriver, Appium Java Client и TestNG.

- **Веб-объект тестирования** — публичный учебный сайт [The Internet](https://the-internet.herokuapp.com/).
- **Android-объект** — официальное [приложение Wikipedia](https://play.google.com/store/apps/details?id=org.wikipedia).

## Сценарии

Веб-тесты (`org.example.web.WebUiTest`):

1. Переход с главной страницы на страницу авторизации.
2. Успешный вход и выход с тестовыми учётными данными, указанными на сайте.
3. Сообщение об ошибке при неверном имени пользователя.
4. Выбор двух значений выпадающего списка через `DataProvider`.
5. Изменение состояний двух флажков.
6. Появление содержимого после динамической загрузки.

Android-тесты (`org.example.mobile.WikipediaAndroidTest`):

1. Отображение карточки поиска на вкладке Search.
2. Поиск статьи «Ada Lovelace» и наличие результата с точным названием.
3. Открытие статьи и проверка её адреса через системное меню Share.
4. Возврат из статьи к результатам поиска.

Логика работы с элементами находится в пакетах `web.pages` и `mobile.pages`.
В тестах используются явные ожидания, без `Thread.sleep`.

## Запуск веб-тестов

Понадобятся JDK 17+, Maven 3.9+ и Google Chrome. При первом запуске Maven загрузит зависимости, а Selenium Manager подберёт драйвер браузера. Нужен доступ к Maven Central, источнику драйвера и тестовому сайту.

```bash
mvn test
```

По умолчанию выполняется только группа `web` в Chrome без интерфейса.

**Параметры запуска:**

```bash
mvn test -Dtest.groups=web -Dbrowser=chrome -Dheadless=false
mvn test -Dtest.groups=web -Dbrowser=firefox
mvn test -Dsite.url=https://the-internet.herokuapp.com/
```

Firefox поддержан конфигурацией, но в текущем окружении не проверялся.
Параметр `site.url` должен указывать на совместимый экземпляр The Internet.

## Запуск Android-тестов

Понадобятся JDK 17+, Maven, Node.js из ветки 24 (24.15+), Android SDK с `adb`, запущенный эмулятор Android либо подключённое устройство, Appium Server с драйвером UiAutomator2 и интернет на устройстве для поиска статей.

**Инструкции по установке Appium и драйвера:** [сервер](https://appium.io/docs/en/latest/quickstart/install/), [UiAutomator2](https://appium.io/docs/en/latest/quickstart/uiauto2-driver/).
Appium Java Client 11.1.0 и Selenium 4.50.0 выбраны по [матрице совместимости Appium](https://github.com/appium/java-client/blob/master/docs/compatibility.md): клиент 11.x поддерживает Appium Server 3 и 4.

Для обычной установки можно использовать Android Studio, `npm install -g appium` и официальный Wikipedia из Google Play. Ниже — команды для **проверенного локального окружения на macOS ARM64**. Запускайте их из корня проекта.

В каждом новом терминале повторите `export` из шагов 1–3: они задают Node.js 24, пути к Android SDK, AVD и Appium. Без них Appium может запуститься с другой версией Node.js или не найти эмулятор.

1. Установите Node.js и Android Command-line Tools:

   ```bash
   brew install node@24
   brew install --cask android-commandlinetools
   export PATH="$(brew --prefix node@24)/bin:$PATH"
   ```

2. Установите Appium из npm и официальный драйвер UiAutomator2 локально:

   ```bash
   npm install --prefix .tools appium@4.1.0
   export APPIUM_HOME="$PWD/.android/appium"
   .tools/node_modules/.bin/appium driver install uiautomator2
   ```

3. Установите Android SDK и образ эмулятора. Копия Command-line Tools нужна, чтобы `avdmanager` нашёл локальный SDK:

   ```bash
   export ANDROID_HOME="$PWD/.android/sdk"
   export ANDROID_SDK_ROOT="$ANDROID_HOME"
   export ANDROID_AVD_HOME="$PWD/.android/avd"
   export ANDROID_USER_HOME="$PWD/.android/home"
   export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
   android --sdk="$ANDROID_HOME" sdk install platform-tools emulator \
     platforms/android-35 build-tools/35.0.0 \
     system-images/android-35/google_apis_playstore/arm64-v8a --no-metrics
   mkdir -p "$ANDROID_HOME/cmdline-tools" "$ANDROID_AVD_HOME" "$ANDROID_USER_HOME"
   cp -R "$(brew --prefix)/share/android-commandlinetools/cmdline-tools/latest" \
     "$ANDROID_HOME/cmdline-tools/latest"
   "$ANDROID_HOME/cmdline-tools/latest/bin/avdmanager" create avd \
     -n wikipedia_api35 \
     -k 'system-images;android-35;google_apis_playstore;arm64-v8a' -d pixel_7
   ```

4. Запустите эмулятор в отдельном терминале после повторения `export` из шагов 1–3:

   ```bash
   emulator -avd wikipedia_api35 -no-audio -no-snapshot \
     -gpu host
   ```

   При первом запуске оставьте окно эмулятора видимым: оно понадобится для прохождения вводных экранов Wikipedia в шаге 5. После первоначальной настройки для запуска без окна можно добавить `-no-window`. Дождитесь `adb devices` со статусом `device` и `adb shell getprop sys.boot_completed` со значением `1`. Убедитесь, что на экране нет системного диалога `System UI isn't responding`. На проверенном Mac режим `-gpu host` дал два успешных холодных запуска; эмулятор выводит предупреждение об устаревании аппаратного OpenGL на macOS.

5. Установите [стабильный APK из каталога Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/):

   ```bash
   curl -fL -o .android/wikipedia-50626-r-2026-12-16.apk \
     https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk
   adb -s emulator-5554 install -r .android/wikipedia-50626-r-2026-12-16.apk
   adb -s emulator-5554 shell pm list packages org.wikipedia
   ```

   Один раз откройте приложение, завершите вводные экраны, оставьте English основным языком и закройте необязательные подсказки. Тесты используют `noReset=true` для сохранения этой настройки. Перед каждым сценарием они возвращаются к главной активности.

6. Проверьте драйвер и запустите Appium в отдельном терминале после повторения `export` из шагов 1–3:

   ```bash
   .tools/node_modules/.bin/appium driver doctor uiautomator2
   .tools/node_modules/.bin/appium --port 4723
   ```

7. Запустите тесты:

   ```bash
   mvn test -Dtest.groups=mobile -Ddevice.udid=emulator-5554
   ```

   Здесь также нужны переменные `ANDROID_HOME` и `ANDROID_SDK_ROOT` из шага 3.

Для нестандартного адреса сервера или выбора устройства:

```bash
mvn test -Dtest.groups=mobile \
  -Dappium.url=http://127.0.0.1:4723/ \
  -Ddevice.udid=emulator-5554 \
  -Ddevice.name="Android Emulator"
```

Тесты ожидают установленное приложение с пакетом `org.wikipedia` и стартовой активностью `org.wikipedia.main.MainActivity`. Они не загружают APK сами.

В проверенном релизном APK WebView-контекст статьи недоступен через Appium, поэтому корректность выбранной статьи проверяется по адресу в системном меню Share. На другом Android-устройстве системный экран Share может отличаться. При обновлении интерфейса локаторы нужно сверить с Appium Inspector и при необходимости обновить в `mobile.pages`.

## Результат проверки

Проверка проводилась 24 декабря 2026 года.

- **На macOS с JDK 23.0.1, Maven 3.10.2 и Chrome 159.0.8154.112** команда `mvn test -Dtest.groups=web` завершилась успешно: 7 проверок, 0 ошибок, 0 пропусков. `mvn -DskipTests test` успешно скомпилировала весь проект, включая Android-тесты. Selenium вывел предупреждение о несовпадении версии CDP с Chrome 159; тесты не используют CDP.
- **Android-тесты** прошли на эмуляторе Pixel 7 с Android 15 (API 35), Wikipedia `50626-r-2026-12-16`, Appium Server 4.1.0, UiAutomator2 10.12.0 и Node.js 24.24.0: **4 проверки, 0 ошибок, 0 пропусков**. Полный набор прошёл после двух отдельных холодных запусков с `-gpu host`. Во время настройки были неудачные прогоны из-за вводных экранов, временного статуса `offline` в `adb` и диалога `System UI isn't responding` в режиме `-gpu swiftshader_indirect`. Отчёты TestNG/Surefire сохраняются в `target/surefire-reports/` (HTML и XML). Пример строки итогового отчёта:

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```
