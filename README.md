# Учёт продаж и склад розничного магазина

REST API для сети магазинов одежды. Интерфейс приложения представлен Swagger UI: сервер не отдаёт HTML-страницы. В проекте используются Java 17, Spring Boot, Spring MVC, Spring Data JPA, PostgreSQL и Maven.

## Возможности

- Справочники категорий, поставщиков и магазинов, каталог с фильтрами и CRUD.
- Остатки товаров отдельно по магазинам, предупреждения при достижении порога (по умолчанию 5 шт.).
- Транзакционная продажа: строки продажи сохраняют цену на момент покупки, а нехватка товара отменяет операцию.
- История продаж с фильтрами по магазину и периоду, постраничная выдача.
- Топ-10 продаж по выручке, ABC-анализ и оценка дней до исчерпания остатка.
- Отчёт о выручке и экспорт XLSX; загрузка прайс-листа CSV с отчётом по ошибочным строкам.
- Аутентификация JWT в HttpOnly cookie. Access-токен не сохраняется на сервере; в базе сохраняется только SHA-256-хэш refresh-токена.
- CRUD пользователей, ролей и разрешений, централизованная обработка ошибок, валидация, логи и SSE-лента низких остатков.

## Запуск

Требуются JDK 17+ и PostgreSQL. Базу можно запустить через Docker Compose или использовать установленный PostgreSQL.

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

В Windows используйте `mvnw.cmd spring-boot:run`. При первом запуске таблицы создаются через Hibernate (`ddl-auto: update`). SQL-файл [sql/schema.sql](sql/schema.sql) описывает структуру базы. Если используете существующую базу, один раз выполните [sql/migration_permission_unique_pair.sql](sql/migration_permission_unique_pair.sql), чтобы разрешить сочетания одного ресурса с разными операциями, например `API READ` и `API WRITE`.

Для подключения к существующей локальной базе задайте параметры перед запуском. Укажите свои имя базы, пользователя и пароль:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/имя_базы'
$env:DB_USER = 'пользователь'
$env:DB_PASSWORD = 'пароль'
.\mvnw.cmd spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Проверка здоровья: http://localhost:8080/actuator/health

При первом запуске создаётся пользователь `admin` с паролем `admin123`, роли `ADMIN`, несколько базовых разрешений и три магазина. Это учётная запись для локальной демонстрации; пароль задаётся через `DataInitializer` и должен быть заменён до реального развёртывания. В production задайте переменные `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` (Base64-кодированный ключ достаточной длины), `PORT`, `COOKIE_SECURE=true`; включите HTTPS.

## Основные маршруты

| Маршрут | Назначение |
|---|---|
| `POST /api/auth/login`, `/refresh`, `/logout`, `GET /api/auth/me` | Вход, обновление cookie, выход, текущий пользователь |
| `/api/products` | CRUD каталога; параметры `category`, `supplier`, `search`, `lowStock` |
| `/api/categories`, `/api/suppliers`, `/api/stores` | CRUD справочников |
| `GET /api/inventory?storeId=&productId=` | Просмотр остатков; `PUT /api/inventory` устанавливает остаток; `DELETE /api/inventory/{storeId}/{productId}` удаляет запись остатка |
| `GET /api/inventory/alerts` | SSE события низкого остатка |
| `POST /api/sales`, `GET /api/sales?storeId=&from=&to=&page=&size=` | Регистрация продажи и история |
| `PUT /api/sales/{id}`, `DELETE /api/sales/{id}` | Изменение состава продажи или её удаление с возвратом количества на остаток; строки товара изменяются внутри продажи |
| `GET /api/analytics/top-products?period=month` | Топ-10 (`week`, `month`, `year`, `all`) |
| `GET /api/analytics/abc?from=&to=` | ABC по доле накопленной выручки (A до 80%, B до 95%, C — остаток) |
| `GET /api/analytics/stockout/{productId}?days=30` | Прогноз исчерпания по средним продажам за N дней |
| `GET /api/reports/revenue?from=YYYY-MM-DD&to=YYYY-MM-DD` | Выручка по продажам |
| `GET /api/reports/revenue/export?from=...&to=...` | XLSX выгрузка |
| `POST /api/import/supplier-price-list` | CSV с колонками `title,category,supplier,price` |
| `/api/users`, `/api/roles`, `/api/permissions` | CRUD доступа |

Продажа принимает JSON вида:

```json
{
  "storeId": 1,
  "items": [
    {"productId": 1, "quantity": 2},
    {"productId": 2, "quantity": 1}
  ]
}
```

Рекомендуемый сценарий: создать категорию, поставщика, товар и магазин; задать начальный остаток через `PUT /api/inventory`; войти; зарегистрировать продажу; проверить остаток, аналитику и отчёт.

## Модель классов

```mermaid
classDiagram
  Category "1" <-- "*" Product
  Supplier "1" <-- "*" Product
  Product "1" <-- "*" Inventory
  Store "1" <-- "*" Inventory
  Store "1" <-- "*" Sale
  User "1" <-- "*" Sale : cashier
  Sale "1" *-- "*" SaleItem
  Product "1" <-- "*" SaleItem
  User "*" -- "*" Role
  Role "*" -- "*" Permission
  User "1" <-- "*" RefreshToken
```

## Схема и GitHub

Схема базы включена в `sql/schema.sql`. После создания репозитория в GitHub добавьте его URL в отчёт вместе с этим README. Публичный GitHub-репозиторий не создаётся автоматически из локальной папки.

## Отчёт

В отчёт можно включить формулировку задания из варианта №1, приведённую выше диаграмму, ссылку на public GitHub после публикации, демонстрацию Swagger-сценария и выводы о транзакционном списании, аналитике и экспорте.
