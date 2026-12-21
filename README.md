<p align="center">
  <img src="assets/logo.webp" alt="EDTL — Event-Driven Temporal Logic" width="420" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Xtext-2.44.0-4B8BBE?style=flat" alt="Xtext 2.44.0" />
  <img src="https://img.shields.io/badge/Gradle-8.14.3-02303A?style=flat&logo=gradle&logoColor=white" alt="Gradle 8.14.3" />
  <img src="https://img.shields.io/badge/Maven-3.9.9%2B-C71A36?style=flat&logo=apachemaven&logoColor=white" alt="Maven 3.9.9+" />
  <img src="https://img.shields.io/badge/Tycho-5.0.4-2C2255?style=flat&logo=eclipseide&logoColor=white" alt="Tycho 5.0.4" />
  <img src="https://img.shields.io/badge/JUnit-6.0.1-25A162?style=flat" alt="JUnit 6.0.1" />
  <br>
  <img src="https://img.shields.io/badge/Theia-1.76.0-2C2255?style=flat&logo=eclipseide&logoColor=white" alt="Theia 1.76.0" />
  <img src="https://img.shields.io/badge/Node.js-24-339933?style=flat&logo=nodedotjs&logoColor=white" alt="Node.js 24" />
  <img src="https://img.shields.io/badge/Eclipse-2026--09-2C2255?style=flat&logo=eclipseide&logoColor=white" alt="Eclipse 2026-09" />
  <img src="https://img.shields.io/badge/Protocol-LSP-6C4AA5?style=flat" alt="LSP" />
</p>

<p align="center">
  Институт автоматики и электрометрии<br>
  Сибирского отделения Российской академии наук (ИАиЭ СО РАН)
</p>

## О проекте

EDTL — язык формальной спецификации событийно-ориентированных требований к системам управления, ориентированный на применение методов динамической верификации.

Работа со спецификациями предусмотрена в веб-среде Eclipse Theia и настольной среде Eclipse IDE.

## Структура языка

Требование (`REQ`) имеет шесть атрибутов: `TRIGGER`, `INVARIANT`, `FINAL`, `DELAY`, `REACTION`, `RELEASE`.

<p align="center">
  <img src="assets/language-structure.webp" alt="Шесть атрибутов требования EDTL" width="780" />
</p>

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

Проект EDTL состоит из четырёх основных компонентов:

- Ядро языка — обработка спецификаций EDTL и преобразование в LTL.
- Языковой сервер — предоставление языковых сервисов через протокол LSP.
- Веб-среда разработки — интерфейс для работы со спецификациями на основе Eclipse Theia.
- Настольная интеграция — редактор EDTL и языковые сервисы на основе Xtext и Eclipse IDE.

Gradle применяется для сборки ядра, запуска автоматических тестов и формирования языкового сервера. Maven/Tycho применяется для сборки плагинов настольной среды Eclipse.

<details>
<summary><strong>Полное файловое дерево проекта</strong></summary>

<p align="center">
  <a href="assets/project-tree.png">
    <img src="assets/project-tree.png" alt="Полное файловое дерево EDTL с описанием файлов" />
  </a>
</p>

</details>

## Установка и запуск

### Загрузка проекта

Установите [Git for Windows](https://git-scm.com/download/win) и выполните в Git Bash:

```bash
git clone https://github.com/i-feel-so-sick/EDTL.git
cd EDTL
```

Вместо клонирования можно скачать архив репозитория (Code → Download ZIP) и распаковать его. Git в этом случае не требуется.

### Веб-версия (Eclipse Theia)

#### 1. Системные требования

Для запуска на Windows 10/11 через Docker необходимо установить:

- WSL 2;
- [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/) с поддержкой Docker Compose.

Отдельно устанавливать Java, Gradle и Node.js не требуется.

#### 2. Подготовка Docker

Если WSL 2 ещё не настроена, выполните в PowerShell от имени администратора:

```powershell
wsl --install
```

Перезагрузите компьютер, если потребуется. Затем выполните:

```powershell
wsl --update
wsl --set-default-version 2
wsl --status
```

Установите и запустите Docker Desktop, включите использование WSL 2 в настройках и дождитесь запуска Docker Engine.

Проверьте доступность Docker и Docker Compose в Git Bash или PowerShell:

```bash
docker info
docker compose version
```

#### 3. Сборка проекта

В корневом каталоге EDTL, где находится `compose.yaml`, выполните:

```bash
docker compose --progress=plain build
```

Для первой сборки необходимо подключение к интернету.

#### 4. Запуск проекта

После успешной сборки выполните:

```bash
docker compose up -d
docker compose ps
```

Откройте браузер и перейдите по адресу [http://localhost:3000](http://localhost:3000).

#### 5. Остановка проекта

```bash
docker compose stop
```

Для повторного запуска используйте `docker compose up -d`. Рабочие файлы сохраняются в Docker-томе `edtl-workspaces`.

### Настольная версия (Eclipse IDE)

#### 1. Системные требования

- [JDK 21](https://adoptium.net/temurin/releases/?version=21);
- [Apache Maven 3.9.9 или новее в ветке 3.9.x](https://maven.apache.org/download.cgi);
- [Eclipse IDE for Java and DSL Developers 2026-09](https://www.eclipse.org/downloads/packages/release/2026-09/r/eclipse-ide-java-and-dsl-developers) с установленными Xtext и Plug-in Development Environment (PDE).

Если PDE отсутствует, установите его через Help → Install New Software из репозитория Eclipse 2026-09: `https://download.eclipse.org/releases/2026-09`.

Docker, WSL и Node.js для настольной версии не требуются.

#### 2. Сборка проекта

Настройте переменную `JAVA_HOME` на каталог JDK 21 и добавьте каталоги `bin` JDK и Maven в `PATH`.

В PowerShell проверьте установку:

```powershell
java -version
mvn -version
```

Версия Java, используемая Maven, должна соответствовать JDK 21.

Из корневого каталога EDTL выполните:

```powershell
cd xtext
mvn clean verify
```

Maven/Tycho разрешает зависимости Eclipse, генерирует языковую инфраструктуру Xtext и собирает плагины. Первая сборка требует доступа к интернету.

#### 3. Настройка Eclipse

1. Запустите Eclipse IDE и выберите рабочую область (workspace) вне каталога исходного кода EDTL.
2. Откройте Window → Preferences → Java → Installed JREs. Добавьте JDK 21 и проверьте, что он назначен для JavaSE-21 в разделе Execution Environments.
3. Откройте File → Import → General → Existing Projects into Workspace.
4. Укажите каталог `EDTL/xtext`, включите Search for nested projects и выберите проекты:
   - `su.nsk.iae.edtl`;
   - `su.nsk.iae.edtl.ide`;
   - `su.nsk.iae.edtl.ui`;
   - `su.nsk.iae.edtl.target`.
5. Не включайте копирование проектов в рабочую область. Нажмите Finish.
6. В проекте `su.nsk.iae.edtl.target` откройте файл `su.nsk.iae.edtl.target.target`. Дождитесь разрешения зависимостей и выберите Set as Target Platform.
7. Выполните Refresh (F5) для импортированных проектов. Убедитесь, что в них появились каталоги `src-gen` (в модулях ядра, языкового сервера и UI).
8. Включите Project → Build Automatically и выполните Project → Clean. Дождитесь завершения сборки.

Если необходимо только заново сгенерировать исходники Xtext для запуска через PDE, из каталога `xtext` можно выполнить:

```powershell
.\gradlew.bat :su.nsk.iae.edtl:generateXtextLanguage
```

#### 4. Запуск проекта

1. В Eclipse откройте Run → Run Configurations.
2. В разделе Eclipse Application выберите конфигурацию Launch Runtime Eclipse. Она находится в проекте `su.nsk.iae.edtl`, в каталоге `.launch`.
3. Убедитесь, что используется JDK 21. На вкладке Plug-ins проверьте зависимости (Validate Plug-ins).
4. Нажмите Run.

При успешном запуске откроется второй экземпляр Eclipse с подключённым редактором EDTL. Настольная среда запускается через PDE, а не через отдельный EXE-файл.

Настольная конфигурация этой редакции требует интеграционной проверки на целевой платформе.

## Среда разработки

### Веб-версия — Eclipse Theia

Редактирование спецификации

<p align="center">
  <img src="assets/ide-editor.webp" alt="Редактор спецификации EDTL в Eclipse Theia" />
</p>

Диагностика ошибок

<p align="center">
  <img src="assets/ide-diagnostics.webp" alt="Диагностика неизвестного идентификатора в спецификации EDTL" />
</p>

Результат преобразования EDTL в LTL

<p align="center">
  <img src="assets/ide-ltl.png" alt="Пример сформированного CSV с LTL-формулами в предыдущей сборке" />
</p>

Скриншоты демонстрируют работу предыдущей веб-сборки EDTL.

### Настольная версия — Eclipse IDE

Настольная интеграция использует редактор Xtext, диагностику Eclipse и встроенный механизм генерации при сборке проекта.

В запущенном экземпляре Eclipse создайте обычный проект через File → New → Project → General → Project. Добавьте к нему поддержку Xtext: при первом открытии файла `.edtl` подтвердите предложение добавить Xtext nature либо выберите Configure → Add Xtext Nature в контекстном меню проекта.

### Создание первой спецификации

1. Откройте веб-среду или запущенный экземпляр Eclipse IDE.
2. Создайте новый файл с расширением `.edtl`.
3. Напишите своё требование или скопируйте пример из раздела «Структура языка».
4. Сохраните файл (`Ctrl+S`).
5. Убедитесь в отсутствии ошибок в редакторе. В Eclipse при необходимости выполните Project → Build Project.
6. Откройте каталог `src-gen` (в Eclipse — внутри проекта, содержащего спецификацию).
7. Откройте сформированный файл `.ltl.csv`.

Статус `VALID` означает успешное прохождение статического анализа и преобразование спецификации в LTL.
