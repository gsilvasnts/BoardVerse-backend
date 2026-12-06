# Boardverse — Backend

O **Boardverse** é uma loja virtual de jogos de tabuleiro.
Este projeto é o **backend**, ou seja, a parte "invisível" do sistema: ele guarda e organiza
as informações (clientes, produtos, estoque, carrinho, pedidos, trocas, cupons etc.) e
entrega esses dados para o site que o cliente usa.

Ele também tem um **chatbot com inteligência artificial** que ajuda os clientes a escolher jogos.

---

## Tecnologias utilizadas

| Tecnologia | Para que serve (em palavras simples) |
|---|---|
| **Java 21** | A linguagem de programação em que o sistema foi escrito. |
| **Spring Boot** | Uma "caixa de ferramentas" que facilita criar sistemas em Java. |
| **PostgreSQL** | O banco de dados: onde todas as informações ficam guardadas. |
| **Maven** | Ferramenta que baixa tudo o que o projeto precisa e o coloca para rodar. |
| **Swagger** | Uma página web que mostra e permite testar todas as funções do sistema. |
| **Google Gemini** | A inteligência artificial usada pelo chatbot. |

---

## Como rodar o projeto

### 1. Instale o que é necessário

- **Java 21** — baixe em <https://adoptium.net> e instale normalmente (avançar, avançar, concluir).
- **PostgreSQL** — o banco de dados. Pode ser instalado no computador ou usado pelo Docker.
- **Docker** *(opcional)* — <https://www.docker.com/products/docker-desktop>.

> Não é preciso instalar o Maven: ele já vem junto com o projeto.

### 2. Configure as senhas

Na pasta principal do projeto existe um arquivo chamado **`.env`**. Ele guarda informações
secretas, como a chave da inteligência artificial:

```
GEMINI_API_KEY=coloque-sua-chave-aqui
```

Os dados de acesso ao banco de dados ficam no arquivo
`src/main/resources/application.yaml`.

### 3. Ligue o sistema

Abra o **terminal** (no Windows: aperte `Win + R`, digite `cmd` e dê Enter),
entre na pasta do projeto e digite o comando correspondente ao seu sistema:

**Windows**
```
mvnw.cmd spring-boot:run
```

**Linux / Mac**
```
./mvnw spring-boot:run
```

Na primeira vez pode demorar alguns minutos, pois ele baixa tudo o que precisa.
Quando aparecer a mensagem **`Started BoardverseBackendApplication`**, o sistema está no ar

Para usar o banco de dados local (na sua própria máquina), adicione o perfil `local`:

```
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

### 4. Veja funcionando

Abra o navegador e acesse:

👉 **<http://localhost:8080/swagger-ui.html>**

Lá aparece a lista de tudo o que o sistema faz, e dá para testar cada função
clicando em **"Try it out"** e depois em **"Execute"**.

Para desligar o sistema, volte ao terminal e aperte **`Ctrl + C`**.

Depois é só acessar o mesmo endereço: <http://localhost:8080/swagger-ui.html>.
