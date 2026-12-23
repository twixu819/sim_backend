# Система обліку SIM-карт 

Вебзастосунок для обліку SIM-карт, операторів, тарифів та їхніх статусів. Цей репозиторій містить вихідний код проєкту (Java/Spring Boot бекенд та вбудований веб-інтерфейс).

## Технології
* Java 17
* Spring Boot 3.5.3 (Web, Spring Data JPA, Actuator)
* H2 Database (файлова база даних `./data/simdb`)
* Hibernate / JaVers (аудит змін)
* Maven (збірка проєкту)

## Вимоги для запуску
* Встановлена **JDK 17** (або портативна копія в папці проєкту)

## Як запустити з вихідного коду

1. Відкрийте проєкт і дочекайтеся завантаження залежностей Maven.
2. Запустіть `SimBackendApplication.java`.
3. Дочекайтеся в консолі `Started SimBackendApplication`.

## Посилання
* **UI:** `http://localhost:8090/api/v1/`
* **Swagger:** `http://localhost:8090/api/v1/swagger-ui/index.html`
* **H2 Console:** `http://localhost:8090/api/v1/h2-console` (`jdbc:h2:file:./data/simdb`, user: `SA`)
