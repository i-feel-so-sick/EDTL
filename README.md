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

EDTL - язык формальной спецификации событийно-ориентированных требований к системам управления, ориентированный на применение методов динамической верификации.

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

- Ядро языка - обработка спецификаций EDTL и преобразование в LTL.
- Языковой сервер - предоставление языковых сервисов через протокол LSP.
- Веб-среда разработки - интерфейс для работы со спецификациями на основе Eclipse Theia.
- Настольная интеграция - редактор EDTL и языковые сервисы на основе Xtext и Eclipse IDE.

Gradle применяется для сборки ядра, запуска автоматических тестов и формирования языкового сервера. 

Maven/Tycho применяется для сборки плагинов настольной среды Eclipse.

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

Установите Git for Windows и выполните в Git Bash:

```bash
git clone https://github.com/i-feel-so-sick/EDTL.git
cd EDTL
```

### Настольная версия (Eclipse IDE)

#### 1. Системные требования

- JDK 21;
- Eclipse IDE for Java and DSL Developers 2026-09 с установленными Xtext и Plug-in Development Environment (PDE).

#### 2. Подготовка проекта
1. Запустите Eclipse IDE и выберите рабочую область (workspace) вне каталога исходного кода EDTL.
2. Откройте Window → Preferences → Java → Installed JREs. Добавьте JDK 21 и назначьте его для JavaSE-21 в разделе Execution Environments.
3. Откройте File → Import → General → Existing Projects into Workspace.
4. В поле Select root directory укажите каталог EDTL/xtext, включите Search for nested projects и выберите следующие проекты:
   - su.nsk.iae.edtl;
   - su.nsk.iae.edtl.ide;
   - su.nsk.iae.edtl.ui;
   - su.nsk.iae.edtl.target.
5. Оставьте Copy projects into workspace выключенным и нажмите Finish.
6. В проекте su.nsk.iae.edtl.target откройте файл su.nsk.iae.edtl.target.target. Дождитесь загрузки зависимостей и выберите Set as Target Platform.

#### 3. Генерация языковой инфраструктуры
1. В проекте su.nsk.iae.edtl откройте файл src/su/nsk/iae/edtl/Edtl.xtext.
2. Нажмите правой кнопкой мыши в редакторе грамматики и выберите Run As → Generate Xtext Artifacts.
3. Дождитесь завершения генерации (сообщение Done в Console).
4. Обновите импортированные проекты (F5). Убедитесь, что в модулях ядра, языковых сервисов и UI появились каталоги src-gen.
5. Включите Project → Build Automatically, выполните Project → Clean и дождитесь завершения сборки.
До генерации каталоги src-gen отсутствуют — это нормально. Если пункт Generate Xtext Artifacts недоступен, откройте Run → Run Configurations и выберите конфигурацию Generate Edtl (edtl) Language Infrastructure из проекта su.nsk.iae.edtl (каталог .launch).

#### 4. Запуск проекта
1. Откройте Run → Run Configurations.
2. В разделе Eclipse Application выберите конфигурацию Launch Runtime Eclipse.
3. Проверьте, что в качестве JRE выбран JDK 21, затем на вкладке Plug-ins выполните Validate Plug-ins.
4. Нажмите Run.

При успешном запуске откроется второй экземпляр Eclipse с подключённым редактором EDTL. Создайте проект и файл .edtl, как описано в разделе «Среда разработки».

### Веб-версия (Eclipse Theia)

#### 1. Системные требования

Для запуска на Windows 10/11 через Docker необходимо установить:

- WSL 2;
- Docker Desktop с поддержкой Docker Compose.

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

#### 4. Запуск проекта

После успешной сборки выполните:

```bash
docker compose up -d
docker compose ps
```

Откройте браузер и перейдите по адресу [http://localhost:3000](http://localhost:3000).

## Среда разработки

### Настольная версия — Eclipse IDE

Настольная интеграция использует редактор Xtext, диагностику Eclipse и встроенный механизм генерации при сборке проекта.

В запущенном экземпляре Eclipse создайте обычный проект через File → New → Project → General → Project. Добавьте к нему поддержку Xtext: при первом открытии файла `.edtl` подтвердите предложение добавить Xtext nature либо выберите Configure → Add Xtext Nature в контекстном меню проекта.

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

### Создание первой спецификации

1. Откройте веб-среду или запущенный экземпляр Eclipse IDE.
2. Создайте новый файл с расширением `.edtl`.
3. Напишите своё требование или скопируйте пример из раздела «Структура языка».
4. Сохраните файл (`Ctrl+S`).
5. Убедитесь в отсутствии ошибок в редакторе. В Eclipse при необходимости выполните Project → Build Project.
6. Откройте каталог `src-gen` (в Eclipse — внутри проекта, содержащего спецификацию).
7. Откройте сформированный файл `.ltl.csv`.

Статус `VALID` означает успешное прохождение статического анализа и преобразование спецификации в LTL.

