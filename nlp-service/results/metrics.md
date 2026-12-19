# Baseline results

Mode: train: 180 requests (../data/requests_seed.csv), test: 92 requests (../data/requests_author.csv)

Mean latency: 1.11 ms per request

| Subset | n | Accuracy | Macro-F1 | Top-3 (in-scope) | OOS recall |
|---|---|---|---|---|---|
| ky | 34 | 0.676 | 0.731 | 0.944 | 0.5 |
| ru | 44 | 0.727 | 0.729 | 1.0 | 0.56 |
| mixed | 14 | 0.857 | 0.865 | 1.0 | 0.75 |
| overall | 92 | 0.728 | 0.736 | 0.977 | 0.571 |
