# HW1 Time App

## Що реалізовано
- `TimeServlet` відповідає на `GET /time`
- підтримка query параметра `timezone`
- `TimezoneValidateFilter` повертає `400 Invalid timezone` для невалідного значення
- підключений `Thymeleaf`
- збереження останнього валідного timezone в cookie `lastTimezone`
- якщо `timezone` не передано, сервлет бере timezone з cookie, а якщо cookie немає — `UTC`

## Приклади
- `http://localhost:8080/time`
- `http://localhost:8080/time?timezone=UTC+2`
- `http://localhost:8080/time?timezone=UTC-5`
