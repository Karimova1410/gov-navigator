# Data

`requests_*.csv` columns: `text, language (ky|ru|mixed), label, source (ai_seed|form|author|infocom)`.

Labels = life-situation codes from `backend/src/main/resources/catalogue.json` + `out_of_scope`.

* `requests_seed.csv` — 180 seed requests (5 situations + out_of_scope, 10 per language each), written with AI assistance. Pipeline check only.
* `requests_form.csv` — real requests from the anonymous Google Form (create with `python -m app.import_form`).
* Raw form exports go to `data/raw/` (ignored by git).
