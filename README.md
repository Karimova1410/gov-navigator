# Bilingual Navigator for Public Services of the Kyrgyz Republic

Diploma project, Ala-Too International University (Computer Science).
Author: Roza Karimova · Supervisor: Dr. Burul Shambetova

A citizen writes a free-text request in **Kyrgyz, Russian or mixed language**
("Балам төрөлдү, кандай документтер керек?"). The system detects the language,
recognises the **life situation** and shows the ordered list of public services
with the responsible agency, where to apply and links to official channels.
It does **not** provide services itself and does not replace Tunduk: it guides
people to them. All answers come from a verified catalogue, never from the model.

## Architecture

```mermaid
flowchart LR
  U[Web UI] -->|POST /api/ask| B[Backend<br/>Java 21, Spring Boot]
  B -->|POST /classify| N[NLP service<br/>Python, FastAPI]
  B --> D[(PostgreSQL<br/>catalogue, anonymised logs)]
```

| Component | Folder | Responsibility |
|---|---|---|
| Web UI | `backend/src/main/resources/static` | Request input, answer with steps, sources and check dates |
| Backend | `backend` | REST API, catalogue, answer building, masking personal data in logs |
| NLP service | `nlp-service` | Language detection (ky / ru / mixed), classification, confidence, out-of-scope |
| Data | `data` | Labelled requests (`text, language, label, source`) |

## MVP status (Pre-defence I)

| Function | Status |
|---|---|
| FR1 Free-text request in KG / RU / mixed | Done |
| Language detection (rule-based) | Done |
| FR2 Life-situation classification + out-of-scope (TF-IDF + logistic regression) | Done (baseline) |
| FR3 Ordered services with agency and links | Done for 5 situations |
| FR4 Source and check date for each answer | Done in UI; entries are being verified |
| NFR3 Anonymised request logs | Done |
| Catalogue of 10–15 situations | In progress |
| FR5 Admin editing of the catalogue | Planned |
| Model comparison: XLM-R, LaBSE, LLM (RQ1, RQ2) | Planned (Jan–Mar 2027) |
| Deployment, user evaluation (RQ3) | Planned (Apr–May 2027) |

## Run

**With Docker** (easiest): `docker compose up --build`, then open http://localhost:8080

**Without Docker** (two terminals):

```bash
# 1. NLP service (Python 3.10+)
cd nlp-service
pip install -r requirements.txt
python -m app.train --data ../data/requests_seed.csv ../data/requests_author.csv
uvicorn app.main:app --port 8000

# 2. Backend (Java 21, Maven). Uses in-memory H2 by default, no PostgreSQL needed
cd backend
mvn spring-boot:run
```

## Experiments (RQ1)

```bash
cd nlp-service
# convert the Google Forms export into labelled requests
python -m app.import_form --csv form_export.csv --out ../data/requests_form.csv
# train on seed data, test on real form responses; results per language
python -m app.evaluate --train ../data/requests_seed.csv --test ../data/requests_form.csv
```

Results are written to `nlp-service/results/` (metrics per language: accuracy,
macro-F1, top-3 accuracy, out-of-scope recall; confusion matrix).

## Tests

```bash
cd nlp-service && pytest
cd backend && mvn test
```

## Data and privacy

* `data/requests_seed.csv` — seed requests written with AI assistance (`source = ai_seed`).
  They are used only to start the pipeline. Research results are reported on
  real requests collected through the anonymous form (`source = form`).
* The form does not collect names, phone numbers or other personal data.
* Personal data in request logs (phone numbers, PIN, e-mail, document numbers) is masked.
* Every catalogue entry stores its source and check date; `verified = true` only after manual check.

