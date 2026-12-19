# Как запустить MVP (Windows)

## Что установить
1. **Python 3.11 или 3.12** — https://www.python.org/downloads/ (при установке отметьте «Add Python to PATH»).
2. **Java 21 (JDK)** — например, Eclipse Temurin 21: https://adoptium.net
3. **Maven** — проще всего открыть папку `backend` в IntelliJ IDEA Community: Maven там встроен.
   Без IDEA: https://maven.apache.org/download.cgi, распаковать и добавить папку `bin` в PATH.
4. (Необязательно) **Docker Desktop** — тогда всё запускается одной командой.

## Вариант 1. Без Docker (два окна терминала)

Окно 1 — NLP-сервис:
```
cd nlp-service
pip install -r requirements.txt
python -m app.train --data ../data/requests_seed.csv ../data/requests_author.csv
python -m uvicorn app.main:app --port 8000
```
Проверка: http://localhost:8000/docs — откроется страница API.

Окно 2 — бэкенд:
```
cd backend
mvn spring-boot:run
```
Откройте http://localhost:8080 — это интерфейс системы. База данных по умолчанию H2 в памяти, PostgreSQL ставить не нужно.

## Вариант 2. С Docker
```
docker compose up --build
```
Откройте http://localhost:8080. Здесь используется PostgreSQL.

## Тесты
```
cd nlp-service
python -m pytest
cd ../backend
mvn test
```

## Если что-то не работает
* `mvn` не найден → Maven не в PATH, запустите через IntelliJ (вкладка Maven → Plugins → spring-boot → run).
* В интерфейсе «Сервис временно недоступен» → не запущен NLP-сервис (окно 1).
* Ошибка компиляции Java → пришлите текст ошибки целиком.
