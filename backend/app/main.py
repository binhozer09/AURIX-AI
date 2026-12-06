from __future__ import annotations

from datetime import datetime, timezone
from enum import Enum
from threading import Lock
from uuid import uuid4

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="AURAX IA API", version="0.1.0", description="API própria para organizar projetos de vídeos publicitários.")


class JobState(str, Enum):
    waiting_for_engine = "waiting_for_engine"


class CreateJob(BaseModel):
    product_name: str = Field(min_length=1, max_length=120)
    price: str = Field(default="", max_length=80)
    description: str = Field(default="", max_length=2000)
    script: str = Field(min_length=1, max_length=5000)
    presenter_style: str = Field(default="professional", max_length=60)
    language: str = "pt-BR"


class Job(BaseModel):
    id: str
    state: JobState
    created_at: datetime
    message: str
    request: CreateJob


_jobs: dict[str, Job] = {}
_lock = Lock()


@app.get("/health")
def health():
    return {"status": "ok", "service": "aurax-api", "video_engine": "not_configured"}


@app.post("/v1/jobs", response_model=Job, status_code=202)
def create_job(payload: CreateJob):
    job = Job(id=str(uuid4()), state=JobState.waiting_for_engine, created_at=datetime.now(timezone.utc), message="Projeto recebido. O motor de geração ainda não está configurado; nenhum vídeo foi produzido.", request=payload)
    with _lock:
        _jobs[job.id] = job
    return job


@app.get("/v1/jobs/{job_id}", response_model=Job)
def get_job(job_id: str):
    with _lock:
        job = _jobs.get(job_id)
    if job is None:
        raise HTTPException(status_code=404, detail="Projeto não encontrado")
    return job
