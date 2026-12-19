"""Train the baseline model and save it to models/baseline.joblib.

Usage:
    python -m app.train --data ../data/requests_seed.csv [../data/requests_form.csv ...]
"""
import argparse
from pathlib import Path

import pandas as pd

from .model import Classifier, DEFAULT_MODEL_PATH, build_pipeline


def load(paths) -> pd.DataFrame:
    df = pd.concat([pd.read_csv(p) for p in paths], ignore_index=True)
    df = df.dropna(subset=["text", "label"])
    df = df[df["label"].astype(str).str.strip() != ""]
    return df


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--data", nargs="+", required=True)
    ap.add_argument("--threshold", type=float, default=0.35)
    ap.add_argument("--out", default=str(DEFAULT_MODEL_PATH))
    args = ap.parse_args()

    df = load(args.data)
    pipe = build_pipeline().fit(df["text"], df["label"])
    Classifier(pipe, args.threshold).save(Path(args.out))
    print(f"Trained on {len(df)} requests, {df['label'].nunique()} classes -> {args.out}")
    print(df.groupby(["language", "label"]).size().unstack(fill_value=0))


if __name__ == "__main__":
    main()
