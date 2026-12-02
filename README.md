# 🌦️ Clima App — Backend (Java)

The **plain Java** back end of a weather forecast app. It works as a **BFF (Backend for Frontend)**: it consumes the **CPTEC/INPE** XML API (Brazil's national weather service), converts the responses into Java objects with **XStream** and returns **JSON** with CORS to the React front end.

![Java](https://img.shields.io/badge/Java-ED8B00?logo=openjdk&logoColor=white)
![XStream](https://img.shields.io/badge/XStream-XML%E2%86%92Object-555)
![REST](https://img.shields.io/badge/API-JSON%20%2B%20CORS-0A7)

> 🔗 **Front end:** [App_Clima_Front](https://github.com/Mateus-Oliveira-Monteiro/App_Clima_Front) (React + Vite)

## Architecture

```mermaid
flowchart LR
    R["App_Clima_Front<br/>React + Vite :5173"] -- "GET /api/cidades?query=<br/>GET /api/previsao?cidadeId=" --> S
    subgraph Back["Clima (this repository) :8080"]
        S["ApiServer<br/>com.sun.net.httpserver"] --> W["WeatherForecastService<br/>HttpURLConnection"]
        W --> X["XStreamParser<br/>XML → objects"]
        X --> J["JsonUtils<br/>objects → JSON"]
        J --> S
    end
    W -- "XML" --> I[("CPTEC/INPE<br/>servicos.cptec.inpe.br/XML")]
```

```mermaid
sequenceDiagram
    actor U as User
    participant F as Front (React)
    participant B as ApiServer (Java)
    participant I as INPE API (XML)
    U->>F: types "Machado"
    F->>B: GET /api/cidades?query=Machado
    B->>I: listaCidades?city=Machado
    I-->>B: XML <cidades>
    B-->>F: JSON [{id, nome, uf}] + CORS
    U->>F: picks the city
    F->>B: GET /api/previsao?cidadeId={id}
    B->>I: cidade/7dias/{id}/previsao.xml
    I-->>B: XML <previsao> x7
    B-->>F: JSON (7 days: weather, max, min, UV index)
```

## Structure

```
Clima/
├── lib/                       # XStream and dependencies (.jar)
└── src/
    ├── model/                 # Cidade, ListaCidades, Previsao, PrevisaoCidade
    │   ├── parse/             # XStreamParser (XML) and JsonUtils (JSON)
    │   └── service/           # WeatherForecastService (INPE HTTP client)
    └── view/                  # ApiServer (HTTP :8080) and Main (console version)
```

---

## Under the hood (how it works)

### The back end (Java)
The API provided by INPE (CPTEC) responds in XML. Modern React web apps, however, work mainly, and much more easily, with JSON.

What our back end does:
1. **Intercepts the front end's request:** using Java's built-in server (`com.sun.net.httpserver.HttpServer`), `ApiServer.java` listens for requests on the `/api/cidades` and `/api/previsao` routes.
2. **Fetches from the source:** `WeatherForecastService.java` makes an HTTP request via `HttpURLConnection` to INPE's public API.
3. **Parsing:** with INPE's XML data in hand, we use the external **XStream** library (in `XStreamParser.java`) to turn the XML markup into Java objects (`PrevisaoCidade`, `Previsao`, `Cidade`).
4. **Serialization and response:** finally, `JsonUtils.java` manually turns those Java objects into JSON. We also add the **CORS** headers, which are essential so the browser doesn't block access from the front end's port (5173) to the back end's (8080).

### The front end (React/Vite)
1. **Interactivity:** state is created with the `useState` *hook* (in `App.jsx`) to store what the user types in the search bar.
2. **Request cycle:** when a search happens, React fires a `fetch()` to our Java back end (`http://localhost:8080`).
3. **Mapping and rendering:** the JSON arrives. The code has a dictionary (`weatherMap`) that converts the dozens of INPE codes (such as `pn`, `c`, `t`) into illustrative emojis and human-readable descriptions ("Partly cloudy", "Rain", "Storm"). Then React renders everything.
4. **Time zone handling:** by default, creating a JavaScript date from a "YYYY-MM-DD" string assumes midnight UTC. Translated to Brazil (UTC-3), that becomes 9 p.m. of the previous day, showing the wrong day. We work around this by injecting noon into the string before converting, so the time zone never steals a day.

---

## Running locally

### 1. Back end (Java)

1. Go to the `Clima` folder in the terminal:
   ```bash
   cd Clima
   ```
2. Compile the Java files. Make sure all libraries in `lib/xstream/` are on the classpath:
   ```bash
   javac -cp "lib/xstream-1.4.19.jar;lib/xstream/*;src" src/view/ApiServer.java
   ```
   *(On Linux/Mac, use `:` instead of `;` in the classpath.)*

3. Start the server:
   ```bash
   java -cp "lib/xstream-1.4.19.jar;lib/xstream/*;src" view.ApiServer
   ```

   The server starts on port **8080**.
   *(Make sure no other service is running on that port.)*

### 2. Front end (React/Vite)

1. Clone the front-end repository in another terminal:
   ```bash
   git clone https://github.com/Mateus-Oliveira-Monteiro/App_Clima_Front.git
   cd App_Clima_Front
   ```
2. Install the dependencies:
   ```bash
   npm install
   ```
3. Start Vite's dev environment:
   ```bash
   npm run dev
   ```
4. Open the address shown in the terminal (usually `http://localhost:5173`) in your browser.

## Credits

Built on top of the [CPTEC/INPE XML services](http://servicos.cptec.inpe.br/XML/).
