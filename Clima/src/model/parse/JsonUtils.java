package model.parse;

import model.Cidade;
import model.ListaCidades;
import model.Previsao;
import model.PrevisaoCidade;

public class JsonUtils {

    public static String toJson(ListaCidades listaCidades) {
        if (listaCidades == null || listaCidades.getCidades() == null) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < listaCidades.getCidades().size(); i++) {
            Cidade c = listaCidades.getCidades().get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(c.getId()).append(",\n");
            sb.append("    \"nome\": \"").append(escape(c.getNome())).append("\",\n");
            sb.append("    \"uf\": \"").append(escape(c.getUf())).append("\"\n");
            sb.append("  }");
            if (i < listaCidades.getCidades().size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toJson(PrevisaoCidade pc) {
        if (pc == null) {
            return "{}";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"nome\": \"").append(escape(pc.getNome())).append("\",\n");
        sb.append("  \"uf\": \"").append(escape(pc.getUf())).append("\",\n");
        sb.append("  \"atualizacao\": \"").append(escape(pc.getAtualizacao())).append("\",\n");
        sb.append("  \"previsoes\": [\n");
        
        if (pc.getPrevisoes() != null) {
            for (int i = 0; i < pc.getPrevisoes().size(); i++) {
                Previsao p = pc.getPrevisoes().get(i);
                sb.append("    {\n");
                sb.append("      \"dia\": \"").append(escape(p.getDia())).append("\",\n");
                sb.append("      \"tempo\": \"").append(escape(p.getTempo())).append("\",\n");
                sb.append("      \"maxima\": \"").append(escape(p.getMaxima())).append("\",\n");
                sb.append("      \"minima\": \"").append(escape(p.getMinima())).append("\",\n");
                sb.append("      \"iuv\": \"").append(escape(p.getIuv())).append("\"\n");
                sb.append("    }");
                if (i < pc.getPrevisoes().size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
        }
        sb.append("  ]\n");
        sb.append("}");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\"", "\\\"");
    }
}
