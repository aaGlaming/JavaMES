import os

from fastapi import FastAPI
from pydantic import BaseModel

from app.agent import run

app = FastAPI()


class OrderIn(BaseModel):
    code: str
    processHours: float
    dueHour: float
    weight: int


class MachineIn(BaseModel):
    id: int | None = None
    code: str
    name: str | None = None


class RulePlanIn(BaseModel):
    sequence: list[str]
    weightedTardiness: float | None = None


class RunIn(BaseModel):
    runId: str
    orders: list[OrderIn]
    machines: list[MachineIn]
    rulePlan: RulePlanIn | None = None


@app.get("/health")
def health():
    key = os.getenv("LLM_API_KEY", "").strip()
    return {"status": "ok", "llmMode": "remote" if key else "mock"}


@app.post("/v1/runs")
def runs(body: RunIn):
    payload = body.model_dump()
    return run(payload)
