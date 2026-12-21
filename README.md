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

EDTL - язык формальной спецификации событийно-ориентированных требований к системам управления, ориентированный на применение методов динамической верификации.

## Структура языка

Требование (`REQ`) имеет шесть атрибутов: `TRIGGER`, `INVARIANT`, `FINAL`, `DELAY`, `REACTION`, `RELEASE`.

<p align="center">
  <img src="assets/language-structure.webp" alt="Структура спецификации EDTL и шесть атрибутов требования" width="780" />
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

Проект EDTL состоит из трёх основных компонентов:

- Ядро языка - обработка спецификаций EDTL, синтаксический и семантический анализ, преобразование в LTL.
- Языковой сервер - предоставление языковых сервисов через протокол LSP.
- Веб-среда разработки - интерфейс для работы со спецификациями EDTL на основе Eclipse Theia.

<details>
<summary><strong>Полное файловое дерево проекта</strong></summary>

<p align="center">
  <a href="assets/project-tree.png">
    <img src="assets/project-tree.png" alt="Полное файловое дерево EDTL с описанием файлов" />
  </a>
</p>

</details>

## Установка и запуск

### 1. Системные требования

Для запуска на Windows 10/11 необходимо установить:

- Docker Desktop с поддержкой Docker Compose;
- WSL 2;
- Git for Windows.

### 2. Загрузка проекта

Выполните в Git Bash:

```bash
git clone https://github.com/i-feel-so-sick/EDTL.git
cd EDTL
```

### 3. Подготовка Docker

Выполните в PowerShell от имени администратора:

```powershell
wsl --install
wsl --update
wsl --set-default-version 2
wsl --status
```

Если потребуется, перезагрузите компьютер. 

Запустите Docker Desktop и дождитесь запуска Docker Engine.

Проверьте доступность Docker и Docker Compose:

```bash
docker info
docker compose version
```

### 4. Сборка проекта

В корневом каталоге EDTL выполните:

```bash
docker compose --progress=plain build
```

### 5. Запуск проекта

После успешной сборки выполните:

```bash
docker compose up -d
docker compose ps
```

Откройте браузер и перейдите по адресу [http://localhost:3000](http://localhost:3000).

## Среда разработки

Интегрированная среда разработки EDTL представляет собой браузерное приложение на основе Eclipse Theia.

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
2. Создайте новый файл с расширением `.edtl`.
3. Напишите свое требование.
4. Сохраните файл (`Ctrl+S`).
5. Убедитесь в отсутствии ошибок в редакторе.
6. Откройте каталог `src-gen` в рабочей области.
7. Откройте сформированный файл `.ltl.csv`.

Статус `VALID` означает успешное прохождение статического анализа и преобразование спецификации в LTL.
