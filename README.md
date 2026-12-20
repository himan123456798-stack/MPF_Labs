# MPF_Labs

Лабораторні роботи з дисципліни «Сучасні фреймворки програмування».

## Використані технології

- Java 21
- Maven
- Jetty 11 (лабораторні 1–2)
- Javalin 6.2.0 (лабораторна 3, окрема гілка)
- Spring Boot 3.3.4, Spring Core та вбудований Tomcat (лабораторна 4)
- Spring MVC (поточна лабораторна)
- Jakarta Servlet API
- JDBC
- H2 Database
- Jackson
- SLF4J
- Logback
- JUnit 5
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
| persistence | Доступ до бази даних через JDBC |
| web | HTTP-інтерфейс та обробка запитів |

## Збірка проєкту

```bash
mvn clean install
```

## Запуск застосунку

```bash
java -jar web/target/web-1.0-SNAPSHOT.war
```

Запускати з кореня проєкту після `mvn clean install`. Альтернативно можна запустити `sumdu.edu.ua.web.AppInit` з IntelliJ IDEA (JDK 21, working directory — корінь проєкту). Для лабораторних 1–2 використовувався Jetty (`mvn -pl web jetty:run`).

Каталог книг: http://localhost:8080/books

REST API: http://localhost:8080/api/books

Порт, назва застосунку та розмір сторінки за замовчуванням налаштовуються в `application.properties`. База H2 створюється в `data/catalog.mv.db` відносно робочої директорії; за потреби шлях можна перевизначити JVM-параметром `-Dlab.db.url=...`.

Spring Boot Parent підключено в кореневому POM. У поточній версії маршрути обробляє Spring MVC, а `DispatcherServlet` реєструється автоматично. Шар View не використовується. Попередні роботи збережено в їхніх Git-гілках.

## HTTP-контракти

| Метод | URL | Призначення |
|---|---|---|
| GET | /books, /api/books | Каталог книг у JSON |
| GET | /books/{id}, /api/books/{id} | Книга та відгуки у JSON |
| POST | /books, /api/books | Створення книги (JSON, 201) |
| POST | /comments, /api/comments | Створення відгуку (JSON, 201) |
| DELETE | /comments/{id}?bookId={bookId} | Видалення відгуку (204) |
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
обмежень, а JUnit - для перевірки бізнес-логіки. Тест `SpringBootIntegrationTest` запускає вбудований Tomcat на випадковому порту з окремою БД H2 у пам’яті та перевіряє біни, HTTP і зовнішню конфігурацію.

## Обробка помилок

| HTTP-статус | Опис |
|---|---|
| 400 | Некоректний запит |
| 404 | Ресурс не знайдено |
| 409 | Порушення бізнес-правила |
| 500 | Внутрішня помилка сервера |
