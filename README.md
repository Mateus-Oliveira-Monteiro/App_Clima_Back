# 🌦️ Clima App — Backend (Java)

Backend em **Java puro** de um app de previsão do tempo. Ele funciona como **BFF (Backend for Frontend)**: consome a API XML do **CPTEC/INPE**, converte as respostas em objetos Java com **XStream** e devolve **JSON** com CORS para o front-end em React.

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![XStream](https://img.shields.io/badge/XStream-XML%E2%86%92Objeto-555)
![REST](https://img.shields.io/badge/API-JSON%20%2B%20CORS-0A7)

> 🔗 **Front-end:** [App_Clima_Front](https://github.com/Mateus-Oliveira-Monteiro/App_Clima_Front) (React + Vite)

## Arquitetura

```mermaid
flowchart LR
    R["App_Clima_Front<br/>React + Vite :5173"] -- "GET /api/cidades?query=<br/>GET /api/previsao?cidadeId=" --> S
    subgraph Back["Clima (este repositório) :8080"]
        S["ApiServer<br/>com.sun.net.httpserver"] --> W["WeatherForecastService<br/>HttpURLConnection"]
        W --> X["XStreamParser<br/>XML → objetos"]
        X --> J["JsonUtils<br/>objetos → JSON"]
        J --> S
    end
    W -- "XML" --> I[("CPTEC/INPE<br/>servicos.cptec.inpe.br/XML")]
```

```mermaid
sequenceDiagram
    actor U as Usuário
    participant F as Front (React)
    participant B as ApiServer (Java)
    participant I as API INPE (XML)
    U->>F: digita "Machado"
    F->>B: GET /api/cidades?query=Machado
    B->>I: listaCidades?city=Machado
    I-->>B: XML <cidades>
    B-->>F: JSON [{id, nome, uf}] + CORS
    U->>F: escolhe a cidade
    F->>B: GET /api/previsao?cidadeId={id}
    B->>I: cidade/7dias/{id}/previsao.xml
    I-->>B: XML <previsao> x7
    B-->>F: JSON (7 dias: tempo, máx, mín, IUV)
```

## Estrutura

```
Clima/
├── lib/                       # XStream e dependências (.jar)
└── src/
    ├── model/                 # Cidade, ListaCidades, Previsao, PrevisaoCidade
    │   ├── parse/             # XStreamParser (XML) e JsonUtils (JSON)
    │   └── service/           # WeatherForecastService (cliente HTTP do INPE)
    └── view/                  # ApiServer (HTTP :8080) e Main (versão console)
```

---

## Por baixo dos panos (Como funciona)

### O Backend (Java)
A API fornecida pelo INPE (CPTEC) responde no formato XML. Contudo, aplicações web modernas em React trabalham primariamente e de forma muito mais fácil com o formato JSON. 

O que nosso backend faz:
1. **Intercepta o pedido do Frontend:** Através do servidor embutido do Java (`com.sun.net.httpserver.HttpServer`), o arquivo `ApiServer.java` "escuta" requisições nas rotas `/api/cidades` e `/api/previsao`.
2. **Busca na Fonte:** O arquivo `WeatherForecastService.java` faz uma requisição HTTP via `HttpURLConnection` para a API pública do INPE.
3. **Parseamento:** Com os dados XML do INPE em mãos, usamos a biblioteca externa **XStream** (em `XStreamParser.java`) para transformar as marcações XML em objetos Java (`PrevisaoCidade`, `Previsao`, `Cidade`).
4. **Serialização e Resposta:** Finalmente, pegamos esses objetos Java e transformamos manualmente em um formato JSON através da classe `JsonUtils.java`. Adicionamos também os cabeçalhos de **CORS**, essenciais para que o navegador não bloqueie o acesso da porta do frontend (5173) para a do backend (8080).

### O Frontend (React/Vite)
1. **Interatividade:** Criamos estados utilizando o *Hook* `useState` (em `App.jsx`) para armazenar o que o usuário digita na barra de pesquisa. 
2. **Ciclo de Requisições:** Quando a busca acontece, o React dispara internamente um `fetch()` para o nosso backend Java (`http://localhost:8080`). 
3. **Mapeamento e Renderização:** O JSON é recebido. No código, implementamos um dicionário (`weatherMap`) responsável por converter as dezenas de "siglas" (como `pn`, `c`, `t`) para Emojis ilustrativos e descrições humanas ("Parcialmente Nublado", "Chuva", "Tempestade"). Em seguida o React monta tudo na tela.
4. **Tratamento de Fuso Horário:** Por padrão, criar datas em javascript a partir da string "AAAA-MM-DD" assume meia noite em UTC. Quando esse horário é traduzido pro Brasil (UTC-3), ele volta para às 21h do dia anterior, exibindo o dia errado. Nós contornamos isso injetando o horário do meio dia na string antes de converter, garantindo que o fuso jamais roube o dia de ontem!

---

## Como Executar Localmente

### 1. Backend (Java)

1. Navegue até a pasta `Clima` através do terminal:
   ```bash
   cd Clima
   ```
2. Compile os arquivos Java. Garanta que todas as bibliotecas dentro da pasta `lib/xstream/` sejam referenciadas no classpath:
   ```bash
   javac -cp "lib/xstream-1.4.19.jar;lib/xstream/*;src" src/view/ApiServer.java
   ```
   *(No Linux/Mac, use `:` no lugar de `;` no classpath).*

3. Inicie o servidor:
   ```bash
   java -cp "lib/xstream-1.4.19.jar;lib/xstream/*;src" view.ApiServer
   ```
   
   O servidor será iniciado na porta **8080**.
   *(Certifique-se de não possuir outro serviço rodando nesta porta).*

### 2. Frontend (React/Vite)

1. Clone o repositório do front-end em outro terminal:
   ```bash
   git clone https://github.com/Mateus-Oliveira-Monteiro/App_Clima_Front.git
   cd App_Clima_Front
   ```
2. Instale as dependências:
   ```bash
   npm install
   ```
3. Inicie o ambiente de desenvolvimento do Vite:
   ```bash
   npm run dev
   ```
4. Acesse o endereço exibido no terminal (normalmente `http://localhost:5173`) pelo seu navegador.

## Créditos

Desenvolvido consumindo os [Serviços XML do CPTEC/INPE](http://servicos.cptec.inpe.br/XML/).
