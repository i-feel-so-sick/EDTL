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

EDTL - язык формальной спецификации событийно-ориентированных требований к системам управления, ориентированный на применение методов динамической верификации.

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

- Ядро языка - обработка спецификаций EDTL и преобразование в LTL.
- Языковой сервер - предоставление языковых сервисов через протокол LSP.
- Настольная интеграция - редактор EDTL и языковые сервисы на основе Xtext и Eclipse IDE.
- Веб-среда разработки - интерфейс для работы со спецификациями на основе Eclipse Theia.

<p align="center">
  <img src="assets/architecture.png" alt="Архитектура EDTL: сборка через Gradle и Maven/Tycho, веб-среда Eclipse Theia и настольная среда Eclipse IDE" width="1000" />
</p>

Gradle применяется для сборки ядра, запуска автоматических тестов и формирования языкового сервера. Maven/Tycho применяется для сборки OSGi-плагинов настольной среды, а Eclipse PDE для запуска второго экземпляра Eclipse с подключённым редактором EDTL.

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

Установить Git for Windows и выполнить в Git Bash:

```bash
git clone https://github.com/i-feel-so-sick/EDTL.git
cd EDTL
```

### Настольная версия — Eclipse IDE

#### 1. Системные требования

Для запуска на Windows 10/11 необходимо установить:

- JDK 21;
- Eclipse IDE for Java and DSL Developers 2026-09 с Xtext и Plug-in Development Environment (PDE);
- Apache Maven 3.9.16.

#### 2. Сборка через Maven/Tycho

Необходимо скачать бинарный архив Maven (Binary zip archive), распаковать его и настроить системные переменные среды Windows:

| Переменная | Значение |
| --- | --- |
| `JAVA_HOME` | `C:\Program Files\Java\jdk-21` |
| `MAVEN_HOME` | `C:\Tools\apache-maven-3.9.16` |

Следует указать фактические пути к установленным JDK и Maven, без каталога `bin`. 

Добавить в системную переменную `Path` две отдельные записи:

```text
%JAVA_HOME%\bin
%MAVEN_HOME%\bin
```

Открыть новое окно PowerShell и проверить установку:

```powershell
java -version
mvn -version
```

Проверить, что Maven использует JDK 21 и имеет версию 3.9.16. Для данной версии Tycho рекомендуется использовать Maven 3.9.x, а не 3.10.x.

Перейти из корневого каталога EDTL в `xtext` и выполнить сборку (при закрытом Eclipse):

```powershell
cd xtext
mvn clean package
```

Команду необходимо выполнять непосредственно из каталога `xtext`. Maven/Tycho сгенерирует языковую инфраструктуру Xtext и соберёт плагины для Eclipse. Успешная сборка завершается сообщением `BUILD SUCCESS`.

#### 3. Подготовка проекта в Eclipse

1. Запустить Eclipse IDE и выбрать рабочую область (workspace) вне каталога исходного кода EDTL.
2. Открыть Window → Preferences → Java → Installed JREs. Добавить JDK 21 и назначить его для JavaSE-21 в разделе Execution Environments.
3. Открыть File → Import → General → Existing Projects into Workspace.
4. В поле Select root directory указать каталог `EDTL/xtext`, включить Search for nested projects и выбрать четыре проекта:

   - `su.nsk.iae.edtl`;
   - `su.nsk.iae.edtl.ide`;
   - `su.nsk.iae.edtl.ui`;
   - `su.nsk.iae.edtl.target`.

5. Оставить Copy projects into workspace выключенным и нажать Finish.
6. В проекте `su.nsk.iae.edtl.target` открыть файл `su.nsk.iae.edtl.target.target`. Дождаться загрузки зависимостей и выбрать Set as Active Target Platform (или Set as Target Platform).

#### 4. Генерация языковой инфраструктуры

1. В проекте `su.nsk.iae.edtl` открыть файл `src/su/nsk/iae/edtl/Edtl.xtext`.
2. Нажать правой кнопкой мыши в редакторе грамматики и выбрать Run As → Generate Xtext Artifacts.
3. Дождаться завершения генерации (сообщение `Done` в Console).
4. Обновить импортированные проекты (F5). Убедиться, что в модулях ядра, языковых сервисов и UI появились каталоги `src-gen`.
5. Включить Project → Build Automatically, выполнить Project → Clean и дождаться завершения сборки.
6. Проверить вкладку Problems. Если остались ошибки разрешения зависимостей Maven, то выбрать Maven → Update Project (Alt+F5), включить Force Update of Snapshots/Releases и дождаться обновления.

#### 5. Запуск проекта

1. Открыть Run → Run Configurations.
2. В разделе Eclipse Application выбрать конфигурацию Launch Runtime Eclipse.
3. На вкладке Main убедиться, что выбрана среда JavaSE-21 и указана отдельная рабочая область `${workspace_loc}/../runtime-EclipseXtext`.
4. На вкладке Plug-ins выполнить Validate Plug-ins. Сообщение No problems were detected означает, что проверка зависимостей плагинов пройдена.
5. Нажать Run.

Откроется второй экземпляр Eclipse с подключённым редактором EDTL.

### Веб-версия — Eclipse Theia

#### 1. Системные требования

Для запуска на Windows 10/11 через Docker необходимо установить:

- WSL 2;
- Docker Desktop с поддержкой Docker Compose.

#### 2. Подготовка Docker

В PowerShell от имени администратора выполнить:

```powershell
wsl --install
```

Перезагрузить компьютер, если потребуется. Затем выполнить:

```powershell
wsl --update
wsl --set-default-version 2
wsl --status
```

Установить и запустить Docker Desktop, включить использование WSL 2 в настройках и дождаться запуска Docker Engine.

Проверить доступность Docker и Docker Compose в Git Bash или PowerShell:

```bash
docker info
docker compose version
```

#### 3. Сборка проекта

В корневом каталоге EDTL, где находится `compose.yaml`, выполнить:

```bash
docker compose --progress=plain build
```

При сборке Docker-образа Gradle запускает автоматические тесты ядра и формирует языковой сервер, после чего собирается веб-приложение Eclipse Theia.

#### 4. Запуск проекта

После успешной сборки выполнить:

```bash
docker compose up -d
docker compose ps
```

Открыть браузер и перейти по адресу [http://localhost:3000](http://localhost:3000).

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


## Создание первой спецификации

### Настольная версия — Eclipse IDE

1. Создать проект через File → New → Project → General → Project.
2. Нажать на проект и выбрать New → File.
3. Создать файл `*.edtl`.
4. При первом открытии файла подтвердить добавление Xtext Nature либо выбрать Configure → Add Xtext Nature в контекстном меню проекта.
5. Написать требование и сохранить файл (Ctrl+S).
6. Убедиться в отсутствии ошибок в редакторе. При необходимости выполнить Project → Build Project.
7. Открыть каталог `src-gen` внутри проекта.
8. Открыть сформированный файл `.ltl.csv` через Open With → Text Editor.

### Веб-версия — Eclipse Theia

1. Открыть рабочую папку через File → Open Folder.
2. Создать файл `*.edtl` в панели Explorer.
3. Написать требование и сохранить файл (Ctrl+S).
4. Убедиться в отсутствии ошибок в редакторе.
5. Открыть каталог `src-gen`.
6. Открыть сформированный файл `.ltl.csv`.

Статус `VALID` означает успешное прохождение статического анализа и преобразование спецификации в LTL.
