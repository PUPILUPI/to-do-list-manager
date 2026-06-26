# Домашнее задание (5–7 часов): “Resilient Secure HTTP Gateway”

Формат: одно приложение, в котором есть:
1) **Внутреннее API** (защищённое) — то, что будет оцениваться как “ваш сервис”
2) **Эмулятор внешнего API** (`/external/**`) — чтобы можно было отлаживать интеграцию без реального внешнего сервиса

---

# 1) Функциональные требования

## A. Внутреннее API (то, что защищаем)
### 1) Аутентификация/авторизация
- `POST /api/v1/auth/login` — логин (username/password) → возвращает JWT access token
- `GET /api/v1/profile` — доступ **только** роли `USER`
- `GET /api/v1/docs` — доступ **только** authority `READ_PRIVILEGE`

### 2) “Gateway” К внешнему сервису задач
Эндпоинты внутреннего API (они вызывают внешний сервис через `RestClient`):
- `POST /api/v1/tasks` → создаёт задачу во внешнем API
- `GET /api/v1/tasks/{id}` → читает задачу во внешнем API
- `GET /api/v1/tasks` → список задач с query params `completed`, `limit`
- `DELETE /api/v1/tasks/{id}` → удаление во внешнем API (ожидается 204)

### 3) Endpoint для проверки resilience-метрик
- Actuator: `/actuator/health`, `/actuator/metrics` (если подключите)

---
## B. Эмулятор внешнего API (для дебага RestClient + resilience)
Сделайте контроллер `ExternalApiController` по пути `/external/v1/**`, который:
- Поддерживает CRUD задач
- Умеет возвращать **201 + Location**, **204**, **404 с ProblemDetails**
- Имеет “нестабильные” эндпоинты для демонстрации:
  - `GET /external/v1/unstable?mode=timeout|500|429|html`  
  Где:
  - `timeout` — спит дольше таймаута клиента
  - `500` — отдаёт 500
  - `429` — отдаёт 429 + `Retry-After`
  - `html` — отдаёт 502 и `text/html`

---

# 2) Темы, которые обязательно должны проявиться в решении

## A) Spring Security (из лекции 9)
### Требования
1) `SecurityFilterChain` (без `WebSecurityConfigurerAdapter`)
2) Stateless:
   - `SessionCreationPolicy.STATELESS`
   - CSRF отключить **только** потому что API stateless
3) JWT:
   - `OncePerRequestFilter` читает `Authorization: Bearer <token>`
   - проверяет подпись и `exp`
   - устанавливает `SecurityContext`
4) Роли и права:
   - `/api/v1/profile` → `hasRole("USER")`
   - `/api/v1/docs` → `hasAuthority("READ_PRIVILEGE")`
5) Пароли:
   - `PasswordEncoder` BCrypt + pepper из файла пропертей
   - Нельзя хранить пароль в открытом виде

### Пользователи (допускается in-memory)
Минимум 2 пользователя:
- `user/password` → ROLE_USER
- `reader/password` → ROLE_USER + READ_PRIVILEGE

---

## B) RestClient + HTTP семантика (из лекции 10)
### Требования к HTTP-клиенту `ExternalTasksClient`
1) `baseUrl` в конфиге, дефолтные headers (User-Agent)
2) Query params собирать через `uriBuilder` (не конкатенацией)
3) Явно ставить:
   - `Content-Type: application/json` на POST/PUT/PATCH
   - `Accept: application/json` на ответы
4) Обработка:
   - `201 Created` + чтение `Location`
   - `204 No Content` через `.toBodilessEntity()`
   - 404 → распарсить ProblemDetails → бросить `TaskNotFoundException`
   - 5xx → `ExternalApiException`
   - неожиданный `Content-Type` (HTML вместо JSON) → залогировать ограниченное тело
5) Таймауты:
   - Connect timeout + read timeout

---

## C) Наблюдаемость/логирование (из Обеих лекций)
1) Фильтр, который ставит `traceId` в MDC:
   - берёт `X-Trace-Id` или генерирует
   - Кладёт в MDC
   - добавляет в response header `X-Trace-Id`
2) Access log:
   - `HTTP {method} {path} -> status={status} timeMs={ms} trace={traceId}`
3) Не логировать секреты:
   - JWT целиком нельзя
   - Только маска (первые/последние 6 символов)

---

## D) Resilience4j: Circuit Breaker + Rate Limiter (+ Retry/TimeLimiter по смыслу)
Нужно применить resilience **на методах**, которые зовут внешний сервис (в сервисе-обёртке над клиентом).

### Обязательное
1) `@RateLimiter(name="externalApi")`
2) `@CircuitBreaker(name="externalApi", fallbackMethod="...")`
3) Fallback:
   - Возвращает “graceful degradation” ответ (например, stub/кэш/сообщение)
   - сигнатура корректная: те же аргументы + `Throwable`
4) Конфигурация в `application.yml`:
   - Circuit breaker: sliding window, threshold, half-open, wait duration
   - Rate limiter: limitForPeriod, limitRefreshPeriod, timeoutDuration

---

# 3) Сценарии, которые должно быть легко проверить

## Безопасность
1) `POST /api/v1/auth/login` → получаем token
2) `GET /api/v1/profile` без token → 401 JSON
3) `GET /api/v1/profile` с token user → 200
4) `GET /api/v1/docs` с token user → 403
5) `GET /api/v1/docs` с token reader → 200

## HTTP интеграция
6) `POST /api/v1/tasks` → внешний вернул 201+Location; внутренний вернул созданное (и/или location)
7) `GET /api/v1/tasks/{id}` → норм
8) `GET /api/v1/tasks/999999` → внешний 404 ProblemDetails → внутренний возвращает осмысленную ошибку
9) `DELETE /api/v1/tasks/{id}` → внешний 204 → внутренний 204/200 (на ваше решение), без JSON парсинга
10) `GET /api/v1/tasks?completed=false&limit=10` → query params корректно кодируются

## Resilience
11) Быстро много раз дернуть внутренний endpoint (например, `GET /api/v1/tasks/{id}`) → ловим срабатывание **RateLimiter**
12) Включить “unstable mode=500” и дергать → **CircuitBreaker** должен перейти в OPEN после порога, а запросы должны падать быстро и идти в fallback
13) При mode=timeout (внешний сервис "не отвечает") → клиент должен обрываться по таймауту, а ошибки должны учитываться circuit breaker’ом

---

# 4) Рекомендуемая структура проекта
- `config/`
  - `SecurityConfig`
  - `RestClientConfig` (таймауты)
  - `ResilienceConfig` (если нужно)
- `security/`
  - `JwtUtils`
  - `JwtAuthFilter`
  - `RestAuthenticationEntryPoint`
- `api/` (внутренние контроллеры)
- `client/`
  - `ExternalTasksClient` (RestClient)
- `service/`
  - `TasksGatewayService` (обёртка над client + resilience annotations)
- `external/`
  - `ExternalApiController` (эмулятор)
- `dto/`
- `exception/`
  - `TaskNotFoundException`, `ExternalApiException`
  - `GlobalExceptionHandler` (`@RestControllerAdvice`)
- `logging/`
  - `TraceIdFilter`
  - `AccessLogFilter`

---

# 5) Критерии оценки (10 баллов)

## 1) Spring Security: фильтры, stateless, доступы (0–3)
- **3**: всё корректно (JWT filter, roles/authorities, entry point, stateless)
- **2**: в целом работает, но есть огрехи (например, authority/role путаются или 401 не JSON)
- **1**: работает частично
- **0**: по сути нет корректной защиты

## 2) JWT качество (0–1)
- **1**: проверка exp/подписи, Bearer с пробелом, SecurityContext ставится правильно
- **0**: токен фиктивный/не валидируется

## 3) RestClient формирование запросов (0–2)
- **2**: baseUrl, Accept/Content-Type, uriBuilder, список через ParameterizedTypeReference, Location/204 обработаны
- **1**: есть клиент, но пропущены важные нюансы (204/Location/query string)
- **0**: ошибки протокола/не работает

## 4) Ошибки и ProblemDetails (0–1)
- **1**: 404 → доменное исключение с detail из ProblemDetails; 5xx → своё исключение; safe logging тела
- **0**: ошибки “глотаются”/всё 500 без смысла

## 5) Наблюдаемость и безопасные логи (0–1)
- **1**: traceId MDC + header, access log, маскирование токена
- **0**: нет корреляции/утечки секретов

## 6) Resilience4j: RateLimiter (0–1)
- **1**: настроен и реально срабатывает; есть осмысленное поведение (например 429/сообщение)
- **0**: отсутствует или не работает

## 7) Resilience4j: CircuitBreaker + fallback (0–1)
- **1**: circuit breaker конфигурирован, реально переходит состояния, fallback корректной сигнатуры
- **0**: нет/не работает
