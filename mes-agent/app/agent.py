import os

import httpx

from app.scoring import edd_sequence, propose_sequence, score_sequence


def run(payload):
    key = os.getenv("LLM_API_KEY", "").strip()
    if not key:
        return run_mock(payload)
    try:
        return run_remote(payload)
    except Exception:
        fallback = rule_sequence(payload)
        weighted, _makespan = score_sequence(fallback, payload["orders"])
        return {
            "proposal": {"sequence": fallback},
            "trace": [],
            "agentWeightedTardiness": weighted,
            "degraded": True,
        }


def run_mock(payload):
    orders = payload["orders"]
    machines = payload["machines"]
    edd, chosen = propose_sequence(orders)
    edd_score, _edd_span = score_sequence(edd, orders)
    chosen_score, _chosen_span = score_sequence(chosen, orders)
    trace = [
        {
            "tool": "list_orders",
            "arguments": {},
            "summary": ",".join(order["code"] for order in orders),
        },
        {
            "tool": "list_machines",
            "arguments": {},
            "summary": ",".join(machine["code"] for machine in machines),
        },
        {
            "tool": "score_schedule",
            "arguments": {"sequence": edd},
            "summary": f"weightedTardiness={_number(edd_score)}",
        },
        {
            "tool": "score_schedule",
            "arguments": {"sequence": chosen},
            "summary": f"weightedTardiness={_number(chosen_score)}",
        },
    ]
    return {
        "proposal": {"sequence": chosen},
        "trace": trace,
        "agentWeightedTardiness": chosen_score,
        "degraded": False,
    }


def run_remote(payload):
    base = os.environ["LLM_BASE_URL"].rstrip("/")
    model = os.getenv("LLM_MODEL", "gpt-4o-mini")
    orders = payload["orders"]
    prompt = (
        "Return only a JSON array of order codes, a permutation of "
        + ",".join(order["code"] for order in orders)
    )
    response = httpx.post(
        f"{base}/chat/completions",
        headers={"Authorization": f"Bearer {os.environ['LLM_API_KEY']}"},
        json={
            "model": model,
            "messages": [{"role": "user", "content": prompt}],
        },
        timeout=5.0,
    )
    response.raise_for_status()
    content = response.json()["choices"][0]["message"]["content"]
    sequence = _parse_codes(content, orders)
    weighted, _makespan = score_sequence(sequence, orders)
    return {
        "proposal": {"sequence": sequence},
        "trace": [{"tool": "propose", "arguments": {"sequence": sequence}, "summary": content[:180]}],
        "agentWeightedTardiness": weighted,
        "degraded": False,
    }


def rule_sequence(payload):
    rule = payload.get("rulePlan") or {}
    sequence = rule.get("sequence")
    if sequence:
        return sequence
    return edd_sequence(payload["orders"])


def _parse_codes(content, orders):
    import json

    start = content.find("[")
    end = content.rfind("]")
    if start < 0 or end < start:
        raise ValueError("model output has no sequence")
    sequence = json.loads(content[start:end + 1])
    expected = {order["code"] for order in orders}
    if set(sequence) != expected or len(sequence) != len(expected):
        raise ValueError("model sequence does not match orders")
    return sequence


def _number(value):
    if float(value).is_integer():
        return str(int(value))
    return str(value)
