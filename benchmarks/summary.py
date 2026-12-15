"""Convert JMH JSON files to one row per workload and strategy."""

import csv
import json
import statistics
import sys
from pathlib import Path


def load(path):
    results = {}
    for trial in json.loads(Path(path).read_text()):
        params = trial["params"]
        name = trial["benchmark"].rsplit(".", 1)[1]
        argument = params.get("offset", params.get("span", "-"))
        key = (name, argument, params["method"])
        metrics = results.setdefault(key, {})
        score = trial["primaryMetric"]
        unit = score["scoreUnit"]
        if unit in metrics or unit not in {"ops/us", "us/op"}:
            raise ValueError(f"{path} duplicate or unknown unit for {key}: {unit}")
        metrics[unit] = score["score"]
        if unit == "us/op":
            metrics["allocation"] = trial["secondaryMetrics"]["gc.alloc.rate.norm"]["score"]
    if len(results) != 105:
        raise ValueError(f"{path} has incomplete workload coverage")
    return results


runs = [load(path) for path in sys.argv[1:]]
writer = csv.writer(sys.stdout, lineterminator="\n")
writer.writerow(("benchmark", "argument", "strategy", "ops/s", "ns/op", "B/op"))
for key in sorted(runs[0]):
    writer.writerow([*key, *(f"{statistics.median(r[key][metric] for r in runs) * factor:.5g}"
                             for metric, factor in (("ops/us", 1e6), ("us/op", 1e3),
                                                    ("allocation", 1)))])
