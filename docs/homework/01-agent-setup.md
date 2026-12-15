# Домашнее задание 01 — проверка настройки агента

# 1. Ответ агента на вопрос о правилах skill `rfr-page-object`

Вот правила skill `rfr-page-object`, относящиеся к **конструктору** и **проверкам**.

## Конструктор

Из раздела «Правила класса»:

- **Конструктор принимает только `Page` и больше ничего.** Это касается и компонентов.
- **Все локаторы — поля `private final Locator`, которые инициализируются в конструкторе из `page`.**
  - Если локатор зависит от параметра (строка таблицы по имени пользователя), в поле храни базовый локатор, а в методе уточняй его: `rows.filter(new Locator.FilterOptions().setHasText(username))`.
  - **Новые локаторы из `page` внутри методов не создавай.**
- **Все остальные поля — `private final`** (единственное исключение по видимости — `public static final String URL` у страницы).
- **Компонент подключается полем `private final Header header;`, создаётся в конструкторе `new Header(page)`** и открывается геттером `public Header header() { return header; }`.

## Проверки (раздел «Проверки»)

- **Все проверки живут в PO или компоненте, в методах с именем `checkThat...`** (`checkThatRegistrationSucceeded`, `checkThatFriendIsListed(String username)`).
- **Внутри — только web-first assertions Playwright**: `assertThat(locator).isVisible()`, `.hasText(...)`, `.hasCount(...)`, `assertThat(page).hasURL(...)` (`com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat`).
- **Никакой логики**: без `if`, циклов, вычислений, `try/catch`, ожиданий и чтения значений (`textContent()`, `isVisible()`). Допустимо только уточнить локатор поля (`filter`) и вызвать assertion.
- **Метод проверки помечен `@Step` и возвращает `this`.**
- **JUnit, AssertJ и Hamcrest в PO не используются.**

## Смежное (в «Правилах методов» и чек-листе)

- `@Step` — каждый публичный метод, **кроме геттеров компонентов** (геттер ничего не делает на странице и дал бы пустой шаг).
- Чек-лист подтверждает: «Конструктор принимает только `Page`; все локаторы — поля, созданные в конструкторе» и «Проверки только в `checkThat...`, внутри только web-first assertions».

Ключевой смысл: **конструктор — единственное место, где рождаются локаторы** (из единственного `Page`), а **проверки изолированы в `checkThat...` и содержат только ретраящие web-first assertions без какой-либо логики**.

# 2. Ответ агента через Playwright MCP
Снимок доступности для `http://localhost:3001` получен через Playwright MCP (`browser_snapshot`).

## Элементы на странице

| Роль (role) | Доступное имя (accessible name) | Примечание |
|---|---|---|
| `heading` | `Rangiffler logo Rangiffler` | level 2 |
| `img` | `Rangiffler logo` | логотип внутри заголовка |
| `generic` | `Rangiffler` | текст-обёртка |
| `paragraph` | `Share your best places with Rangiffler` | подзаголовок |
| `button` | `Login` | кликабельный |
| `separator` | `New here?` | разделитель с текстом |
| `generic` | `New here?` | текст-обёртка |
| `paragraph` | `If you don't have account, we're waiting for you to join our journey` | |
| `link` | `Register` | ведёт на `http://localhost:9001/register?theme=light` |

## Как использовать в PO (по skill)

Для ролей с именами — `getByRole` с именем, например:

```java
page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Rangiffler logo Rangiffler"))
page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"))
page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Register"))
```

Примечания:
- Заголовок и логотип «слиплись» в доступном имени заголовка (`Rangiffler logo Rangiffler`), а у ссылки «Register» доступное имя ровно `Register`.
- В консоли страницы 1 ошибка (0 предупреждений) — как и раньше на этой странице; на доступность элементов не влияет.

Хотите — пройду дальше по потоку (например, `Login` → страница `rfr-auth`) и выпишу роли/имена для формы входа и регистрации?