# Учёт продаж и склад розничного магазина

REST API для небольшой розничной сети (1–5 магазинов). Проект реализован на Java 17, Spring Boot, Maven и PostgreSQL. Взаимодействие с приложением выполняется через Swagger UI; HTML-фронтенд отсутствует.

## Функциональность

- каталог товаров с категориями и поставщиками;
- учёт магазинов;
- остатки товаров отдельно по каждому магазину;
- регистрация продаж с автоматическим списанием остатков;
- проверка наличия товара перед продажей: если остатка недостаточно, операция откатывается;
- история продаж с фильтрами по магазину и периоду;
- топ товаров по выручке и ABC-классификация;
- прогноз количества дней до исчерпания остатка на основе продаж за выбранное число дней;
- выгрузка отчёта по выручке в XLSX;
- пользователи, роли и разрешения, JWT в HttpOnly-cookie;
- логирование HTTP-запросов и предупреждения в журнале при остатке товара не более пяти единиц.

## Запуск

1. Требуется JDK 17+ и PostgreSQL.
2. Создать базу данных `retail_store`.
3. В корне проекта создать файл `.env` со следующими параметрами:

   ```env
   DB_URL=jdbc:postgresql://localhost:5432/retail_store
   DB_USERNAME=postgres
   DB_PASSWORD=your_password
   JWT_TOKEN=your_secret_key
   COOKIE_SECURE=false
   ```

   Указать собственный пароль PostgreSQL и секретный JWT-ключ. Файл `.env` не публикуется в GitHub.

4. Перед запуском приложения передать значения из `.env` в переменные окружения. В PowerShell выполнить:

   ```powershell
   Get-Content .env | ForEach-Object {
       $name, $value = $_ -split '=', 2
       [Environment]::SetEnvironmentVariable($name.Trim(), $value.Trim(), 'Process')
   }
   ```

5. Запустить приложение:

   ```bash
   ./mvnw spring-boot:run
   ```

   На Windows: `.\mvnw.cmd spring-boot:run`.

6. Swagger UI: <http://localhost:8081/swagger-ui/index.html>.

Для HTTPS-развёртывания установить `COOKIE_SECURE=true`.

Для запуска PostgreSQL через Docker Compose предусмотрен файл `docker-compose.yml`. Перед запуском необходимо указать `DB_USERNAME` и `DB_PASSWORD` в `.env`, затем выполнить:

```bash
docker compose up -d
```

## Начальные учётные записи

При первом запуске создаются роли `ADMIN`, `MANAGER`, `MODERATOR`, `USER` и тестовые пользователи:

- `admin` / `admin`
- `manager` / `manager`
- `user` / `user`

Измените пароли перед использованием вне локальной учебной среды.

## Основные API-маршруты

| Метод | Маршрут | Назначение |
|---|---|---|
| GET, POST, PUT, DELETE | `/api/products` | Каталог товаров и CRUD |
| GET, POST, PUT, DELETE | `/api/categories` | Категории |
| GET, POST, PUT, DELETE | `/api/suppliers` | Поставщики |
| GET, POST, PUT, DELETE | `/api/stores` | Магазины |
| GET, POST, PUT, DELETE | `/api/inventory` | Остатки товаров по магазинам |
| GET, POST | `/api/sales` | История и регистрация продаж |
| GET | `/api/analytics/top-products?period=month` | Топ-10 товаров |
| GET | `/api/analytics/abc` | ABC-анализ |
| GET | `/api/analytics/stock-forecast/{productId}?days=30` | Прогноз остатка |
| GET | `/api/reports/revenue/export?format=xlsx` | Экспорт отчёта |
| GET, POST, PUT, DELETE | `/api/users`, `/api/roles`, `/api/permissions` | Управление доступом |

Продажу можно зарегистрировать через `POST /api/sales`:

```json
{
  "storeId": 1,
  "cashierId": 1,
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 3, "quantity": 1 }
  ]
}
```

## Диаграмма классов

Исходник диаграммы классов находится в `docs/class-diagram.mmd` (Mermaid).

## База данных

Hibernate создаёт и обновляет таблицы JPA-сущностей при запуске. Файл `database/schema.sql` содержит SQL-описание основных таблиц. Полный дамп локальной базы данных находится в `database/retail_store_dump.sql`.

Для создания нового дампа локальной БД:

```bash
pg_dump -h localhost -p 5432 -U postgres -F p -f database/retail_store_dump.sql retail_store
```

## Проверка

После запуска проверьте авторизацию через `/api/auth/login`, создайте категории, поставщиков, магазины и товары, задайте начальные остатки через `POST /api/inventory`, затем зарегистрируйте продажу. Убедитесь, что остаток товара уменьшился. Попробуйте продать количество больше остатка: операция должна завершиться ошибкой, а остаток остаться без изменений.

Для запуска автоматических тестов выполните:

```bash
./mvnw test
```

На Windows: `.\mvnw.cmd test`.