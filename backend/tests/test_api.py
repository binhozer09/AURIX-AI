import io

from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_reports_engine_not_configured():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["video_engine"] == "not_configured"


def test_rejects_unsupported_image_type():
    response = client.post(
        "/v1/assets/image",
        files={"file": ("document.txt", io.BytesIO(b"hello"), "text/plain")},
    )
    assert response.status_code == 415


def test_upload_and_create_job():
    upload = client.post(
        "/v1/assets/image",
        files={"file": ("product.png", io.BytesIO(b"fake-png-bytes"), "image/png")},
    )
    assert upload.status_code == 201
    asset_id = upload.json()["id"]

    created = client.post("/v1/jobs", json={
        "product_name": "Relógio",
        "price": "R$ 99",
        "description": "Relógio masculino",
        "script": "Conheça nosso relógio.",
        "presenter_style": "professional",
        "language": "pt-BR",
        "image_id": asset_id,
    })
    assert created.status_code == 202
    job_id = created.json()["id"]
    assert created.json()["state"] == "waiting_for_engine"
    assert client.get(f"/v1/jobs/{job_id}").status_code == 200


def test_job_requires_existing_image():
    response = client.post("/v1/jobs", json={
        "product_name": "Produto",
        "script": "Roteiro",
        "image_id": "missing-image",
    })
    assert response.status_code == 404
