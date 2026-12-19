"""Convert a Google Forms CSV export into labelled requests.

In the form, each question describes one life situation, so every answer to
that question gets that label automatically. The last, free question
("any other question about public services") must be labelled by hand.

Usage:
    python -m app.import_form --csv form_export.csv --out ../data/requests_form.csv

Columns are matched by position after the Timestamp column. Change QUESTION_LABELS
if the order of questions in your form is different.
"""
import argparse

import pandas as pd

from .lang import detect_language

QUESTION_LABELS = [
    "birth_of_child",
    "passport",
    "marriage",
    "residence_registration",
    "individual_entrepreneur",
    None,  # free question -> manual labelling
]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--csv", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--to-label", default="../data/to_label.csv")
    args = ap.parse_args()

    form = pd.read_csv(args.csv)
    answer_cols = [c for c in form.columns if c.lower() not in ("timestamp", "отметка времени", "убакыт белгиси")]

    rows, manual = [], []
    for idx, col in enumerate(answer_cols):
        label = QUESTION_LABELS[idx] if idx < len(QUESTION_LABELS) else None
        for cell in form[col].dropna():
            for line in str(cell).splitlines():
                text = line.strip()
                if len(text) < 3:
                    continue
                row = {"text": text, "language": detect_language(text), "label": label or "", "source": "form"}
                (rows if label else manual).append(row)

    pd.DataFrame(rows).to_csv(args.out, index=False)
    pd.DataFrame(manual, columns=["text", "language", "label", "source"]).to_csv(args.to_label, index=False)
    print(f"{len(rows)} labelled requests -> {args.out}")
    print(f"{len(manual)} requests need a manual label -> {args.to_label}")
    print("Check the 'language' column by hand: detection is rule-based.")


if __name__ == "__main__":
    main()
