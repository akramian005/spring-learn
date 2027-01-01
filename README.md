# catalog: CRUD товаров, категорий и предложений, шаг за шагом

Учебный проект на Spring Boot. Главное здесь не итоговый код, а **история коммитов**.
Она показывает, как CRUD пишется постепенно: сначала «как получится», потом
ошибка, разбор, исправление и переписывание. Каждый коммит — маленький шаг.
В его описании сказано, что сделано, почему так, что сломалось и чему это научило.

Стек: Java 21, Spring Boot 3.5.16 (Web, Data JPA, Validation, Security), PostgreSQL
в Docker, Liquibase (миграции на SQL). Без Lombok, Swagger и тестов, чтобы ничего не
отвлекало от самого CRUD. Вход и права (Spring Security) добавлены в главе 14,
когда сам CRUD уже был готов.

## Как читать историю

```bash
git log --reverse --oneline     # оглавление: все шаги по порядку
git log --reverse               # все шаги с полными описаниями подряд
git show <hash>                 # один шаг: описание + что изменилось в коде
```

В IntelliJ IDEA: окно **Git → Log**. Выбираешь коммит и справа видишь описание
и изменённые файлы, двойной клик открывает diff.

Пометки в названиях коммитов:

| Пометка | Что значит |
|---|---|
| `[ОШИБКА]` | Код в этом коммите работает с ошибкой. В описании есть текст ошибки из лога и разбор причины. |
| `[ПРЕДУПРЕЖДЕНИЕ]` | Работает, но в логе есть предупреждение о проблеме. |
| `fix` | Исправление. Обычно чинит предыдущий коммит, иначе в описании сказано, откуда взялась ошибка. |

Посмотреть проект на любом шаге:

```bash
git checkout <hash>    # перейти на шаг
git checkout main      # вернуться к концу
```

Схема базы меняется от шага к шагу. Если запускаешь старый шаг, начинай с
чистой базы: `docker compose down -v && docker compose up -d`. До шага 2.12
таблицы создаёт сам Hibernate (`ddl-auto: update`), с 2.12 их создаёт Liquibase.

## Оглавление

**Глава 1. Каркас проекта**
- 1.1 Создаю проект: Spring Boot 3.5.16, Java 21, пока только web
- 1.2 [ОШИБКА] Первый эндпоинт GET /products с захардкоженным списком
- 1.3 fix: добавил геттеры в Product — Jackson увидел поля

**Глава 2. База данных и первый CRUD «на коленке»**
- 2.1 Поднимаю PostgreSQL в Docker (compose.yaml)
- 2.2 [ОШИБКА] Подключил Spring Data JPA и драйвер PostgreSQL — приложение не стартует
- 2.3 fix: указал в application.yml, где лежит база
- 2.4 Product становится сущностью JPA + ProductRepository; таблицу создаёт Hibernate
- 2.5 [ОШИБКА] Контроллер работает с базой: GET /products и POST /products
- 2.6 fix: protected конструктор без аргументов для Hibernate
- 2.7 [ОШИБКА] GET /products/{id} через findById(id).get()
- 2.8 fix: 404 вместо 500, если товара нет (orElseThrow + ResponseStatusException)
- 2.9 [ОШИБКА] PUT /products/{id}: ставлю id из URL и вызываю save()
- 2.10 fix: PUT сначала ищет товар, потом переносит в него поля
- 2.11 DELETE /products/{id} — первый CRUD целиком готов
- 2.12 Схемой базы теперь управляет Liquibase (SQL-миграции), Hibernate только проверяет
- 2.13 Профиль dev: application-dev.yml с локальной базой и логами SQL

**Глава 3. Слои и DTO**
- 3.1 Выношу логику из контроллера в ProductService
- 3.2 Внедрение зависимостей через конструктор вместо @Autowired на полях
- 3.3 fix: POST с полем "id" перезаписывал чужой товар — принимаю ProductRequest вместо сущности
- 3.4 Наружу отдаю ProductResponse, а не сущность Product
- 3.5 Конструктор Product только с обязательными полями, без id
- 3.6 POST отвечает 201 Created и заголовком Location
- 3.7 DELETE отвечает 204 No Content

**Глава 4. Валидация и обработка ошибок**
- 4.1 Валидация входных данных: spring-boot-starter-validation + @Valid
- 4.2 GlobalExceptionHandler: ошибки валидации с перечнем полей (InvalidField)
- 4.3 Своё исключение ProductNotFoundException вместо ResponseStatusException
- 4.4 Битый JSON и неверный тип параметра — тоже в формате ApiError
- 4.5 [ОШИБКА] Обработчик «на всё остальное»: @ExceptionHandler(Exception.class) -> 500
- 4.6 fix: обработчик Exception больше не превращает ошибки клиента в 500

**Глава 5. Категории**
- 5.1 Перед категориями: ProductNotFoundException -> общий NotFoundException
- 5.2 Категории: миграция 002, сущность Category, CategoryRepository
- 5.3 CRUD категорий целиком: сервис, DTO, контроллер

**Глава 6. Связь товара с категорией**
- 6.1 [ОШИБКА] Добавил category_id прямо в миграцию 001 — приложение не стартует
- 6.2 fix 6.1: колонку добавляю новым changeset-ом 003 — [ОШИБКА] теперь мешают старые данные
- 6.3 fix: миграция 003 в несколько шагов — сначала заполняю данные, потом NOT NULL
- 6.4 [ОШИБКА] Связь в коде: Product.category через @ManyToOne, категория в ответе
- 6.5 fix: товар создаётся с категорией — categoryId в запросе, конструктор Product(sku, name, price, category)
- 6.6 fix: удаление категории с товарами — 409 Conflict вместо 500

**Глава 7. Транзакции и Hibernate изнутри**
- 7.1 Выключаю open-in-view (spring.jpa.open-in-view: false)
- 7.2 [ОШИБКА] Делаю связь с категорией ленивой: @ManyToOne(fetch = LAZY)
- 7.3 fix: @Transactional на сервисах — весь метод работает в одной транзакции
- 7.4 Dirty checking: в update больше не нужен save()
- 7.5 Проблема N+1 в GET /products — лечу через @EntityGraph

**Глава 8. Даты создания и изменения**
- 8.1 [ОШИБКА] Поля createdAt / updatedAt в Product — забыл миграцию
- 8.2 fix: миграция 004 — колонки created_at / updated_at с DEFAULT now()
- 8.3 [ОШИБКА] Даты в ProductResponse: PUT возвращает старый updatedAt
- 8.4 fix: productRepository.flush() в update — ответ с актуальным updatedAt
- 8.5 Даты создания/изменения и для категорий — сразу правильно

**Глава 9. Пагинация, сортировка, фильтр**
- 9.1 [ПРЕДУПРЕЖДЕНИЕ] Пагинация GET /products через Pageable, отдаю Page как есть
- 9.2 fix: свой PageResponse<T> вместо сериализации PageImpl
- 9.3 [ОШИБКА] Сортировка по умолчанию и предел размера страницы
- 9.4 fix: сортировка по неизвестному полю — 400 вместо 500
- 9.5 Фильтр товаров по категории: GET /products?categoryId=3
- 9.6 Свой JPQL-запрос через @Query: один JOIN вместо двух
- 9.7 Пагинация и для категорий

**Глава 10. Уникальность и конфликты**
- 10.1 [ОШИБКА] Уникальность SKU и названия категории на уровне базы
- 10.2 fix 10.1: проверяю SKU до сохранения -> 409 — [ОШИБКА] теперь не работает обычный PUT
- 10.3 fix: при обновлении ищу дубль SKU среди ДРУГИХ товаров — existsBySkuAndIdNot
- 10.4 Уникальное название категории — сразу с учётом урока 10.2–10.3
- 10.5 Страховка от гонки: DataIntegrityViolationException -> 409

**Глава 11. Версия API**
- 11.1 Версия API в URL: /api/v1/products, /api/v1/categories

**Глава 12. Оглавление**
- 12.1 Этот README

**Глава 13. Товарные предложения (offers) — вложенный ресурс и конкурентные изменения**
- 13.1 Товарные предложения: миграция 007, сущность Offer, OfferRepository
- 13.2 [ОШИБКА] Вложенный ресурс /products/{productId}/offers: список и создание
- 13.3 fix: @PositiveOrZero на quantity — 400 с полем вместо 409 от базы
- 13.4 [ОШИБКА] Одно предложение: GET/PUT/DELETE /products/{productId}/offers/{offerId}
- 13.5 fix: предложение ищу по паре (offerId, productId) — чужое теперь 404
- 13.6 fix: удаление товара вместе с его предложениями — ON DELETE CASCADE
- 13.7 [ОШИБКА] @Version: добавил оптимистичную блокировку и решил, что этого хватит
- 13.8 fix: клиент присылает version, сервер сравнивает — устаревший PUT получает 409
- 13.9 fix: гонка двух PUT с одной version — 500 -> 409 (OptimisticLockingFailureException)
- 13.10 fix: неизвестное поле сортировки в запросах через @Query давало 500 — белый список полей
- 13.11 README: глава 13

**Глава 14. Spring Security: вход, пароли, роли**
- 14.1 [ОШИБКА] Подключил spring-boot-starter-security — закрылось всё, даже чтение каталога
- 14.2 fix 14.1: свой SecurityFilterChain — GET открыт всем — [ОШИБКА] изменения с паролем всё ещё 401
- 14.3 fix: выключаю CSRF и серверные сессии — REST API без cookie
- 14.4 [ОШИБКА] Пользователи в базе: таблица users, UserDetailsService — пароли храню как есть
- 14.5 fix: пароли только в виде хеша — PasswordEncoder с BCrypt
- 14.6 [ОШИБКА] Роли: менять каталог может только ADMIN — но и admin получает 403
- 14.7 fix: роль выдаю через roles() — право ROLE_ADMIN, admin снова проходит
- 14.8 [ОШИБКА] 401 и 403 в формате ApiError — но при неверном пароле path: "/error"
- 14.9 fix: свой entry point и для неверного пароля, /error открыт — ошибки больше не маскируются
- 14.10 [ОШИБКА] GET /api/v1/users/me — «кто я»; без пароля отвечает 500
- 14.11 fix: открываю на чтение только каталог, а не весь /api/v1/** — /users/me без пароля даёт 401
- 14.12 README: глава 14

**Глава 15. Нормализация входных строк**
- 15.1 [ОШИБКА] Пробелы по краям: strip() в компактном конструкторе DTO — но без проверки на null
- 15.2 fix: strip() только если значение есть; пустое описание -> null
- 15.3 [ОШИБКА] Миграция 011: чищу старые пробелы и добавляю CHECK — приложение не стартует
- 15.4 fix: миграция 011 сначала проверяет дубли (preconditions) — их разбирает человек
- 15.5 README: глава 15

**Глава 16. Общий BaseEntity**
- 16.1 [ОШИБКА] Общий BaseEntity для id и дат — забыл @MappedSuperclass, приложение не стартует
- 16.2 fix: @MappedSuperclass на BaseEntity — поля родителя снова колонки каждой таблицы
- 16.3 README: глава 16

## Запуск

```bash
docker compose up -d        # PostgreSQL 19 на localhost:5433 (postgres / postgres, база catalog)
./mvnw spring-boot:run      # приложение на localhost:8080, профиль dev включается по умолчанию
```

Запросы для проверки лежат в `http/*.http` (товары, категории, предложения, пользователи).
В IntelliJ IDEA их запускают кнопкой ▶ прямо из файла.

В профиле dev при старте создаются два пользователя (класс `DevUsersInitializer`):
`admin` / `admin` (роль ADMIN) и `user` / `user` (роль USER). Вход — HTTP Basic:

```bash
curl -u admin:admin http://localhost:8080/api/v1/users/me
```

Если категорий ещё нет, сначала создай категорию, потом товар в ней, потом
предложения этого товара.

## Итоговая структура

```
src/main/java/com/learn/catalog
├── CatalogApplication.java
├── common
│   ├── exception
│   │   ├── ApiError.java               единый формат ответа об ошибке
│   │   ├── InvalidField.java           одно неверное поле (для 400)
│   │   ├── BadRequestException.java    -> 400
│   │   ├── NotFoundException.java      -> 404
│   │   ├── ConflictException.java      -> 409
│   │   └── GlobalExceptionHandler.java @RestControllerAdvice (+ 409 на гонки: unique, @Version)
│   ├── persistence
│   │   └── BaseEntity.java             @MappedSuperclass: id, createdAt, updatedAt для всех сущностей
│   ├── security
│   │   ├── SecurityConfig.java         правила доступа, HTTP Basic, BCrypt, без сессий и CSRF
│   │   ├── RestAuthenticationEntryPoint.java  -> 401 в формате ApiError
│   │   ├── RestAccessDeniedHandler.java       -> 403 в формате ApiError
│   │   └── ApiErrorWriter.java         пишет ApiError из фильтров (UTF-8)
│   └── web
│       ├── PageResponse.java           формат ответа со страницей
│       └── SortValidator.java          белый список полей сортировки
├── category
│   ├── Category.java                   @Entity
│   ├── CategoryRepository.java
│   ├── CategoryService.java            @Transactional, бизнес-правила
│   ├── CategoryController.java         /api/v1/categories
│   └── dto/CategoryRequest.java, CategoryResponse.java
├── product
│   ├── Product.java                    @Entity, @ManyToOne(LAZY) Category
│   ├── ProductRepository.java          @EntityGraph, @Query, existsBy...
│   ├── ProductService.java
│   ├── ProductController.java          /api/v1/products
│   └── dto/ProductRequest.java, ProductResponse.java
├── offer
│   ├── Offer.java                      @Entity, @ManyToOne(LAZY) Product, @Version
│   ├── OfferRepository.java            поиск только в пределах товара
│   ├── OfferService.java               проверка version клиента
│   ├── OfferController.java            /api/v1/products/{productId}/offers
│   └── dto/CreateOfferRequest.java, UpdateOfferRequest.java, OfferResponse.java
└── user
    ├── User.java, Role.java            @Entity (таблица users), роль — enum ADMIN / USER
    ├── UserRepository.java
    ├── DatabaseUserDetailsService.java откуда Spring Security берёт пользователей
    ├── DevUsersInitializer.java        @Profile("dev"): тестовые admin и user
    ├── UserService.java
    ├── UserController.java             /api/v1/users/me
    └── dto/UserResponse.java           без пароля

src/main/resources
├── application.yml                     общие настройки (БД из переменных окружения)
├── application-dev.yml                 локальная БД + логи SQL
└── db/changelog
    ├── db.changelog-master.yaml
    └── changes/001…011-*.sql           миграции Liquibase
```

## API

Кто что может:

| Запросы | Доступ |
|---|---|
| GET каталога: `/api/v1/categories/**`, `/api/v1/products/**` (включая предложения) | все, без пароля |
| GET `/api/v1/users/me` | любой вошедший |
| всё остальное (POST, PUT, DELETE) | только роль ADMIN |

Нет пароля или он неверный — 401, нет прав — 403; оба ответа в том же формате
`ApiError`, что и остальные ошибки.

Пробелы по краям строк (`name`, `sku`, `seller`, `description`) убираются при
приёме запроса: `"  Телефоны "` сохранится как `"Телефоны"` и попадёт под проверку
уникальности. Пустое описание сохраняется как `null`. Строки с пробелами по краям
запрещены и в самой базе (`CHECK`).

| Метод | URL | Успех | Ошибки |
|---|---|---|---|
| GET | `/api/v1/products?page=0&size=20&sort=price,desc&categoryId=1` | 200, страница | 400 (неизвестная сортировка, неверный тип) |
| GET | `/api/v1/products/{id}` | 200 | 404 |
| POST | `/api/v1/products` | 201 + `Location` | 400, 404 (нет категории), 409 (sku занят) |
| PUT | `/api/v1/products/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/v1/products/{id}` | 204 | 404 |
| GET | `/api/v1/categories?page=0&size=20&sort=name` | 200, страница | 400 |
| GET | `/api/v1/categories/{id}` | 200 | 404 |
| POST | `/api/v1/categories` | 201 + `Location` | 400, 409 (имя занято) |
| PUT | `/api/v1/categories/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/v1/categories/{id}` | 204 | 404, 409 (в категории есть товары) |
| GET | `/api/v1/products/{productId}/offers?sort=quantity,desc` | 200, страница (по умолчанию сначала дешёвые) | 400 (неизвестная сортировка), 404 (нет товара) |
| GET | `/api/v1/products/{productId}/offers/{offerId}` | 200 | 404 (нет предложения у этого товара) |
| POST | `/api/v1/products/{productId}/offers` | 201 + `Location` | 400, 404 |
| PUT | `/api/v1/products/{productId}/offers/{offerId}` (в теле `version`) | 200 | 400, 404, 409 (version устарела) |
| DELETE | `/api/v1/products/{productId}/offers/{offerId}` | 204 | 404 |

Удаление товара удаляет и его предложения (`ON DELETE CASCADE`).

Сортировать можно только по полям из белого списка, иначе 400 со списком
допустимых полей:
товары — `id, sku, name, price, createdAt, updatedAt`; категории — `id, name, createdAt, updatedAt`;
предложения — `id, seller, price, quantity, createdAt, updatedAt`.

Любая ошибка приходит в одном формате:

```json
{
  "timestamp": "2026-12-27T21:54:12.101601Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/products",
  "invalidFields": [
    { "field": "sku",   "message": "must not be blank" },
    { "field": "price", "message": "must be greater than 0" }
  ]
}
```

## Что можно добавить дальше

- `@Version` и для товаров и категорий, а версию передавать в HTTP-заголовках
  `ETag` / `If-Match` вместо поля `version` в теле (как в 13.8).
- PATCH (частичное обновление) рядом с PUT.
- Поиск по названию и комбинированные фильтры (Specification / Criteria API).
- JWT вместо HTTP Basic, чтобы не отправлять пароль в каждом запросе.
- Тесты: в этом проекте их нет намеренно, чтобы история была только про CRUD.
