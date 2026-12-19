"""Baseline classifier: TF-IDF (word + character n-grams) + logistic regression.

Character n-grams help with Kyrgyz, where one stem appears with many suffixes
(бала, балам, баламды, балага ...).
"""
from pathlib import Path

import joblib
import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.pipeline import FeatureUnion, Pipeline
from sklearn.feature_extraction.text import TfidfVectorizer

OUT_OF_SCOPE = "out_of_scope"
DEFAULT_MODEL_PATH = Path(__file__).resolve().parent.parent / "models" / "baseline.joblib"


def normalise(text: str) -> str:
    text = text.lower().replace("ё", "е")
    return " ".join(text.split())


def build_pipeline() -> Pipeline:
    features = FeatureUnion([
        ("word", TfidfVectorizer(preprocessor=normalise, analyzer="word", ngram_range=(1, 2), min_df=1, sublinear_tf=True)),
        ("char", TfidfVectorizer(preprocessor=normalise, analyzer="char_wb", ngram_range=(2, 5), min_df=1, sublinear_tf=True)),
    ])
    clf = LogisticRegression(max_iter=2000, C=10.0)
    return Pipeline([("features", features), ("clf", clf)])


class Classifier:
    """Wraps the trained pipeline and adds a confidence threshold for out-of-scope."""

    def __init__(self, pipeline: Pipeline, threshold: float = 0.35):
        self.pipeline = pipeline
        self.threshold = threshold

    @classmethod
    def load(cls, path: Path = DEFAULT_MODEL_PATH) -> "Classifier":
        bundle = joblib.load(path)
        return cls(bundle["pipeline"], bundle.get("threshold", 0.35))

    def save(self, path: Path = DEFAULT_MODEL_PATH) -> None:
        path.parent.mkdir(parents=True, exist_ok=True)
        joblib.dump({"pipeline": self.pipeline, "threshold": self.threshold}, path)

    def predict(self, text: str, k: int = 3) -> dict:
        probs = self.pipeline.predict_proba([text])[0]
        classes = self.pipeline.classes_
        order = np.argsort(probs)[::-1]
        top = [{"label": str(classes[i]), "confidence": round(float(probs[i]), 4)} for i in order[:k]]
        best = top[0]
        out_of_scope = best["label"] == OUT_OF_SCOPE or best["confidence"] < self.threshold
        return {
            "label": OUT_OF_SCOPE if out_of_scope else best["label"],
            "confidence": best["confidence"],
            "out_of_scope": out_of_scope,
            "top": top,
        }
