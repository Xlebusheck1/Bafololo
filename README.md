# Bafololo

Сервис онлайн-заказа цветов. Лабораторные работы № 1–5.

Java 21, Spring Boot, Maven, PostgreSQL, Redis, Kafka.

Запуск PostgreSQL, Redis, Kafka и приложения в Windows:

```powershell
docker compose up -d --wait
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\mvnw.cmd spring-boot:run
```

PostgreSQL доступен на порту 5434. База `bafololo`, пользователь и пароль `bafololo`. Для подключения другой БД можно задать переменные `DB_URL`, `DB_USER` и `DB_PASSWORD`.

Hibernate создаёт и обновляет таблицы при запуске. Данные сохраняются в PostgreSQL между перезапусками приложения.

Redis доступен на порту 6380. При чтении каталога и заказов используется Cache-aside: если ключа нет в Redis, приложение читает данные из PostgreSQL и сохраняет JSON в кэше с TTL.

| Ключ | Время жизни |
| --- | --- |
| `bafololo:flowers:all` | 10 минут |
| `bafololo:bouquets:all` | 2 минуты |
| `bafololo:bouquet:{id}` | 2 минуты |
| `bafololo:order:{id}` | 1 минута |
| `bafololo:customerOrders:{id}` | 1 минута |

После успешной транзакции изменения каталога или заказов удаляются связанные ключи Redis. При следующем запросе кэш заполняется актуальными данными. При откате транзакции ключи остаются прежними.

Kafka доступна на порту 9092, топик `bafololo.orders`. Модуль заказов создаёт события `BouquetOrdered` при оформлении и `OrderDelivered` при доставке. Событие записывается в таблицу `order_outbox` в той же транзакции, что и изменение заказа. Отправитель повторяет попытку, если брокер недоступен.

Модуль каталога принимает события и сохраняет их в `processed_order_events`. Уникальные идентификаторы событий и пары заказа/типа не позволяют повторной доставке увеличить статистику. Эндпоинт статистики показывает количество заказанных и доставленных букетов с начала сбора событий.

При локальном Kafka в WSL с IPv6 перед запуском приложения можно задать `$env:KAFKA_BOOTSTRAP_SERVERS = '[::1]:9092'`.

В пятой лабораторной добавлены реактивные потоки Server-Sent Events на Project Reactor. Статистика букета отправляется клиенту сразу и повторно каждые две секунды. Чтение из блокирующего JPA обёрнуто в `Mono.fromCallable` и выполняется на `boundedElastic`, а повторные значения передаются через `Flux`.

Проверка потока: `curl.exe -N http://localhost:8080/api/bouquets/1/statistics/stream`.

Поток статуса заказа отправляет текущее состояние каждые две секунды и завершается после доставки или отмены. Пример: `curl.exe -N http://localhost:8080/api/orders/1/status/stream`. Клиент может параллельно менять статус обычным PATCH-запросом.

Связи таблиц:

- `bouquets` и `flowers` — многие ко многим через `bouquet_flowers`.
- `flower_orders` ссылается на `customers` и `bouquets`.

Создание заказа и изменение остатка выполняются в одной транзакции. При отмене заказа возврат остатка и изменение статуса также происходят в одной транзакции. Блокировки строк защищают от одновременного изменения одного остатка или заказа.

## Каталог

| Метод | URL | Действие |
| --- | --- | --- |
| POST | `/api/flowers` | Добавить цветок |
| GET | `/api/flowers` | Список цветов |
| DELETE | `/api/flowers/{id}` | Удалить цветок, если он не входит в букет |
| POST | `/api/bouquets` | Добавить букет |
| GET | `/api/bouquets` | Список букетов |
| GET | `/api/bouquets/{id}` | Получить букет |
| PUT | `/api/bouquets/{id}` | Изменить букет |
| GET | `/api/bouquets/{id}/statistics` | Статистика заказов по событиям Kafka |
| GET | `/api/bouquets/{id}/statistics/stream` | Поток статистики в формате SSE |

## Заказы и доставка

| Метод | URL | Действие |
| --- | --- | --- |
| POST | `/api/customers` | Добавить покупателя |
| POST | `/api/orders` | Создать заказ |
| GET | `/api/orders/{id}` | Получить заказ |
| GET | `/api/orders/{id}/status/stream` | Поток статуса доставки до завершения заказа |
| GET | `/api/customers/{id}/orders` | Заказы покупателя |
| PATCH | `/api/orders/{id}/status` | Изменить статус |

Для оформления заказа нужно добавить цветы, создать букет с остатком и зарегистрировать покупателя. В заказе передаются `customerId`, `bouquetId`, `quantity`, `deliveryAddress` и `deliveryDate` (ГГГГ-ММ-ДД).

При оформлении проверяется остаток букета, рассчитывается полная стоимость и уменьшается доступное количество. При отмене заказа количество возвращается в каталог. Статусы заказа: `CREATED`, `CONFIRMED`, `IN_DELIVERY`, `DELIVERED`, `CANCELLED`.

Пример обновления статуса: `{"status":"CONFIRMED"}`.

## Пример проверки API

После запуска можно выполнить запросы из PowerShell. В примере цена букета — 950 рублей, заказ на два букета стоит 1900 рублей.

```powershell
$api = 'http://localhost:8080/api'
$flower = Invoke-RestMethod "$api/flowers" -Method Post -ContentType 'application/json' -Body '{"name":"Rose","color":"Red","season":"All year","price":180}'
$bouquet = Invoke-RestMethod "$api/bouquets" -Method Post -ContentType 'application/json' -Body (@{name='Bouquet'; description='Roses'; price=950; category='Gift'; flowerIds=@($flower.id); availableQuantity=5} | ConvertTo-Json)
$customer = Invoke-RestMethod "$api/customers" -Method Post -ContentType 'application/json' -Body '{"name":"Ivan","phone":"+79990000000","email":"test@example.com"}'
$order = Invoke-RestMethod "$api/orders" -Method Post -ContentType 'application/json' -Body (@{customerId=$customer.id; bouquetId=$bouquet.id; quantity=2; deliveryAddress='Flower street, 10'; deliveryDate=(Get-Date).AddDays(1).ToString('yyyy-MM-dd')} | ConvertTo-Json)
Invoke-RestMethod "$api/orders/$($order.id)"
Invoke-RestMethod "$api/bouquets/$($bouquet.id)"
```
