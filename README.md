# encurtador-url-spring

Encurtador de URLs simples em Spring Boot com geração de códigos curtos, redirecionamento e documentação via Swagger UI.

## Stack
- Java 17, Spring Boot 3
- Spring Web MVC, Spring Data JPA, H2 (dev)
- Bean Validation (Jakarta)
- springdoc-openapi (Swagger UI)

## Como rodar
```powershell
cd C:\Users\Eduardo\Documents\GitHub\url
./mvnw spring-boot:run
```
- App: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- H2 Console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:testdb`)

## Endpoints principais
- `POST /api/urls` cria uma URL encurtada.
  - Params: `originalUrl` (obrigatório), `codeLength` (opcional, inteiro > 0)
  - Retorna 201 com o objeto salvo e Location `/<code>`
- `GET /api/urls/{code}` redireciona para a URL original (HTTP 302) e incrementa o contador.

## Exemplos de uso
Criar uma URL curta:
```powershell
curl -X POST "http://localhost:8080/api/urls" ^
  -d "originalUrl=https://exemplo.com/artigo" ^
  -d "codeLength=8"
```

Usar o código curto (substitua `<code>` pelo retornado):
```powershell
curl -i http://localhost:8080/api/urls/<code>
```

## Estrutura
- `src/main/java/encurtador/url/controller/UrlController.java` — endpoints REST
- `src/main/java/encurtador/url/service/UrlService.java` — regra de negócio e geração do código
- `src/main/java/encurtador/url/repository/UrlRepository.java` — persistência
- `src/main/java/encurtador/url/entity/Url.java` — entidade JPA
- `src/main/java/encurtador/url/exception/ResourceNotFoundException.java` — 404 customizado

## Ajustes rápidos
- Personalizar tamanho padrão do código: `DEFAULT_CODE_LENGTH` em `UrlService`.
- Adicionar expiração/limite de acesso: campos já previstos na entity (`expiresAt`, `accessCount`).
- Produção: trocar H2 por Postgres/MySQL no `application.properties`.

