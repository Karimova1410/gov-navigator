"""Evaluate the baseline per language (RQ1 metrics).

Two modes:
  * --test FILE   train on --train files, test on FILE (use real form responses as FILE)
  * no --test     stratified k-fold cross-validation on --train files (pipeline check only)

Writes results/metrics.md, results/metrics.json and results/confusion_matrix.png
"""
import argparse
import json
import time
from pathlib import Path

import numpy as np
import pandas as pd
from sklearn.metrics import accuracy_score, confusion_matrix, f1_score
from sklearn.model_selection import StratifiedKFold

from .model import OUT_OF_SCOPE, Classifier, build_pipeline
from .train import load

RESULTS = Path(__file__).resolve().parent.parent / "results"


def predict_all(clf: Classifier, texts):
    preds, top3, lat = [], [], []
    for t in texts:
        s = time.perf_counter()
        r = clf.predict(t)
        lat.append((time.perf_counter() - s) * 1000)
        preds.append(r["label"])
        top3.append([x["label"] for x in r["top"]])
    return preds, top3, lat


def metrics(df: pd.DataFrame) -> dict:
    y, p = df["label"], df["pred"]
    in_scope = df[df["label"] != OUT_OF_SCOPE]
    oos = df[df["label"] == OUT_OF_SCOPE]
    top3 = np.mean([l in t for l, t in zip(in_scope["label"], in_scope["top3"])]) if len(in_scope) else float("nan")
    return {
        "n": int(len(df)),
        "accuracy": round(accuracy_score(y, p), 3),
        "macro_f1": round(f1_score(y, p, average="macro", zero_division=0), 3),
        "top3_accuracy_in_scope": round(float(top3), 3),
        "oos_recall": round(float((oos["pred"] == OUT_OF_SCOPE).mean()), 3) if len(oos) else None,
        "false_oos_rate": round(float((in_scope["pred"] == OUT_OF_SCOPE).mean()), 3) if len(in_scope) else None,
    }


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--train", nargs="+", required=True)
    ap.add_argument("--test")
    ap.add_argument("--threshold", type=float, default=0.35)
    ap.add_argument("--folds", type=int, default=5)
    args = ap.parse_args()

    train = load(args.train)
    if args.test:
        test = load([args.test])
        clf = Classifier(build_pipeline().fit(train["text"], train["label"]), args.threshold)
        test["pred"], test["top3"], lat = predict_all(clf, test["text"])
        mode = f"train: {len(train)} requests ({', '.join(args.train)}), test: {len(test)} requests ({args.test})"
        out = test
    else:
        parts, lat = [], []
        skf = StratifiedKFold(n_splits=args.folds, shuffle=True, random_state=42)
        strata = train["label"] + "|" + train["language"]
        for tr, te in skf.split(train, strata):
            clf = Classifier(build_pipeline().fit(train.iloc[tr]["text"], train.iloc[tr]["label"]), args.threshold)
            part = train.iloc[te].copy()
            part["pred"], part["top3"], l = predict_all(clf, part["text"])
            parts.append(part)
            lat += l
        out = pd.concat(parts)
        mode = f"{args.folds}-fold cross-validation on {len(train)} requests ({', '.join(args.train)})"

    report = {"mode": mode, "threshold": args.threshold,
              "mean_latency_ms": round(float(np.mean(lat)), 2),
              "overall": metrics(out)}
    for lang in ["ky", "ru", "mixed"]:
        sub = out[out["language"] == lang]
        if len(sub):
            report[lang] = metrics(sub)

    RESULTS.mkdir(exist_ok=True)
    (RESULTS / "metrics.json").write_text(json.dumps(report, indent=2, ensure_ascii=False))

    rows = ["| Subset | n | Accuracy | Macro-F1 | Top-3 (in-scope) | OOS recall |", "|---|---|---|---|---|---|"]
    for key in ["ky", "ru", "mixed", "overall"]:
        if key in report:
            m = report[key]
            rows.append(f"| {key} | {m['n']} | {m['accuracy']} | {m['macro_f1']} | {m['top3_accuracy_in_scope']} | {m['oos_recall']} |")
    md = f"# Baseline results\n\nMode: {mode}\n\nMean latency: {report['mean_latency_ms']} ms per request\n\n" + "\n".join(rows) + "\n"
    (RESULTS / "metrics.md").write_text(md)
    print(md)

    try:
        import matplotlib
        matplotlib.use("Agg")
        import matplotlib.pyplot as plt
        labels = sorted(out["label"].unique())
        cm = confusion_matrix(out["label"], out["pred"], labels=labels)
        fig, ax = plt.subplots(figsize=(7, 6))
        ax.imshow(cm, cmap="Blues")
        ax.set_xticks(range(len(labels)), labels, rotation=45, ha="right")
        ax.set_yticks(range(len(labels)), labels)
        for i in range(len(labels)):
            for j in range(len(labels)):
                ax.text(j, i, cm[i, j], ha="center", va="center", color="white" if cm[i, j] > cm.max() / 2 else "black")
        ax.set_xlabel("Predicted")
        ax.set_ylabel("True")
        ax.set_title("Baseline confusion matrix")
        fig.tight_layout()
        fig.savefig(RESULTS / "confusion_matrix.png", dpi=150)
    except Exception as e:  # plotting is optional
        print("Could not draw confusion matrix:", e)


if __name__ == "__main__":
    main()
