# AURIX IA

Projeto reconstruído do zero: aplicativo Android para criação de vídeos publicitários com apresentadores virtuais realistas.

## Objetivo

O usuário poderá enviar a foto de um produto, informar preço e características, escrever instruções ou fornecer um roteiro pronto, escolher um apresentador e gerar um vídeo com voz em português brasileiro e sincronização labial.

## Princípios técnicos

- Aplicativo Android independente.
- Modelos de IA executados em infraestrutura própria, sem APIs comerciais de geração de vídeo.
- Modelos de código aberto somente após verificação das licenças dos pesos, dependências e uso comercial.
- Backend próprio para filas de geração, armazenamento e acompanhamento dos trabalhos.
- Não incluir chaves, senhas ou credenciais no repositório.

## Etapas

1. Aplicativo Android: fluxo de criação, envio de produto, roteiro, personagem e histórico.
2. Backend: autenticação, upload, fila de processamento e status.
3. Inferência local: integração hospedada por nós com modelos de vídeo, voz e sincronização labial.
4. Renderização: composição, legendas, áudio e exportação MP4.
5. Testes de qualidade, segurança, custos e licenças.

## Estado

Repositório reiniciado para o novo projeto. A implementação começa após esta base.
