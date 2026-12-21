<p align="center">
  <img src="assets/logo.webp" alt="EDTL — Event-Driven Temporal Logic" width="420" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Xtext-2.44.0-4B8BBE?style=flat" alt="Xtext 2.44.0" />
  <img src="https://img.shields.io/badge/Gradle-8.14.3-02303A?style=flat&logo=gradle&logoColor=white" alt="Gradle 8.14.3" />
  <img src="https://img.shields.io/badge/Maven-3.9.16-C71A36?style=flat&logo=apachemaven&logoColor=white" alt="Maven 3.9.16" />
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

Работа со спецификациями предусмотрена в настольной среде Eclipse IDE и веб-среде Eclipse Theia.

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
- Настольная интеграция — редактор EDTL и языковые сервисы на основе Xtext и Eclipse IDE.
- Веб-среда разработки — интерфейс для работы со спецификациями на основе Eclipse Theia.

<p align="center">
  <img src="assets/architecture.png" alt="Архитектура EDTL: сборка через Gradle и Maven/Tycho, веб-среда Eclipse Theia и настольная среда Eclipse IDE" width="1000" />
</p>

Gradle применяется для сборки ядра, запуска автоматических тестов и формирования языкового сервера. Maven/Tycho применяется для сборки OSGi-плагинов настольной среды, а Eclipse PDE — для запуска второго экземпляра Eclipse с подключённым редактором EDTL.

<details>
<summary>Полное файловое дерево проекта</summary>

<p align="center">
  <a href="assets/project-tree.png">
    <img src="assets/project-tree.png" alt="Файловое дерево EDTL с описанием исходных файлов и ресурсов README" />
  </a>
</p>

В дереве показаны файлы репозитория без генерируемого кода, результатов сборки и локальных рабочих областей.

</details>

## Установка и запуск

### Загрузка проекта

Установите [Git for Windows](https://git-scm.com/download/win) и выполните в Git Bash:

```bash
git clone https://github.com/i-feel-so-sick/EDTL.git
cd EDTL
```

Также можно скачать архив репозитория (Code → Download ZIP) и распаковать его. Git в этом случае не требуется.

Для первой сборки и загрузки зависимостей требуется подключение к интернету.

### Настольная версия — Eclipse IDE

#### 1. Системные требования

Для запуска на Windows 10/11 необходимо установить:

- [JDK 21](https://adoptium.net/temurin/releases/?version=21);
- [Eclipse IDE for Java and DSL Developers 2026-09](https://www.eclipse.org/downloads/packages/release/2026-09/r/eclipse-ide-java-and-dsl-developers) с Xtext и Plug-in Development Environment (PDE);
- [Apache Maven 3.9.16](https://maven.apache.org/download.cgi) — для сборки из командной строки (рекомендуемый способ подготовки проекта).

Если PDE отсутствует, установите его через Help → Install New Software из репозитория Eclipse 2026-09.

Для настольной версии Docker, WSL и Node.js не требуются. Maven/Tycho и Eclipse PDE используют одну целевую платформу. Сами плагины можно запускать из Eclipse без отдельной установки Maven, выполняя генерацию Xtext вручную.

#### 2. Сборка через Maven/Tycho

Скачайте бинарный архив Maven (Binary zip archive), распакуйте его и настройте системные переменные среды Windows. Например:

| Переменная | Значение |
| --- | --- |
| `JAVA_HOME` | `C:\Program Files\Java\jdk-21` |
| `MAVEN_HOME` | `C:\Tools\apache-maven-3.9.16` |

Укажите фактические пути к установленным JDK и Maven, без каталога `bin`. Добавьте в системную переменную `Path` две отдельные записи:

```text
%JAVA_HOME%\bin
%MAVEN_HOME%\bin
```

Откройте новое окно PowerShell и проверьте установку:

```powershell
java -version
mvn -version
```

Убедитесь, что Maven использует JDK 21 и имеет версию 3.9.16. Для данной версии Tycho рекомендуется использовать проверенную ветку Maven 3.9.x, а не 3.10.x.

Перейдите из корневого каталога EDTL в `xtext` и выполните сборку (при закрытом Eclipse):

```powershell
cd xtext
mvn clean package
```

Команду необходимо выполнять непосредственно из каталога `xtext`. Maven/Tycho сгенерирует языковую инфраструктуру Xtext и соберёт плагины для Eclipse. Успешная сборка завершается сообщением `BUILD SUCCESS`. В v0.2 сборка проверена на Windows с Java 21, Maven 3.9.16 и Tycho 5.0.4: все пять проектов Maven завершили сборку успешно.

Если Maven не может загрузить зависимости, проверьте доступность Maven Central и репозитория Eclipse. При использовании прокси настройте его для Maven в пользовательском файле `%USERPROFILE%\.m2\settings.xml`, не добавляя локальные сетевые настройки в репозиторий.

#### 3. Подготовка проекта в Eclipse

1. Запустите Eclipse IDE и выберите рабочую область (workspace) вне каталога исходного кода EDTL.
2. Откройте Window → Preferences → Java → Installed JREs. Добавьте JDK 21 и назначьте его для JavaSE-21 в разделе Execution Environments.
3. Откройте File → Import → General → Existing Projects into Workspace.
4. В поле Select root directory укажите каталог `EDTL/xtext`, включите Search for nested projects и выберите четыре проекта:

   - `su.nsk.iae.edtl`;
   - `su.nsk.iae.edtl.ide`;
   - `su.nsk.iae.edtl.ui`;
   - `su.nsk.iae.edtl.target`.

5. Оставьте Copy projects into workspace выключенным и нажмите Finish.
6. В проекте `su.nsk.iae.edtl.target` откройте файл `su.nsk.iae.edtl.target.target`. Дождитесь загрузки зависимостей и выберите Set as Active Target Platform (или Set as Target Platform).

Если сборка через Maven уже успешно завершена, повторная генерация Xtext не требуется.

#### 4. Генерация языковой инфраструктуры

Этот шаг выполняется, если сборка Maven не проводилась или необходимо заново сгенерировать код после изменения грамматики.

1. В проекте `su.nsk.iae.edtl` откройте файл `src/su/nsk/iae/edtl/Edtl.xtext`.
2. Нажмите правой кнопкой мыши в редакторе грамматики и выберите Run As → Generate Xtext Artifacts.
3. Дождитесь завершения генерации (сообщение `Done` в Console).

Если команда Generate Xtext Artifacts недоступна, откройте Run → Run Configurations → Mwe2 Launch и запустите конфигурацию Generate Edtl (edtl) Language Infrastructure из проекта `su.nsk.iae.edtl` (каталог `.launch`).

После генерации вручную или через Maven:

1. Обновите импортированные проекты (F5). Убедитесь, что в модулях ядра, языковых сервисов и UI появились каталоги `src-gen`.
2. Включите Project → Build Automatically, выполните Project → Clean и дождитесь завершения сборки.
3. Проверьте вкладку Problems. Если остались ошибки разрешения зависимостей Maven, выберите Maven → Update Project (Alt+F5), включите Force Update of Snapshots/Releases и дождитесь обновления.

До генерации отсутствие `src-gen` и связанные с ним ошибки компиляции возможны — сгенерированный код не хранится в репозитории.

#### 5. Запуск проекта

1. Откройте Run → Run Configurations.
2. В разделе Eclipse Application выберите конфигурацию Launch Runtime Eclipse.
3. На вкладке Main убедитесь, что выбрана среда JavaSE-21 и указана отдельная рабочая область `${workspace_loc}/../runtime-EclipseXtext`.
4. На вкладке Plug-ins выполните Validate Plug-ins. Сообщение No problems were detected означает, что проверка зависимостей плагинов пройдена.
5. Нажмите Run.

Откроется второй экземпляр Eclipse с подключённым редактором EDTL. Создайте проект и файл `.edtl`, как описано в разделе «Среда разработки».

### Веб-версия — Eclipse Theia

#### 1. Системные требования

Для запуска на Windows 10/11 через Docker необходимо установить:

- WSL 2;
- [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/) с поддержкой Docker Compose.

Отдельно устанавливать Java, Gradle, Maven, Eclipse и Node.js для веб-версии не требуется: необходимые инструменты включаются в Docker-образ.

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

При сборке Docker-образа Gradle запускает автоматические тесты ядра и формирует языковой сервер, после чего собирается веб-приложение Eclipse Theia.

#### 4. Запуск проекта

После успешной сборки выполните:

```bash
docker compose up -d
docker compose ps
```

Откройте браузер и перейдите по адресу [http://localhost:3000](http://localhost:3000).

Для остановки используйте `docker compose stop`, для повторного запуска — `docker compose up -d`. Рабочие файлы сохраняются в Docker-томе `edtl-workspaces`.

## Среда разработки

### Настольная версия — Eclipse IDE

Редактирование спецификации, подсветка синтаксиса и структура документа (Outline).

<p align="center">
  <img src="assets/desktop-editor.webp" alt="Редактор спецификации EDTL в Eclipse IDE" />
</p>

Диагностика неизвестного идентификатора.

<p align="center">
  <img src="assets/desktop-diagnostics.webp" alt="Ошибка обращения к необъявленной переменной UnknownVariable в Eclipse IDE" />
</p>

Результат преобразования EDTL в LTL: сформированный CSV-файл в текстовом редакторе Eclipse.

<p align="center">
  <a href="assets/desktop-ltl.png">
    <img src="assets/desktop-ltl.png" alt="CSV с формулами LTL, сформированный из Motor.edtl" />
  </a>
</p>

### Веб-версия — Eclipse Theia

Редактирование спецификации.

<p align="center">
  <img src="assets/web-editor.webp" alt="Редактор спецификации EDTL в Eclipse Theia" />
</p>

Диагностика неизвестного идентификатора.

<p align="center">
  <img src="assets/web-diagnostics.webp" alt="Диагностика ошибки в Eclipse Theia" />
</p>

Результат преобразования EDTL в LTL.

<p align="center">
  <a href="assets/web-ltl.png">
    <img src="assets/web-ltl.png" alt="CSV с результатом преобразования EDTL в LTL в Eclipse Theia" />
  </a>
</p>

На иллюстрациях веб-среды представлена предыдущая рабочая сборка; имена выходных файлов в v0.2 отличаются.

### Создание первой спецификации

1. В настольной версии создайте обычный проект через File → New → Project → General → Project, например `EDTL_Example`. В веб-версии откройте или создайте рабочую папку.
2. Создайте файл `Motor.edtl`. В Eclipse при первом открытии подтвердите добавление Xtext nature либо выберите Configure → Add Xtext Nature в контекстном меню проекта.
3. Скопируйте пример из раздела «Структура языка» и сохраните файл (Ctrl+S).
4. Убедитесь, что в редакторе нет ошибок. В Eclipse при необходимости выполните Project → Build Project.
5. Откройте каталог `src-gen` и сформированный файл с расширением `.ltl.csv`. Имя выходного файла содержит SHA-256 URI исходного ресурса, поэтому оно может быть длинным. В Eclipse каталог находится внутри проекта, содержащего спецификацию. Чтобы прочитать CSV непосредственно в Eclipse, выберите Open With → Text Editor.

CSV содержит атрибуты требования, исходную LTL-формулу, формулу после подстановки и пропозициональную LTL-формулу, атомарные предикаты, ограничения на события, SHA-256 исходного текста, статус и диагностическую информацию. Статус `VALID` означает успешное прохождение статического анализа и преобразование спецификации в LTL; он не является результатом проверки поведения системы управления.

При просмотре CSV в Excel используйте Данные → Из текста/CSV и выберите кодировку UTF-8 и разделитель «запятая».
