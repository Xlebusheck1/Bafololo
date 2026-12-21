# Bafololo

Сервис онлайн-заказа цветов. Лабораторная работа № 1.

Java 21, Spring Boot, Maven. Данные хранятся в памяти.

Запуск в Windows:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\mvnw.cmd spring-boot:run
```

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
