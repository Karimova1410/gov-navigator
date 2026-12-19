FROM python:3.12-slim
WORKDIR /app
COPY nlp-service/requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY nlp-service/ .
COPY data/ /data/
RUN python -m app.train --data /data/requests_seed.csv /data/requests_author.csv
EXPOSE 8000
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
