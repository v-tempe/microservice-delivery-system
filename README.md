# Микросервисная система поставщиков и доставки

Учебный проект: фрагмент распределённой информационной системы, состоящий из независимо запускаемых сервисов. Демонстрирует REST, реактивное программирование, синхронное и асинхронное взаимодействие, контейнеризацию, маршрутизацию, отдельные хранилища, обработку отказов и наблюдаемость.

## Архитектура

```
                         Client
                            │
                            ▼
                         Traefik (80)
                            │
                            ▼
                    API Gateway (8080)
                            │
          ┌─────────────────┼─────────────────┐
          ▼                 ▼                 ▼
   Supplier Service    Order Service    Delivery Service
        (8081)            (8082)            (8083)
          │                 │                 │
          ▼                 ▼                 ▼
     supplier_db        order_db         delivery_db
                            │
                            ▼
                       RabbitMQ
                            │
                            └──────────────→ Delivery Service
```

### Компоненты

| Компонент | Порт | Ответственность |
|---|---|---|
| Traefik | 80 | Внешний reverse proxy, маршрутизация по Docker labels |
| API Gateway | 8080 | Единая точка входа, маршрутизация по путям, корреляция запросов, агрегация health |
| Supplier Service | 8081 | Поставщики и товары, проверка доступности |
| Order Service | 8082 | Создание и хранение заказов, синхронный вызов Supplier, публикация `OrderCreated`, SSE-поток событий |
| Delivery Service | 8083 | Потребление `OrderCreated`, создание доставки, смена статусов, публикация `DeliveryStatusChanged` |
| RabbitMQ | 5672 / 15672 | Брокер сообщений |
| PostgreSQL | 5432 (внутри) | Отдельная БД на каждый сервис |

### Потоки данных

**Синхронный сценарий (создание заказа):**
```
Client → Traefik → Gateway → Order Service → Supplier Service (проверка товара)
```

**Асинхронный сценарий (создание доставки):**
```
Order Service → RabbitMQ (order.exchange / order.created) → Delivery Service
```

**Реактивный сценарий (SSE):**
```
Delivery Service → RabbitMQ (delivery.exchange / delivery.status.changed)
→ Order Service → SSE-поток → Client (GET /api/orders/{id}/events)
```

## Технологии

- Kotlin 2.4, Spring Boot 4.x, Gradle (Kotlin DSL)
- Spring Web MVC, Spring Data JPA, Spring AMQP (RabbitMQ)
- Spring Cloud Gateway (WebFlux)
- Resilience4j (timeout, retry, circuit breaker)
- PostgreSQL 16, RabbitMQ 4
- Traefik v3
- Docker Compose

## Запуск

```bash
docker compose up --build
```

После запуска:

| Что | URL |
|---|---|
| Traefik dashboard | http://localhost:8085 |
| RabbitMQ management | http://localhost:15672 (guest/guest) |
| Gateway | http://localhost:8080 |
| Health-агрегация | http://localhost:8080/api/health |

## Проверка сценария

### 1. Создать заказ

```bash
curl -X POST http://localhost/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 5}'
```

Ответ: `201 Created` с заказом (`id`, `status: CREATED`).

### 2. Проверить доставку

```bash
curl http://localhost/api/deliveries/{orderId}
```

Ответ: доставка с `orderId` и `status: CREATED`.

### 3. Сменить статус доставки

```bash
curl -X PATCH http://localhost/api/deliveries/{orderId}/status \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_TRANSIT"}'
```

Допустимые переходы: `CREATED → IN_TRANSIT → DELIVERED`.

### 4. Подписаться на события заказа (SSE)

```bash
curl -N -H "Accept: text/event-stream" http://localhost/api/orders/{orderId}/events
```

При смене статуса доставки в потоке появляется событие с новым статусом.

### 5. Проверить корреляцию запросов

```bash
curl -H "X-Request-ID: test-123" -X POST http://localhost/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 1}'

docker compose logs order-service | grep "test-123"
docker compose logs supplier-service | grep "test-123"
```

`test-123` должен быть виден в логах обоих сервисов.

### 6. Проверить отказоустойчивость

```bash
docker compose stop supplier-service
curl -X POST http://localhost/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 1}'
```

Запрос не зависает: срабатывает timeout/retry/circuit breaker, возвращается ошибка (503/409). После `docker compose start supplier-service` система восстанавливается.

## Идемпотентность

Повторная доставка события `OrderCreated` не создаёт вторую доставку. Реализовано через таблицу `processed_events` с `event_id` в качестве первичного ключа: consumer проверяет `existsById(event.eventId)` перед созданием доставки.

## Обработка отказов

- **Timeout**: `@TimeLimiter` (Resilience4j) — 2 секунды на вызов Supplier.
- **Retry**: `@Retry` — до 3 попыток с задержкой 500 мс.
- **Circuit Breaker**: `@CircuitBreaker` — размыкается при 50% ошибок за 6 вызовов, пауза 10 секунд.
- **Fallback**: при недоступности Supplier возвращается `false`, заказ не создаётся (409 Conflict).

## Корреляция запросов

- Gateway добавляет `X-Request-ID` (или пробрасывает существующий).
- Каждый сервис читает заголовок и кладёт в MDC.
- Шаблон логирования: `%d{yyyy-MM-dd HH:mm:ss} [%X{requestId}] %-5level %logger{36} - %msg%n`.
- `RestClient` в Order Service пробрасывает `X-Request-ID` в Supplier Service.

## Структура репозитория

```
.
├── docker-compose.yml
├── traefik/
│   └── traefik.yml
├── supplier/
├── order/
├── delivery/
├── gateway/
└── README.md
```

## Примечания

- Каждый сервис имеет собственную БД (`supplier_db`, `order_db`, `delivery_db`); прямой доступ к таблицам другого сервиса запрещён.
- RabbitMQ starter: `spring-boot-starter-rabbitmq` (не `amqp`) — в Spring Boot 4.x автоконфигурация RabbitMQ перенесена в отдельный модуль.
- Gateway 5.x: маршруты конфигурируются под `spring.cloud.gateway.server.webflux.routes`.