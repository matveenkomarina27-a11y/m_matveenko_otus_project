# Проектная работа: автоматизация тестирования WishList

**Тема:** Автоматизация функционального тестирования веб-приложения WishList:
UI- и API-тесты на Java.

**Объект тестирования:** https://wishlist.otus.kartushin.su
(React SPA + REST API https://api.wishlist.otus.kartushin.su)

## Стек

- Java 26, Maven
- JUnit 5 (Jupiter)
- Selenium WebDriver 4
- WebDriverManager (автоустановка драйверов)
- Log4j2 (логи в консоль и файл `logs/autotests.log`)
- Паттерны: Page Object (+ компоненты модальных окон), Factory (WebDriverFactory + Enum)

## Автоматизированные функциональности

| # | Функциональность | Тест |
|---|---|---|
| 1 | Регистрация нового пользователя | `RegistrationTest` |
| 2 | Авторизация (позитив + неверный пароль) | `LoginTest` (2 теста) |
| 3 | Создание списка желаний + сохранение после перелогина | `WishlistCreationTest` |
| 4 | Добавление подарка в список | `GiftTest` |
| 5 | Резервирование подарка + сохранение резерва после перелогина | `GiftTest` |

Проверка сохранения данных выполняется round-trip через UI
(выход → повторный вход → данные на месте), без прямого доступа к БД.

Тестовые данные изолированы: имена пользователей, списков и подарков
генерируются с уникальным суффиксом; созданные списки удаляются
в конце тестов.

## Структура

```
src/main/java/pages/     — Page Object: BasePage, LoginPage, RegisterPage,
                           WishlistsPage, WishlistPage,
                           компоненты CreateWishlistModal, AddGiftModal
src/test/java/           — BaseTest, WebDriverFactory, BrowserType,
                           RegistrationTest, LoginTest,
                           WishlistCreationTest, GiftTest
src/test/resources/      — log4j2.xml
```

## Запуск

```bash
mvn test                                  # Chrome, headless
mvn test -Dbrowser=firefox                # Firefox (регистр не важен)
mvn test -Dheadless=false                 # видимый браузер
mvn test -Dbase.url=https://other.stand   # другой стенд
mvn test -Dlogin=user -Dpassword=pass     # другие учётные данные
```

### Удалённый запуск (Selenium Grid)

Любой Grid с WebDriver-протоколом, например локальный standalone:

```bash
java -jar selenium-server-<version>.jar standalone
mvn test -Dremote.url=http://localhost:4444/wd/hub
```

Версия браузера для Grid: `-Dbrowser.version=...`

## Результаты прогонов (2026-12-06)

| Режим | Команда | Результат |
|---|---|---|
| Chrome headless | `mvn test` | 5/5 ✅ |
| Firefox headless | `mvn test -Dbrowser=firefox` | 5/5 ✅ |
| Selenium Grid (standalone) | `mvn test -Dremote.url=http://localhost:4444/wd/hub` | 5/5 ✅ |

## Найденные при исследовании проблемы приложения

- **F-01.** Форма «Добавить подарок» требует заполнения «Описания»
  (HTML5 required), хотя по спецификации API поле необязательное —
  расхождение UI и API.
- **F-02.** Форма отправляет пустые строки в необязательных полях
  «Ссылка на магазин»/«Ссылка на изображение»; API отклоняет такой
  запрос (403, паттерн-валидация storeUrl), пользователь видит
  «Ошибка: Не удалось добавить подарок». Обход: заполнять ссылки
  валидными значениями.
- **F-03.** Кнопка «Выйти» в шапке — `<a role="button">`, а не
  `<button>`: ломает типовые локаторы, семантика недоступности.
