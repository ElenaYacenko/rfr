# rfr-e2e: заметки для агента

E2E-тесты Rangiffler на JUnit 6, Playwright Java и Allure 3. Общие для сервисов правила — в корневом [AGENTS.md](../AGENTS.md).

## Команды

Тестам нужен весь запущенный стек (см. корневой `AGENTS.md`).

```bash
./gradlew e2e                                                                 # все тесты, всегда перезапуск
./gradlew :rfr-e2e:test                                                       # все тесты; Gradle пропустит их, если код не менялся
./gradlew :rfr-e2e:test --tests 'io.student.rangiffler.test.auth.LoginTest'   # один класс
./gradlew :rfr-e2e:test --tests '*LoginTest.letsExistingUserSignIn'           # один метод
./gradlew e2eReport                                                            # тесты + Allure-отчёт (строится даже при падении тестов)
./gradlew :rfr-e2e:allureReport                                               # или allureServe
```

## Устройство

- Тесты находятся в `src/test/java/io/student/rangiffler/test`.
- AspectJ weaver подключается как `-javaagent` для шагов Allure (`build.gradle`).
- Параллельный запуск JUnit настраивается в `src/test/resources/junit-platform.properties`: сейчас выключен, при включении — фиксированный параллелизм 3.
- CI на PR запускает для модуля только `:rfr-e2e:testClasses` — без стенда тесты не запускаются.
- Push в `hw/**` собирает модуль только если пуш затронул файлы `rfr-e2e/`.
