# Store Microservices

Микросервисное приложение "Интернет-магазин" для темы КТ-7.

## Состав

- `user-service` - CRUD пользователей и JWT-аутентификация.
- `product-service` - CRUD товаров.
- `order-service` - создание и просмотр заказов, OpenFeign + Hystrix.
- PostgreSQL - три базы данных через init-скрипт.
- Prometheus + Grafana - метрики через Spring Boot Actuator.
- Elasticsearch + Logstash + Kibana - сбор логов.
- Kubernetes-манифесты для развёртывания сервисов.

## Технологии

- Java 11
- Maven
- Spring Boot 2.3.12
- Spring Cloud OpenFeign
- Hystrix
- PostgreSQL
- Docker Compose
- Kubernetes

## Быстрый запуск

```bash
mvn clean test
docker compose up -d --build
```

После запуска:

- `user-service`: `http://localhost:8081`
- `product-service`: `http://localhost:8082`
- `order-service`: `http://localhost:8083`
- `Swagger user-service`: `http://localhost:8081/swagger-ui/index.html`
- `Swagger product-service`: `http://localhost:8082/swagger-ui/index.html`
- `Swagger order-service`: `http://localhost:8083/swagger-ui/index.html`
- `Prometheus`: `http://localhost:9090`
- `Grafana`: `http://localhost:3000` (`admin/admin`)
- `Kibana`: `http://localhost:5601`

## Первичный сценарий проверки

1. Зарегистрировать пользователя через `POST /users` или использовать встроенного `admin/admin`.
2. Получить JWT через `POST /auth/login`.
3. Передавать `Authorization: Bearer <token>` в `product-service` и `order-service`.
4. Создать заказ через `POST /orders`.

Пример логина:

```json
POST /auth/login
{
  "username": "admin",
  "password": "admin"
}
```

Пример создания заказа:

```json
POST /orders
Authorization: Bearer <token>
{
  "userId": 1,
  "productId": 1,
  "quantity": 2
}
```

## Kubernetes

Сначала собрать Docker-образы локально:

```bash
docker build -f user-service/Dockerfile -t user-service:latest .
docker build -f product-service/Dockerfile -t product-service:latest .
docker build -f order-service/Dockerfile -t order-service:latest .
```

Затем применить манифесты:

```bash
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/postgres-configmap.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/user-service.yaml
kubectl apply -f k8s/product-service.yaml
kubectl apply -f k8s/order-service.yaml
```
