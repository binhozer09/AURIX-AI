# AURAX IA

Plataforma para criar vídeos publicitários com apresentadores virtuais, voz em português brasileiro e exportação MP4.

## Estrutura
- `android/`: aplicativo Android nativo em Kotlin + Jetpack Compose.
- `backend/`: API própria em Python/FastAPI para receber projetos e coordenar a geração.
- `docs/`: arquitetura e próximos passos.

## Estado atual
Fundação inicial do produto: interface Android e API de projetos/jobs. A geração audiovisual ainda depende da instalação e configuração do motor de inferência em GPU. O backend não finge gerar vídeos quando esse motor não está disponível.

## Direção técnica
- Aplicativo Android independente.
- API e processamento hospedados pela equipe, sem depender de APIs comerciais de geração de vídeo.
- Adaptadores para modelos locais de vídeo, voz e sincronização labial, após auditoria de licenças e requisitos de hardware.
- Não armazenar segredos no Git.

Consulte `docs/DEVELOPMENT.md` e `backend/README.md`.
