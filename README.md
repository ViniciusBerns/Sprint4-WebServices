# Auth API (Spring Boot) — API de autenticação com JWT - SOA Sprint 4

## Grupo
- Vinícius Almeida Bernardino de Souza | RM 97888
- Márcio Hitoshi Tahyra | RM 552511
- Gustavo Kenzo | RM 98481


## Descrição
API REST em Java Spring Boot que fornece registro, login (emissão de JWT) e um endpoint protegido para obter dados do usuário autenticado.  
Permite demonstrar autenticação segura, princípios SOLID e boas práticas de arquitetura em camadas.

---

## Stack
- Java 17+  
- Spring Boot  
- Spring Security + JWT  
- Maven  
- H2 Database (opcional, para testes/in-memory)

---

## Pré-requisitos
- Java SDK 17+ instalado  
- Maven instalado  
- IDE: IntelliJ IDEA (Windows recomendado)  
- Variáveis de ambiente / configurações apropriadas (ver seção Configuração)

---

## Configuração
Adicione as seguintes propriedades no `application.properties` ou `application.yml`, ou como variáveis de ambiente:

```
# JWT
jwt.secret=SuaChaveSecreta
jwt.expirationMs=3600000

# Banco de dados (se não usar H2 in-memory)
spring.datasource.url=jdbc:mysql://localhost:3306/seubanco
spring.datasource.username=usuario
spring.datasource.password=senha
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
```

---

## Build e execução

### Compilar
```
mvn clean package
```

### Rodar localmente
```
mvn spring-boot:run
```
ou execute o JAR gerado em `target/`:
```
java -jar target/authapi-0.0.1-SNAPSHOT.jar
```

---

## Testes

### Testes automatizados
- Localização: `src/test/java/br/com/fiap/authapi/AuthapiApplicationTests.java`
- Tipos de teste: integração com MockMvc
- Rodar todos os testes:
```
mvn test
```

- Explicação:
  - Testes unitários verificam métodos de serviço (ex.: registro e autenticação de usuários).
  - Testes de integração verificam endpoints REST (ex.: `/api/auth/register`, `/api/auth/login`, `/api/users/me`).
  - Banco H2 é usado apenas para testes in-memory.

---

## Endpoints

### POST `/api/auth/register`
Cria um novo usuário e retorna um JWT.

**Request JSON**
```
{
  "username": "nome",
  "email": "email@example.com",
  "password": "Senha123!"
}
```

**Response 200**
```
{
  "token": "<jwt-token>"
}
```

---

### POST `/api/auth/login`
Autentica um usuário existente e retorna JWT.

**Request JSON**
```
{
  "username": "nome",
  "password": "Senha123!"
}
```

**Response 200**
```
{
  "token": "<jwt-token>"
}
```

---

### GET `/api/users/me` (protegido)
Retorna os dados do usuário autenticado.

**Headers**
```
Authorization: Bearer <jwt-token>
```

**Response 200**
```
{
  "username": "nome"
}
```

**Sem token**
- Retorno HTTP 401 ou 403

---

## Notas de desenvolvimento
- Controllers são instanciados por reflexão pelo Spring; IntelliJ pode mostrar aviso de "classe não usada".  
  Opções:
  - Habilitar suporte Spring no IntelliJ.
  - Suprimir aviso com `@SuppressWarnings("unused")` em `UserController`.
- Testes esperam que o endpoint GET `/api/users/me` retorne um **objeto JSON com `username`**, não uma string simples.
