package br.ufrpe.vero.app.core;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Lê a resposta do Gemini. O tec mostrou que o modelo nem sempre obedece ao formato de uma
 * linha ("veredito: x"): às vezes escreve um texto longo, em negrito, e só no fim põe o
 * veredito. Por isso o rótulo é procurado na última ocorrência de "veredito", e as fontes
 * vêm dos metadados da busca, nunca do texto.
 */
public final class LeitorDeVeredito {

    private LeitorDeVeredito() {
    }

    /** Junta o texto de todas as partes do primeiro candidato. */
    public static String textoDaResposta(JSONObject resposta) {
        JSONArray candidatos = resposta.optJSONArray("candidates");
        if (candidatos == null || candidatos.length() == 0) return "";
        JSONObject conteudo = candidatos.optJSONObject(0).optJSONObject("content");
        JSONArray partes = conteudo == null ? null : conteudo.optJSONArray("parts");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; partes != null && i < partes.length(); i++) {
            sb.append(partes.optJSONObject(i).optString("text", ""));
        }
        return sb.toString().trim();
    }

    /** As fontes da busca (groundingMetadata.groundingChunks[].web). */
    public static List<Veredito.Fonte> fontes(JSONObject resposta) {
        List<Veredito.Fonte> fontes = new ArrayList<>();
        JSONArray candidatos = resposta.optJSONArray("candidates");
        if (candidatos == null || candidatos.length() == 0) return fontes;
        JSONObject meta = candidatos.optJSONObject(0).optJSONObject("groundingMetadata");
        JSONArray pedacos = meta == null ? null : meta.optJSONArray("groundingChunks");
        for (int i = 0; pedacos != null && i < pedacos.length(); i++) {
            JSONObject web = pedacos.optJSONObject(i).optJSONObject("web");
            if (web != null && !web.optString("uri").isEmpty()) {
                fontes.add(new Veredito.Fonte(web.optString("title"), web.optString("uri")));
            }
        }
        return fontes;
    }

    /** O rótulo da lupa a partir do texto do modelo. */
    public static Veredito.Rotulo rotulo(String texto) {
        String t = normalizar(texto);
        int i = t.lastIndexOf("veredito");
        String trecho = i >= 0 ? t.substring(i + "veredito".length()) : t;
        Veredito.Rotulo r = primeiroRotulo(trecho);
        if (r != null) return r;
        r = primeiroRotulo(t);
        return r != null ? r : Veredito.Rotulo.NAO_TEM_CERTEZA;
    }

    private static Veredito.Rotulo primeiroRotulo(String t) {
        int conf = t.indexOf("confirmado");
        int inc = t.indexOf("incoerente");
        int nao = t.indexOf("nao tem certeza");
        int menor = Integer.MAX_VALUE;
        Veredito.Rotulo r = null;
        if (conf >= 0 && conf < menor) { menor = conf; r = Veredito.Rotulo.CONFIRMADO; }
        if (inc >= 0 && inc < menor) { menor = inc; r = Veredito.Rotulo.INCOERENTE; }
        if (nao >= 0 && nao < menor) { r = Veredito.Rotulo.NAO_TEM_CERTEZA; }
        return r;
    }

    static String normalizar(String s) {
        String semAcento = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(java.util.Locale.ROOT).replaceAll("[*_`#]", "").replaceAll("\\s+", " ");
    }
}
