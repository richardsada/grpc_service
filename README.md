# gRPC сервис с Tarantool

## Требования

- Java 17+
- Maven 3.8+
- Docker (для Tarantool)

## Быстрый старт

### 1. Запуск Tarantool

```bash
# Запуск контейнера
docker run --name mytarantool -p 3301:3301 -d tarantool/tarantool:latest

# Подключение к консоли
docker exec -it mytarantool console
```

### 2. Создание БД (в консоли Tarantool)

```lua
box.schema.space.create('KV', {if_not_exists = true})
box.space.KV:format({{name = 'key', type = 'string'}, {name = 'value', type = 'varbinary', is_nullable = true}})
box.space.KV:create_index('primary', {unique = true, parts = {'key'}, if_not_exists = true})
```

### 3. Сборка проекта

```bash
mvn clean package
```

Создаются два JAR:
- `target/gRPC-server.jar` — сервер
- `target/gRPC-client.jar` — клиент

### 4. Запуск

```bash
# Терминал 1: Сервер
java -jar target/gRPC-server.jar

# Терминал 2: Клиент
java -jar target/gRPC-client.jar
```

## API методы

- `put(key, value)` — сохранение
- `get(key)` — получение
- `delete(key)` — удаление
- `range(key_since, key_to)` — диапазон
- `count()` — количество записей
