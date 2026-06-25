# Clima App

Esta é uma aplicação de previsão do tempo desenvolvida em Java (Backend) e React (Frontend). O sistema utiliza a API XML de previsões meteorológicas do INPE.

## Estrutura do Projeto

O projeto está dividido em duas partes principais:

- **Clima**: Um backend em Java que atua como uma ponte (BFF - Backend for Frontend) entre a API do INPE e a nossa interface.
- **frontend**: Uma aplicação web criada com a biblioteca React (via Vite) responsável por exibir visualmente as informações climáticas com design moderno.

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

1. Abra um novo terminal e navegue até a pasta `frontend`:
   ```bash
   cd frontend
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
