# Desafio do Blog

Esta versão inclui:
- Backend completo com DTOs, validação e tratamento de exceções globais.
- JwtUtil lê JWT da variável de ambiente JWT_SECRET 
- Scaffold do projeto Angular  com componentes, roteamento e AuthGuard.

## Como fornecer o psw do JWT
Definir a variável de ambiente `JWT_SECRET` antes de iniciar o backend.
Exemplo:
export JWT_SECRET="a-very-strong-secret"

## Executar com Docker 
1. Exportar JWT_SECRET
2. docker-compose up --build

## Observações
- Os controladores agora retornam DTOs sanitizados; as senhas nunca são expostas pela API.
- Erros de validação retornam JSON estruturado com mensagens de campo.

## Uploads de imagens
O backend suporta upload de imagens via multipart/form-data. Os arquivos enviados são armazenados na pasta `uploads/` por padrão configurada por meio da propriedade `file.upload-dir`


POST /api/albums/{albumId}/photos/upload (formulário multipart-data, campo `file`, cabeçalho de autorização obrigatório)

A resposta inclui a URL para acessar o arquivo (por exemplo, `/api/albums/photos/file/{filename}`).

Para produção, considere usar o S3 ou outro armazenamento de objetos: substitua o FileStorageService por um cliente S3 e salve as URLs do S3 em Photo.url.