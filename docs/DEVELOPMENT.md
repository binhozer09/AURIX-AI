# Desenvolvimento

## Android
Abra `android/` no Android Studio com JDK 17 e Android SDK 35 instalado.

## Backend
Requer Python 3.11+.

```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

A documentação interativa fica em `/docs`.

## Importante
O endpoint de criação registra o trabalho como aguardando o motor. A geração real só será habilitada quando modelos, pesos, licença, GPU, armazenamento e controles estiverem configurados. Não apresentar arquivo vazio como vídeo concluído.
