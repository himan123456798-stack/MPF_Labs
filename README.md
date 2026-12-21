# MPF_Labs

Лабораторні роботи з дисципліни «Сучасні фреймворки програмування».

## Використані технології

- Java 21
- Maven
- Jetty 11 (лабораторні 1-2)
- Javalin 6.2.0 (лабораторна 3, окрема гілка)
- Spring Boot 3.3.4, Spring Core та вбудований Tomcat (лабораторна 4)
- Spring MVC (лабораторна 5)
- Thymeleaf, i18n (лабораторна 6)
- FreeMarker, Spring Boot Starter Mail, Gmail SMTP (лабораторна 7)
- Jakarta Servlet API
- JDBC (лабораторні 1-7)
- Jakarta Persistence, Hibernate, Spring Data JPA, Flyway (лабораторна 8)
- H2 Database
- Jackson
- SLF4J
- Logback
- JUnit 5
- Mockito, Spring Boot Test, MockMvc, Spring AOP (лабораторна 10)
- ArchUnit

## Лабораторні роботи

### Лабораторна робота 1. Базовий вебзастосунок

- Створення вебзастосунку на основі Servlet API.
- Налаштування Maven та сервера Jetty.
- Підключення бази даних H2 через JDBC.
- Реалізація додавання та перегляду коментарів.
- Налаштування логування.

### Лабораторна робота 2. 3-рівнева архітектура

- Перехід до багатомодульного Maven-проєкту.
- Розділення застосунку на core, persistence та web.
- Створення доменних моделей та інтерфейсів портів.
- Реалізація JDBC-репозиторіїв.
- Пошук, сортування та пагінація книг.
- Додавання та видалення відгуків.
- Обмеження видалення відгуків протягом 24 годин.
- Централізована обробка HTTP-помилок.
- Логування INFO, WARN та ERROR.
- Автоматизовані тести JUnit та ArchUnit.

### Лабораторна робота 3. Мікрофреймворк Javalin

- Реалізація HTTP-рівня на Javalin 6.2.0.
- Повторне використання доменних моделей, сервісів та JDBC-репозиторіїв.
- REST-маршрути GET, POST і DELETE, query- та path-параметри через Context.
- JSON-відповіді та HTTP-статуси.
- Middleware `app.before()` для логування запитів.
- Централізована обробка винятків через `app.exception()`.
- HTML-клієнт каталогу на JavaScript Fetch API.
- Інтеграційний тест HTTP-маршрутів із тимчасовою H2 у пам'яті.
- Форматування вихідного коду попередніх робіт без зміни бізнес-логіки.

### Лабораторна робота 4. Spring Core & Boot

- Запуск застосунку через `@SpringBootApplication` та вбудований Tomcat.
- Реєстрація сервісів і репозиторіїв через `@Service` та `@Repository`.
- Ін’єкція залежностей через конструктор і поле (`@Autowired`).
- Конфігурація `@Configuration`, реєстрація сервлета та фільтра через `@Bean`, власний бін `Clock`.
- Ініціалізація БД через `@PostConstruct`, діагностика бінів через `@Component` / `ApplicationRunner`.
- Зовнішня конфігурація у `web/src/main/resources/application.properties`.
- Збереження маршрутів, JDBC та трирівневої архітектури лабораторної 2.
- Складання виконуваного WAR та інтеграційний тест Spring-контексту й HTTP.

Лабораторна 4 реалізована на базі ЛР 2 відповідно до методичних вказівок. ЛР 3 (Javalin) збережено в окремій гілці `lab3-javalin`; поточна версія використовує Spring Boot, а не Javalin. Рекомендована гілка: `lab4-spring-boot`.

### Лабораторна робота. Spring MVC (№4 за методичними вказівками)

- Заміна єдиного `BooksServlet` на `BooksController`, `BooksApiController` та `CommentsController`.
- Маршрутизація через `DispatcherServlet`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@DeleteMapping`.
- JSON через Jackson, ін'єкція залежностей через конструктори, валідація у сервісах core.
- `WebConfig` з `@EnableWebMvc`; централізоване оброблення помилок через `@RestControllerAdvice`.
- Збережено JDBC/H2, пагінацію, пошук, сортування та правило видалення відгуків протягом 24 годин.
- Гілка `lab5-spring-mvc` від попередньої `lab4-spring-boot` (номер гілки відрізняє дві роботи).

### Лабораторна робота 6. Шаблонізація у Spring MVC з Thymeleaf

- Серверний рендеринг HTML через `@Controller`, `Model` та Thymeleaf.
- Каталог книг (`books.html`), форма (`book-form.html`) і коментарі (`book-comments.html`).
- Зв’язування форми з `BookForm` через `th:object` і `th:field` без зміни доменного record `Book`.
- Умовний показ порожнього списку (`th:if`, `th:unless`), ітерація `th:each` та спільний фрагмент `fragments/header.html`.
- Українська, англійська та французька локалізації; `?lang=uk/en/fr`, cookie та `Accept-Language` за відсутності cookie.
- REST API попередньої роботи доступний за `/api/...`; бізнес-логіка та JDBC без змін.
- Рекомендована гілка: `lab6-thymeleaf` від `lab5-spring-mvc`.

### Лабораторна робота 7. FreeMarker та HTML-листи (Gmail SMTP)

- Окрема конфігурація FreeMarker для `mail-templates/`; веб-сторінки Thymeleaf без змін.
- `EmailTemplateProcessor` формує HTML за шаблоном `new_book.ftl`, що включає `layout/header.ftl` та `layout/footer.ftl`.
- `MailService` надсилає MIME-лист через JavaMailSender після збереження книги у `BooksController`.
- Динамічні поля, умовне позначення видань до 2000 року, форматована дата, логотип з GitHub raw URL, inline CSS та footer.
- Облікові дані SMTP передаються через змінні середовища; у репозиторії їх немає.
- `EmailTemplateTest` перевіряє рендеринг, умовний блок, екранування HTML та формування MIME-листа без реального SMTP.
- Рекомендована гілка: `lab7-freemarker` від `lab6-thymeleaf`.

#### Налаштування Gmail для лабораторної 7

Увімкнути двоетапну перевірку Google та створити App Password: https://myaccount.google.com/apppasswords.
У Run Configuration IntelliJ IDEA встановити змінні середовища:

| Змінна | Значення |
|---|---|
| `MAIL_USERNAME` | Власна адреса Gmail |
| `MAIL_PASSWORD` | 16-символьний App Password без пробілів |
| `MAIL_ADMIN` | Адреса отримувача (за замовчуванням MAIL_USERNAME) |
| `MAIL_ENABLED` | `true` для надсилання, за замовчуванням `false` |

Не додавати паролі до Git. За вимкненого SMTP шаблон рендериться, але лист не надсилається.
Після push гілки `lab7-freemarker` у публічний GitHub логотип доступний через raw URL у `application.properties`.
Для перевірки відкрити `/books/add`, додати книгу з роком 1998 та перевірити лист у Gmail і журнал застосунку.
Якщо SMTP поверне помилку, книга вже збережена; не повторювати додавання без перевірки каталогу.

### Лабораторна робота 8. Дані та персистентність

- Заміна власних JDBC-репозиторіїв на Spring Data JPA та Hibernate.
- `BookEntity`, `UserEntity`, `CommentEntity` у persistence; доменні моделі та порти залишаються у core.
- Зв’язки OneToMany / ManyToOne, LAZY, CascadeType.ALL для книги та її коментарів.
- Flyway: `V1__init.sql`, `V2__update.sql`, `V3__seed.sql` (структура, користувачі, початкові дані).
- Транзакційні сервіси, JPA-адаптери та сторінка коментарів користувача `/users/{id}/comments` або `/user/{name}`.
- Збережено пошук, пагінацію, локалізацію, FreeMarker для листів та правило видалення коментарів протягом 24 годин.
- Автор коментаря автоматично зіставляється з користувачем за іменем; це демонстраційна модель без автентифікації. Паролі позначено `{disabled}`.
- Нова БД `data/catalog-lab8.mv.db` не перезаписує БД попередньої роботи; старі дані автоматично не імпортуються.
- H2 Console: http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/catalog-lab8`, user `sa`, пароль порожній.
- Для перевірки відкрити `/user/student`, додати коментар від `student` до будь-якої книги та повторити перегляд.
- Гілка: `lab8-jpa-flyway`.

### Лабораторна робота 9. Spring Security

- Автентифікація за email та паролем, BCrypt, власний AppUserDetailsService у core.
- Ролі USER (перегляд) та ADMIN (CRUD книг і коментарів, REST API).
- Flyway V4/V5 оновлює таблицю users без зміни попередніх міграцій і без видалення коментарів.
- Старі акаунти без паролів залишаються заблокованими; їхні ідентифікатори та коментарі збережено.
- Thymeleaf: форми /login, /register, POST /logout, відображення імені та кнопок залежно від ролі.
- CSRF для HTML-форм; окремий stateless HTTP Basic для /api/** (гостю 401, USER 403).
- @PreAuthorize для змін у сервісах, аудит входу та виходу, шаблони помилок.
- Опційне підтвердження email: LAB_REQUIRE_VERIFICATION=true разом з MAIL_ENABLED=true та налаштуваннями SMTP з лабораторної 7. За замовчуванням акаунт активний одразу для локальної перевірки.
- H2 Console вимкнено, щоб не обходити авторизацію.
- Гілка: `lab9-spring-security`.

Для першого запуску встановити `LAB_ADMIN_PASSWORD` (власний пароль, не менше 6 символів), за потреби `LAB_ADMIN_EMAIL` (типово admin@example.com). Адміністратор створюється лише якщо акаунт відсутній. Не зберігати пароль у Git. Для зміни пароля наявного адміністратора потрібна окрема контрольована процедура.

Для браузера: http://localhost:8080/login. Зареєструвати звичайного користувача через /register. API перевіряти в Postman за допомогою Basic Auth; використовувати HTTPS поза локальним середовищем. Старі HTTP-приклади попередніх робіт потребують автентифікації.

### Лабораторна робота 10. Spring Testing та AOP

- Власні бізнес-винятки, перевірка параметрів видалення та тексту коментарів.
- `CommentService.delete(bookId, commentId, createdAt)` перевіряє параметри перед доступом до репозиторію, а також фактичну дату з БД.
- `ServiceConfig` реєструє сервіс як Spring-бін. Попередні REST-маршрути та права ADMIN збережено.
- `GlobalApiExceptionHandler` повертає JSON `{"error":"..."}` зі статусами 400 або 404.
- `CommentServiceLoggingAspect` та `ServiceTimingAspect` логують виклики і тривалість виконання.
- `MvcExceptionHandler` перенаправляє помилки введення тексту на `/comments/error`.
- 15 юніт-тестів Mockito та 6 інтеграційних тестів MockMvc; тестова БД H2 у пам'яті.
- Запуск усіх тестів: `mvn clean test`. Для ручної перевірки увійти як ADMIN, додати коментар і видалити його. У DevTools можна змінити приховані поля `createdAt` або `bookId` перед відправленням форми, щоб перевірити HTTP 400. CSRF-захист залишається увімкненим.
- Межа 24 години: рівно 24 години дозволено, більше 24 годин - заборонено.

## Структура проєкту

    MPF_Labs/
    |-- core/
    |   |-- src/main/java/
    |   |-- src/test/java/
    |   `-- pom.xml
    |-- persistence/
    |   |-- src/main/java/
    |   |-- src/main/resources/
    |   |-- src/test/java/
    |   `-- pom.xml
    |-- web/
    |   |-- src/main/java/
    |   |-- src/main/resources/
    |   |-- src/main/webapp/
    |   |-- src/test/java/
    |   `-- pom.xml
    |-- .gitignore
    |-- README.md
    `-- pom.xml

## Призначення модулів

| Модуль | Призначення |
|---|---|
| core | Доменні моделі, порти та бізнес-логіка |
| persistence | Доступ до бази даних через Spring Data JPA, Hibernate та Flyway |
| web | HTTP-інтерфейс та обробка запитів |

## Збірка проєкту

```bash
mvn clean install
```

## Запуск застосунку

```bash
java -jar web/target/web-1.0-SNAPSHOT.jar
```

Запускати з кореня проєкту після `mvn clean install`. Альтернативно можна запустити `sumdu.edu.ua.web.AppInit` з IntelliJ IDEA (JDK 21, working directory - корінь проєкту). Для лабораторних 1-2 використовувався Jetty (`mvn -pl web jetty:run`).

Каталог книг: http://localhost:8080/books

REST API: http://localhost:8080/api/books

Порт, назва застосунку та розмір сторінки за замовчуванням налаштовуються в `application.properties`. База H2 створюється в `data/catalog-lab8.mv.db` відносно робочої директорії; за потреби шлях можна перевизначити JVM-параметром `-Dlab.db.url=...`.

Spring Boot Parent підключено в кореневому POM. У поточній версії маршрути обробляє Spring MVC, а `DispatcherServlet` реєструється автоматично. HTML-сторінки формуються Thymeleaf; REST API окремо повертає JSON. Попередні роботи збережено в їхніх Git-гілках.

## HTTP-контракти

| Метод | URL | Призначення |
|---|---|---|
| GET | /books | Каталог книг (HTML) |
| GET | /books/add, /books/new | Форма додавання книги (HTML) |
| POST | /books, /books/add | Створення книги з форми (302) |
| GET | /comments?bookId={id} | Коментарі до книги (HTML) |
| POST | /comments, /comments/delete | Додавання або видалення коментаря (302) |
| GET | /books/{id} | Перенаправлення до коментарів (302) |
| GET | /api/books, /api/books/{id} | Каталог або книга з коментарями (JSON) |
| GET | /users/{id}/comments, /user/{name} | Коментарі користувача (HTML) |
| PUT | /api/books/{id} | Оновлення книги (JSON) |
| DELETE | /api/books/{id} | Видалення книги та її коментарів (204, без commentId) |
| POST | /api/books, /api/comments | Створення книги або коментаря (JSON, 201) |
| DELETE | /api/comments/{id}?bookId={bookId} | Видалення відгуку (204) |
| DELETE | /api/books/{id}?commentId={commentId} | Сумісний маршрут видалення |
| POST | /books/{id} | Сумісний маршрут для HTML-форми (302) |

Приклади запитів: `requests.http`.

Параметри каталогу:

- q - пошуковий запит.
- page - номер сторінки.
- size - кількість записів на сторінці.
- sort - параметр сортування.

## Тестування

```bash
mvn clean test
```

ArchUnit використовується для перевірки архітектурних
обмежень, а JUnit - для перевірки бізнес-логіки. Тест `SpringBootIntegrationTest` запускає вбудований Tomcat на випадковому порту з окремою БД H2 у пам’яті та перевіряє біни, HTTP, зовнішню конфігурацію, HTML-сторінки, форми, коментарі та локалізацію.

## Обробка помилок

| HTTP-статус | Опис |
|---|---|
| 400 | Некоректний запит |
| 404 | Ресурс не знайдено |
| 409 | Інші конфлікти бізнес-логіки (винятки видалення коментарів у лабораторній 10 повертають 400) |
| 500 | Внутрішня помилка сервера |

## Комплексна лабораторна робота - розгортання на Render

Збережено модулі core, persistence та web, MVC, JPA, Spring Security, обробку винятків і тести. Для локального запуску використовується H2, а профіль `prod` підключає керовану PostgreSQL на Render через JDBC та застосовує п'ять наявних Flyway-міграцій. Hibernate перевіряє схему в режимі `validate`.

- JDK 21, Spring Boot 3.3.4, Maven, виконуваний JAR.
- `web/Dockerfile` - багатоетапна Docker-збірка з контекстом у корені проєкту.
- `.github/workflows/deploy.yml` - тести, JAR-артефакт, перевірка запуску з PostgreSQL і перенесення перевіреного коміту з `predeploy` у `deploy`.
- Resend HTTP API - підтвердження реєстрації і повідомлення про нові книги; секрети передаються через змінні середовища.
- `/actuator/health` - публічна перевірка стану; `/actuator/metrics` та `/actuator/info` - лише для адміністратора.
- За правилами ЛР9-10 звичайний користувач переглядає каталог і коментарі; адміністратор додає та видаляє коментарі, керує книгами. REST API доступний адміністратору.

### Складання

```bash
mvn clean install
mvn clean package -pl web -am
```

### Render

Web Service: Docker, гілка `deploy`, Root Directory - порожнє, Dockerfile Path - `./web/Dockerfile`, Docker Build Context Directory - `.`, Health Check Path - `/actuator/health`. PostgreSQL та Web Service повинні бути в одному регіоні.

Змінні середовища: `SPRING_PROFILES_ACTIVE=prod`, `SPRING_DATASOURCE_URL=jdbc:postgresql://HOST:5432/DATABASE`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `APP_BASE_URL`, `APP_MAIL_ADMIN`, `RESEND_API_KEY`, `MAIL_FROM`, `LAB_ADMIN_EMAIL`, `LAB_ADMIN_PASSWORD`, `PORT=8080`. Для безкоштовного контейнера можна використати `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=55.0 -XX:ActiveProcessorCount=2`.

Адміністратор створюється при першому запуску, якщо задано `LAB_ADMIN_PASSWORD`. Для перевірки реєстрації використовуйте окрему від адміністратора адресу, що дозволена Resend. Реальні паролі, токени та API-ключі не зберігати в репозиторії. Публічний URL додати після успішного розгортання.
