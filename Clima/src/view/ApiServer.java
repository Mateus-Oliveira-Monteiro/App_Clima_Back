package view;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import model.ListaCidades;
import model.PrevisaoCidade;
import model.parse.JsonUtils;
import model.parse.XStreamParser;
import model.service.WeatherForecastService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ApiServer {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/cidades", new CidadesHandler());
        server.createContext("/api/previsao", new PrevisaoHandler());

        server.setExecutor(null); // default executor
        System.out.println("Servidor iniciado na porta " + port);
        server.start();
    }

    private static void setCORSHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
    }

    static class CidadesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORSHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                String query = exchange.getRequestURI().getQuery(); // e.g. query=sao paulo
                String cityName = "";
                if (query != null && query.contains("query=")) {
                    cityName = query.split("query=")[1].split("&")[0];
                }

                String cidadesXML = WeatherForecastService.cidades(cityName);
                XStreamParser<PrevisaoCidade, ListaCidades> xspCidades = new XStreamParser<>();
                ListaCidades listaCidades = xspCidades.cidades(cidadesXML);

                String jsonResponse = JsonUtils.toJson(listaCidades);
                byte[] responseBytes = jsonResponse.getBytes("UTF-8");
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            } catch (Throwable e) {
                e.printStackTrace();
                String error = "{\"error\": \"Internal Server Error\"}";
                byte[] responseBytes = error.getBytes("UTF-8");
                exchange.sendResponseHeaders(500, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            }
        }
    }

    static class PrevisaoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            setCORSHeaders(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                String query = exchange.getRequestURI().getQuery(); // e.g. cidadeId=244
                int cidadeId = 244; // default to Sao Paulo
                if (query != null && query.contains("cidadeId=")) {
                    String idStr = query.split("cidadeId=")[1].split("&")[0];
                    cidadeId = Integer.parseInt(idStr);
                }

                String previsaoXML = WeatherForecastService.previsoesParaSeteDias(cidadeId);
                XStreamParser<PrevisaoCidade, ListaCidades> xspPrevisoes = new XStreamParser<>();
                PrevisaoCidade pc = xspPrevisoes.previsao(previsaoXML);

                String jsonResponse = JsonUtils.toJson(pc);
                byte[] responseBytes = jsonResponse.getBytes("UTF-8");
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            } catch (Throwable e) {
                e.printStackTrace();
                String error = "{\"error\": \"Internal Server Error\"}";
                byte[] responseBytes = error.getBytes("UTF-8");
                exchange.sendResponseHeaders(500, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            }
        }
    }
}
