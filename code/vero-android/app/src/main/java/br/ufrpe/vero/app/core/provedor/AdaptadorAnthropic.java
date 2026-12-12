package br.ufrpe.vero.app.core.provedor;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import br.ufrpe.vero.app.core.Veredito;

/** Anthropic Messages (/v1/messages), com a ferramenta de busca na web do servidor. */
public final class AdaptadorAnthropic implements Adaptador {

    @Override
    public Pedido gerar(Provedor p, String modelo, String sistema, List<Mensagem> conversa,
                        boolean comBusca) throws Exception {
        JSONArray msgs = new JSONArray();
        for (Mensagem m : conversa) {
            msgs.put(new JSONObject()
                    .put("role", m.papel == Mensagem.Papel.USUARIO ? "user" : "assistant")
                    .put("content", m.texto));
        }
        JSONObject corpo = new JSONObject().put("model", modelo).put("max_tokens", 1024)
                .put("messages", msgs);
        if (sistema != null && !sistema.isEmpty()) corpo.put("system", sistema);
        if (comBusca) {
            corpo.put("tools", new JSONArray().put(new JSONObject()
                    .put("type", "web_search_20250305").put("name", "web_search")
                    .put("max_uses", 3)));
        }
        return new Pedido("POST", raiz(p) + "/v1/messages", corpo)
                .com("x-api-key", p.chave).com("anthropic-version", "2023-06-01");
    }

    /** Junta os blocos de texto; as fontes vêm dos resultados da busca, não do texto. */
    @Override
    public Resposta ler(JSONObject r) {
        StringBuilder texto = new StringBuilder();
        List<Veredito.Fonte> fontes = new ArrayList<>();
        JSONArray blocos = r.optJSONArray("content");
        for (int i = 0; blocos != null && i < blocos.length(); i++) {
            JSONObject b = blocos.optJSONObject(i);
            if ("text".equals(b.optString("type"))) texto.append(b.optString("text"));
            if ("web_search_tool_result".equals(b.optString("type"))) {
                JSONArray res = b.optJSONArray("content");
                for (int j = 0; res != null && j < res.length(); j++) {
                    JSONObject f = res.optJSONObject(j);
                    if (f != null && !f.optString("url").isEmpty()) {
                        fontes.add(new Veredito.Fonte(f.optString("title"), f.optString("url")));
                    }
                }
            }
        }
        return new Resposta(texto.toString().trim(), fontes);
    }

    @Override
    public Pedido listarModelos(Provedor p) {
        return new Pedido("GET", raiz(p) + "/v1/models?limit=1000", null)
                .com("x-api-key", p.chave).com("anthropic-version", "2023-06-01");
    }

    @Override
    public List<String> lerModelos(JSONObject r) {
        List<String> ids = new ArrayList<>();
        JSONArray data = r.optJSONArray("data");
        for (int i = 0; data != null && i < data.length(); i++) {
            String id = data.optJSONObject(i).optString("id");
            if (!id.isEmpty()) ids.add(id);
        }
        return ids;
    }

    /** Como no DeepSeek Harness, "…/v1" e "…" valem como a mesma raiz da API. */
    static String raiz(Provedor p) {
        return p.endereco.endsWith("/v1") ? p.endereco.substring(0, p.endereco.length() - 3)
                : p.endereco;
    }
}
