# Проектная работа: автоматизация тестирования WishList

**Тема:** Автоматизация функционального тестирования веб-приложения WishList:
UI- и API-тесты на Java.

**Объект тестирования:** https://wishlist.otus.kartushin.su
(UI — React SPA; API — https://api.wishlist.otus.kartushin.su)

## Стек

- Java 26, Maven
- JUnit 5 (Jupiter)
- Selenium WebDriver 4 — UI-тесты
- REST Assured — API-тесты
- Allure — отчётность (отчёт + скриншоты при падениях UI-тестов)
- WebDriverManager (автоустановка драйверов)
- Log4j2 (логи в консоль и файл `logs/autotests.log`)
- Паттерны: Page Object (+ компоненты модальных окон), Factory (WebDriverFactory + Enum)

## Автоматизированные функциональности

### UI (5 тестов)

| # | Функциональность | Тест |
|---|---|---|
| 1 | Регистрация нового пользователя | `RegistrationTest` |
| 2 | Авторизация (позитив + неверный пароль) | `LoginTest` (2 теста) |
| 3 | Создание списка желаний + сохранение после перелогина | `WishlistCreationTest` |
| 4 | Добавление подарка в список | `GiftTest` |
| 5 | Резервирование подарка + сохранение резерва после перелогина | `GiftTest` |

### API (11 тестов, REST Assured)

| Область | Тесты |
|---|---|
| Аутентификация | регистрация; логин + формат JWT; неверный пароль |
| Списки желаний | полный CRUD; без токена; без title; несуществующий id; IDOR |
| Подарки | создание + резерв + удаление; пустой storeUrl (F-02); без price |

Проверка сохранения данных в UI выполняется round-trip
(выход → повторный вход → данные на месте), без прямого доступа к БД.

Тестовые данные изолированы: имена генерируются с уникальным суффиксом,
созданные сущности удаляются в конце тестов.

## Структура

```
src/main/java/pages/     — Page Object: BasePage, LoginPage, RegisterPage,
                           WishlistsPage, WishlistPage,
                           компоненты CreateWishlistModal, AddGiftModal
src/test/java/           — BaseTest, WebDriverFactory, BrowserType,
                           RegistrationTest, LoginTest,
                           WishlistCreationTest, GiftTest
src/test/java/api/       — ApiBaseTest, AuthApiTest, WishlistApiTest, GiftApiTest
src/test/resources/      — log4j2.xml
```

## Запуск

```bash
mvn test                                  # все тесты: UI (Chrome headless) + API
mvn test -Dbrowser=firefox                # UI в Firefox (регистр не важен)
mvn test -Dheadless=false                 # видимый браузер
mvn test -Dtest=GiftTest                  # один тестовый класс
mvn test -Dbase.url=https://other.stand   # другой стенд UI
mvn test -Dapi.url=https://other.api      # другой стенд API
mvn test -Dlogin=user -Dpassword=pass     # другие учётные данные
```

### Удалённый запуск UI-тестов (Selenium Grid)

```bash
java -jar selenium-server-<version>.jar standalone
mvn test -Dremote.url=http://localhost:4444/wd/hub
```

### Allure-отчёт

```bash
mvn test
mvn allure:report    # отчёт: target/site/allure-maven-plugin/index.html
mvn allure:serve     # или открыть в браузере сразу (локальный сервер)
```

В отчёте: дерево Epic → Feature → Story, шаги тестов, вложения —
скриншот страницы при падении любого UI-теста.

## Результаты прогонов (2026-12-13)

| Режим | Команда | Результат |
|---|---|---|
| Chrome headless + API | `mvn test` | 16/16 ✅ |
| Firefox headless | `mvn test -Dbrowser=firefox` | UI 5/5 ✅ |
| Selenium Grid (standalone) | `mvn test -Dremote.url=http://localhost:4444/wd/hub` | UI 5/5 ✅ |

## Скриншоты Allure-отчёта

**Overview** — итог прогона (16 тестов, 100%):

![Allure Overview](docs/screenshots/allure-overview.png)

**Behaviors** — дерево Epic → Feature → Story:

![Allure Behaviors](docs/screenshots/allure-behaviors.png)

**Suites** — все тестовые классы UI и API:

![Allure Suites](docs/screenshots/allure-suites.png)

## Найденные при исследовании проблемы приложения

- **F-01.** Форма «Добавить подарок» требует заполнения «Описания»
  (HTML5 required), хотя по спецификации API поле необязательное —
  расхождение UI и API.
- **F-02.** Форма отправляет пустые строки в необязательных полях
  «Ссылка на магазин»/«Ссылка на изображение»; API отклоняет такой
  запрос (403, паттерн-валидация storeUrl), пользователь видит
  «Ошибка: Не удалось добавить подарок». Обход: заполнять ссылки
  валидными значениями. API-сторона проверки — тест
  `GiftApiTest.createGiftWithEmptyStoreUrlTest`.
- **F-03.** Кнопка «Выйти» в шапке — `<a role="button">`, а не
  `<button>`: ломает типовые локаторы, семантика недоступности.
- Прочие дефекты API (коды ошибок, IDOR, утечка stack trace)
  задокументированы в ДЗ 8 и учтены в API-тестах
  (негативные проверки принимают фактические коды с комментариями).
