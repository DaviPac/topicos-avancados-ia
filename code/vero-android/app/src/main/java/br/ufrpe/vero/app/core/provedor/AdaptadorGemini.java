package br.ufrpe.vero.app.core.provedor;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import br.ufrpe.vero.app.core.LeitorDeVeredito;

/** Gemini API (generateContent), com a ferramenta google_search: o caminho do tec. */
public final class AdaptadorGemini implements Adaptador {

    @Override
    public Pedido gerar(Provedor p, String modelo, String sistema, List<Mensagem> conversa,
                        boolean comBusca) throws Exception {
        JSONArray contents = new JSONArray();
        for (Mensagem m : conversa) {
            contents.put(new JSONObject()
                    .put("role", m.papel == Mensagem.Papel.USUARIO ? "user" : "model")
                    .put("parts", new JSONArray().put(new JSONObject().put("text", m.texto))));
        }
        JSONObject corpo = new JSONObject().put("contents", contents);
        if (sistema != null && !sistema.isEmpty()) {
            corpo.put("systemInstruction", new JSONObject().put("parts",
                    new JSONArray().put(new JSONObject().put("text", sistema))));
        }
        if (comBusca) {
            corpo.put("tools", new JSONArray().put(
                    new JSONObject().put("google_search", new JSONObject())));
        }
        return new Pedido("POST", p.endereco + "/models/" + modelo + ":generateContent", corpo)
                .com("x-goog-api-key", p.chave);
    }

    @Override
    public Resposta ler(JSONObject r) {
        return new Resposta(LeitorDeVeredito.textoDaResposta(r), LeitorDeVeredito.fontes(r));
    }

    @Override
    public Pedido listarModelos(Provedor p) {
        return new Pedido("GET", p.endereco + "/models?pageSize=1000", null)
                .com("x-goog-api-key", p.chave);
    }

    /** models[].name vem como "models/x"; só entram os que aceitam generateContent. */
    @Override
    public List<String> lerModelos(JSONObject r) {
        List<String> ids = new ArrayList<>();
        JSONArray modelos = r.optJSONArray("models");
        for (int i = 0; modelos != null && i < modelos.length(); i++) {
            JSONObject m = modelos.optJSONObject(i);
            JSONArray acoes = m.optJSONArray("supportedGenerationMethods");
            if (acoes != null && !acoes.toString().contains("generateContent")) continue;
            String nome = m.optString("name");
            ids.add(nome.startsWith("models/") ? nome.substring(7) : nome);
        }
        return ids;
    }
}
