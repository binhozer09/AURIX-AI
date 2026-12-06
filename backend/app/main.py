from __future__ import annotations

import os
import re
from datetime import datetime, timezone
from enum import Enum
from pathlib import Path
from threading import Lock
from uuid import uuid4

from fastapi import FastAPI, File, HTTPException, UploadFile
from pydantic import BaseModel, Field

app = FastAPI(title="AURAX IA API", version="0.2.0", description="API própria para organizar projetos de vídeos publicitários.")
STORAGE_DIR = Path(os.getenv("AURAX_STORAGE_DIR", "./storage")).resolve()
MAX_IMAGE_BYTES = 12 * 1024 * 1024
ALLOWED_TYPES = {"image/jpeg": ".jpg", "image/png": ".png", "image/webp": ".webp"}


class JobState(str, Enum):
    waiting_for_engine = "waiting_for_engine"


class CreateJob(BaseModel):
    product_name: str = Field(min_length=1, max_length=120)
    price: str = Field(default="", max_length=80)
    description: str = Field(default="", max_length=2000)
    script: str = Field(min_length=1, max_length=5000)
    presenter_style: str = Field(default="professional", max_length=60)
    language: str = Field(default="pt-BR", pattern=r"^[a-z]{2}-[A-Z]{2}$")
    image_id: str = Field(min_length=1, max_length=80)


class Job(BaseModel):
    id: str
    state: JobState
    created_at: datetime
    message: str
    request: CreateJob


_jobs: dict[str, Job] = {}
_assets: dict[str, Path] = {}
_lock = Lock()


@app.get("/health")
def health():
    return {"status": "ok", "service": "aurax-api", "video_engine": "not_configured"}


@app.post("/v1/assets/image", status_code=201)
async def upload_image(file: UploadFile = File(...)):
    extension = ALLOWED_TYPES.get(file.content_type or "")
    if extension is None:
        raise HTTPException(status_code=415, detail="Formato não suportado. Envie JPG, PNG ou WEBP.")
    content = await file.read(MAX_IMAGE_BYTES + 1)
    if not content or len(content) > MAX_IMAGE_BYTES:
        raise HTTPException(status_code=413, detail="A imagem deve ter entre 1 byte e 12 MB.")
    asset_id = str(uuid4())
    STORAGE_DIR.mkdir(parents=True, exist_ok=True)
    destination = STORAGE_DIR / f"{asset_id}{extension}"
    destination.write_bytes(content)
    with _lock:
        _assets[asset_id] = destination
    return {"id": asset_id, "content_type": file.content_type, "size_bytes": len(content)}


@app.post("/v1/jobs", response_model=Job, status_code=202)
def create_job(payload: CreateJob):
    with _lock:
        image_path = _assets.get(payload.image_id)
        if image_path is None or not image_path.is_file():
            raise HTTPException(status_code=404, detail="Imagem do produto não encontrada. Envie a foto novamente.")
        job = Job(
            id=str(uuid4()),
            state=JobState.waiting_for_engine,
            created_at=datetime.now(timezone.utc),
            message="Projeto recebido. O motor de geração ainda não está configurado; nenhum vídeo foi produzido.",
            request=payload,
        )
        _jobs[job.id] = job
    return job


@app.get("/v1/jobs/{job_id}", response_model=Job)
def get_job(job_id: str):
    with _lock:
        job = _jobs.get(job_id)
    if job is None:
        raise HTTPException(status_code=404, detail="Projeto não encontrado")
    return job
