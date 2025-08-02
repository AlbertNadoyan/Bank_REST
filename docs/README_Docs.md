# Документация

Bank Card Management System API

Система управления банковскими картами с поддержкой ролей, JWT-аутентификацией, CRUD-операциями для пользователей и карт, а также переводами между картами.

🔐 Аутентификация
POST /auth/login
Аутентификация пользователя. Возвращает JWT токен.
Request:
{
"username": "user",
"password": "password"
}

Response:
{
"jwt": "token_string"
}

POST /auth/register
Регистрация нового пользователя.
Request:
{
"username": "john",
"password": "securepass",
"enabled": true,
"role": ["ROLE_USER"]
}

👤 Пользователь (USER)
🔒 Требуется роль ROLE_USER
GET /user/cards
Получить список своих карт (поиск + пагинация).
Query Params: search, page, size

PUT /user/cards/{id}/block
Запрос на блокировку своей карты.

POST /user/cards/transfer
Перевод между своими картами.
Request:
{
"fromCardId": "uuid",
"toCardId": "uuid",
"amount": 100.00
}

GET /user/cards/{id}/balance
Получить баланс карты по ID.

🛠 Администратор (ADMIN)
🔒 Требуется роль ROLE_ADMIN

Users
POST /admin/users
Создание пользователя (админом).

GET /admin/users
Получить список всех пользователей.

GET /admin/users/{id}
Получить пользователя по ID.

PUT /admin/users/{id}
Обновить пользователя.

DELETE /admin/users/{id}
Удалить пользователя.

Cards
POST /admin/cards
Создание карты.

PUT /admin/cards/{id}/block
Блокировка карты.

PUT /admin/cards/{id}/activate
Активация карты.

DELETE /admin/cards/{id}
Удаление карты.

GET /admin/cards
Получение всех карт.

📆 Атрибуты карты
- Номер карты (зашифрован, отображается маской: **** **** **** 1234)
- Владелец
- Срок действия
- Статус: Активна, Заблокирована, Истек срок
- Баланс

⚖️ Безопасность
- JWT аутентификация
- Роли: USER, ADMIN
- Шифрование данных (например, номера карт)
- Маскирование номеров карт
- Ролевой доступ на уровне контроллеров

📂 База данных
- PostgreSQL (поддержка MySQL возможна)
- Liquibase миграции: src/main/resources/db/migration/changelog

📄 Документация
- Swagger UI / OpenAPI: http://localhost:8080/swagger-ui.html
- OpenAPI спецификация: docs/openapi.yaml

🚀 Запуск проекта
Docker Compose
docker-compose up

🔮 Технологии
- Java 17+
- Spring Boot
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL / MySQL
- Liquibase
- Docker / Docker Compose
- Swagger / OpenAPI

🔬 Тестирование
- Юнит-тесты в src/test/
- Покрытие ключевой бизнес-логики
- Использование MockMvc для REST контроллеров

✅ Оценка проекта
- Соответствие требованиям ТЗ
- Чистота архитектуры и кода
- Безопасность и валидация
- Обработка ошибок
- Покрытие тестами
- ООП и уровни абстракции

