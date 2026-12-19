"""NLP microservice: language detection + life-situation classification."""
import time

from fastapi import FastAPI
from pydantic import BaseModel, Field

from .lang import detect_language
from .model import Classifier

app = FastAPI(title="Gov Navigator NLP service", version="0.1.0")
classifier = Classifier.load()


class ClassifyRequest(BaseModel):
    text: str = Field(..., min_length=1, max_length=1000)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/classify")
def classify(req: ClassifyRequest):
    start = time.perf_counter()
    result = classifier.predict(req.text)
    result["language"] = detect_language(req.text)
    result["model"] = "tfidf-logreg-baseline"
    result["latency_ms"] = round((time.perf_counter() - start) * 1000, 2)
    return result
