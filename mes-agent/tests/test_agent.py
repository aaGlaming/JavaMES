import json
from pathlib import Path

from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def fixture_orders():
    path = Path(__file__).resolve().parents[2] / "contracts" / "fixtures" / "demo-bottleneck.json"
    return json.loads(path.read_text(encoding="utf-8"))


def test_health_is_mock_without_key(monkeypatch):
    monkeypatch.delenv("LLM_API_KEY", raising=False)
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["llmMode"] == "mock"


def test_mock_run_improves_the_demo(monkeypatch):
    monkeypatch.delenv("LLM_API_KEY", raising=False)
    fixture = fixture_orders()
    response = client.post("/v1/runs", json={
        "runId": "demo",
        "orders": fixture["orders"],
        "machines": [{"code": fixture["machine"]["code"], "name": fixture["machine"]["name"]}],
        "rulePlan": {"sequence": ["J1", "J2", "J3"], "weightedTardiness": 7},
    })
    assert response.status_code == 200
    body = response.json()
    assert body["proposal"]["sequence"] == ["J2", "J1", "J3"]
    assert body["agentWeightedTardiness"] == 4
    assert body["degraded"] is False
    assert [item["tool"] for item in body["trace"]] == [
        "list_orders",
        "list_machines",
        "score_schedule",
        "score_schedule",
    ]
