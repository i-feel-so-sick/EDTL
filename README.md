<p align="center">
  <img src="assets/logo.webp" alt="EDTL — Event-Driven Temporal Logic" width="420" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Xtext-2.44.0-4B8BBE?style=flat" alt="Xtext 2.44.0" />
  <img src="https://img.shields.io/badge/Gradle-8.14.3-02303A?style=flat&logo=gradle&logoColor=white" alt="Gradle 8.14.3" />
  <img src="https://img.shields.io/badge/Theia-1.76.0-2C2255?style=flat&logo=eclipseide&logoColor=white" alt="Theia 1.76.0" />
  <img src="https://img.shields.io/badge/Node.js-24-339933?style=flat&logo=nodedotjs&logoColor=white" alt="Node.js 24" />
  <img src="https://img.shields.io/badge/Protocol-LSP-6C4AA5?style=flat" alt="LSP" />
  <img src="https://img.shields.io/badge/JUnit-6.0.1-25A162?style=flat" alt="JUnit 6.0.1" />
</p>

<p align="center">
  Институт автоматики и электрометрии<br>
  Сибирского отделения Российской академии наук (ИАиЭ СО РАН)
</p>

## О проекте

**EDTL** (Event-Driven Temporal Logic) — язык формальной спецификации событийно-ориентированных требований к системам управления, разрабатываемый в ИАиЭ СО РАН.

Проект предназначен для формализации требований и развития методов динамической верификации систем управления.

## Структура языка

В языке EDTL спецификация системы управления представляется совокупностью требований, сформулированных на основе входных и выходных переменных, логических, арифметических и временных выражений.

Требование (`REQ`) имеет шесть атрибутов: `TRIGGER`, `INVARIANT`, `FINAL`, `DELAY`, `REACTION`, `RELEASE`.

Для упрощения спецификаций предусмотрены сокращения (`ABBR`) и параметризованные макросы (`MACROS`).

<p align="center">
  <img src="assets/language-structure.webp" alt="Структура спецификации EDTL и шесть атрибутов требования" width="780" />
</p>

Схема иллюстрирует организацию спецификации, а не порядок исполнения её атрибутов.

### Пример спецификации

```text
INTERVAL := T#10ms;

VAR_INPUT
    Start : BOOL;
    Safe : BOOL;
END_VAR

VAR_OUTPUT
    Running : BOOL;
END_VAR

REQ Motor
    TRIGGER := Start;
    INVARIANT := Safe;
    FINAL := Start;
    DELAY := TAU(T#20ms);
    REACTION := Running;
    RELEASE := NOT Safe;
END_REQ
```

Ядро EDTL выполняет синтаксический и семантический анализ спецификации, преобразует её в формулы линейной темпоральной логики (LTL) и формирует выходные данные в формате CSV.

## Архитектура и структура проекта

Проект EDTL состоит из трёх основных компонентов:

- **Ядро языка** — синтаксический и семантический анализ, обработка спецификаций и преобразование в LTL.
- **Языковой сервер** — взаимодействие ядра со средой разработки посредством Language Server Protocol (LSP).
- **Среда разработки** — создание, редактирование и анализ спецификаций EDTL на основе Eclipse Theia.

<details>
<summary><strong>Полное файловое дерево проекта</strong></summary>

<p>
  Структура исходного кода до добавления иллюстраций README.
</p>

<p align="center">
  <a href="assets/project-tree.png">
    <img src="assets/project-tree.png" alt="Полное файловое дерево EDTL с описанием файлов" />
  </a>
</p>

</details>

## Установка и запуск

### 1. Системные требования

Для запуска проекта через Docker на Windows 10/11 необходимо установить:

- [Docker Desktop](https://docs.docker.com/get-started/get-docker/) с поддержкой Docker Compose.
- WSL 2, если Docker Desktop настроен на использование этого серверного компонента.
- [Git](https://git-scm.com/downloads), если проект загружается посредством клонирования репозитория.

Java, Node.js и Gradle при использовании Docker отдельно устанавливать не требуется: необходимые компоненты включены в процесс сборки образа. Git Bash не обязателен — команды можно выполнять в PowerShell.

### 2. Получение исходного кода

Клонируйте репозиторий после загрузки в него исходного кода проекта:

```powershell
git clone https://github.com/i-feel-so-sick/EDTL.git
cd EDTL
```

Или скачайте архив исходного кода и распакуйте его, например, в `C:\project\EDTL`. Перейдите в корневой каталог:

```powershell
cd C:\project\EDTL
```

В указанном каталоге должны находиться `Dockerfile` и `compose.yaml`.

### 3. Подготовка Docker

При необходимости установите или обновите WSL 2. Выполните в PowerShell от имени администратора:

```powershell
wsl --install
wsl --update
wsl --set-default-version 2
wsl --status
```

Если потребуется, перезагрузите компьютер. Запустите Docker Desktop и дождитесь запуска Docker Engine.

Проверьте доступность Docker и Docker Compose:

```powershell
docker info
docker compose version
```

### 4. Сборка проекта

В корневом каталоге EDTL выполните:

```powershell
docker compose --progress=plain build
```

При первой сборке необходим доступ к интернету для загрузки образов и зависимостей.

Сборка последней редакции с Xtext 2.44 и Theia требует повторной интеграционной проверки.

### 5. Запуск проекта

После успешной сборки выполните:

```powershell
docker compose up -d
docker compose ps
```

Откройте браузер и перейдите по адресу [http://localhost:3000](http://localhost:3000).

### 6. Управление контейнером

| Действие | Команда |
| --- | --- |
| Сборка | `docker compose build` |
| Запуск | `docker compose up -d` |
| Проверка состояния | `docker compose ps` |
| Просмотр журнала | `docker compose logs -f edtl` |
| Остановка | `docker compose stop` |
| Повторный запуск | `docker compose start` |
| Пересборка | `docker compose up --build -d` |
| Удаление контейнера | `docker compose down` |

Рабочие файлы пользователя сохраняются в постоянном Docker-томе `edtl-workspaces`. Не используйте `docker compose down -v`, если необходимо сохранить созданные спецификации.

Если порт 3000 занят, измените строку `127.0.0.1:3000:3000` в `compose.yaml`, например, на `127.0.0.1:8080:3000`. Повторно запустите контейнер и откройте [http://localhost:8080](http://localhost:8080).

### 7. Запуск без Docker (Linux/WSL)

Docker не является обязательным для работы EDTL. Альтернативный вариант предполагает самостоятельную установку JDK 21, Node.js 24 и системных зависимостей Theia.

Из корневого каталога EDTL выполните сборку языкового сервера:

```bash
cd xtext
chmod +x gradlew
./gradlew --no-daemon --console=plain :su.nsk.iae.edtl.ide:shadowJar
cd ..
```

Затем подготовьте расширение и запустите веб-среду:

```bash
root=$(pwd)
mkdir -p "$root/out/plugins/edtl-language/server" "$root/out/workspace"
cp -a "$root/web-ide/edtl-extension/." "$root/out/plugins/edtl-language/"
cp "$root/xtext/su.nsk.iae.edtl.ide/build/libs/edtl-language-server.jar" "$root/out/plugins/edtl-language/server/"
(cd "$root/out/plugins/edtl-language" && npm install --omit=dev)
cd "$root/web-ide/browser-app"
npm install
npm run build
npm start -- "$root/out/workspace" --hostname 127.0.0.1 --port 3000 --plugins="local-dir:$root/out/plugins"
```

Откройте [http://localhost:3000](http://localhost:3000).

## Среда разработки

Интегрированная среда разработки EDTL представляет собой браузерное приложение на основе Eclipse Theia.

Среда обеспечивает:

- создание и редактирование файлов `.edtl`;
- подсветку синтаксиса;
- автодополнение кода;
- синтаксическую и семантическую диагностику;
- автоматическую генерацию LTL-формул;
- управление файлами рабочей области.

Ниже приведены реальные скриншоты предыдущей рабочей сборки EDTL.

**Редактирование спецификации**

<p align="center">
  <img src="assets/ide-editor.webp" alt="Редактор спецификации EDTL в Eclipse Theia" />
</p>

**Диагностика ошибок**

<p align="center">
  <img src="assets/ide-diagnostics.webp" alt="Диагностика неизвестного идентификатора в спецификации EDTL" />
</p>

**Результат преобразования EDTL в LTL**

<p align="center">
  <img src="assets/ide-ltl.png" alt="Пример сформированного CSV с LTL-формулами в предыдущей сборке" />
</p>

### Создание первой спецификации

1. Запустите EDTL и откройте среду разработки в браузере.
2. Создайте новый файл с расширением `.edtl`, например `motor.edtl`.
3. Скопируйте пример из раздела «Структура языка».
4. Сохраните файл (`Ctrl+S`).
5. Убедитесь в отсутствии ошибок в редакторе.
6. Откройте каталог `src-gen` в рабочей области.
7. Откройте сформированный файл `.ltl.csv`. В последней редакции имя включает хеш URI исходного файла.

Статус `VALID` означает успешный статический анализ и трансляцию спецификации, но не подтверждает выполнение требования самой системой управления.
