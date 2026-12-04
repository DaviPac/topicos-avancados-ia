package br.ufrpe.vero.app.core.provedor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Qualquer endpoint compatível com OpenAI (DeepSeek, OpenAI, OpenRouter, Ollama…), por
 * /chat/completions. Não há busca na internet padronizada nesse protocolo: o veredito sai só
 * do que o modelo sabe, e sem fontes.
 */
public final class AdaptadorOpenAi implements Adaptador {

    @Override
    public Pedido gerar(Provedor p, String modelo, String sistema, List<Mensagem> conversa,
                        boolean comBusca) throws Exception {
        JSONArray msgs = new JSONArray();
        if (sistema != null && !sistema.isEmpty()) {
            msgs.put(new JSONObject().put("role", "system").put("content", sistema));
        }
        for (Mensagem m : conversa) {
            msgs.put(new JSONObject()
                    .put("role", m.papel == Mensagem.Papel.USUARIO ? "user" : "assistant")
                    .put("content", m.texto));
        }
        JSONObject corpo = new JSONObject().put("model", modelo).put("messages", msgs);
        Pedido pedido = new Pedido("POST", p.endereco + "/chat/completions", corpo);
        return p.chave.isEmpty() ? pedido : pedido.com("Authorization", "Bearer " + p.chave);
    }

    @Override
    public Resposta ler(JSONObject r) {
        JSONArray escolhas = r.optJSONArray("choices");
        JSONObject msg = escolhas == null || escolhas.length() == 0 ? null
                : escolhas.optJSONObject(0).optJSONObject("message");
        return new Resposta(msg == null ? "" : msg.optString("content").trim(), new ArrayList<>());
    }

    @Override
    public Pedido listarModelos(Provedor p) {
        Pedido pedido = new Pedido("GET", p.endereco + "/models", null);
        return p.chave.isEmpty() ? pedido : pedido.com("Authorization", "Bearer " + p.chave);
    }

    /**
     * Como no DeepSeek Harness: aceita a lista "data" (padrão) ou o objeto "models" que alguns
     * gateways publicam, em que a chave de cada entrada é o id aceito nos pedidos.
     */
    @Override
    public List<String> lerModelos(JSONObject r) {
        List<String> ids = new ArrayList<>();
        JSONArray data = r.optJSONArray("data");
        if (data != null) {
            for (int i = 0; i < data.length(); i++) {
                String id = data.optJSONObject(i).optString("id");
                if (!id.isEmpty()) ids.add(id);
            }
            return ids;
        }
        JSONObject mapa = r.optJSONObject("models");
        if (mapa != null) {
            for (Iterator<String> k = mapa.keys(); k.hasNext(); ) {
                String chave = k.next();
                if (mapa.optJSONObject(chave) != null) ids.add(chave);
            }
        }
        return ids;
    }
}
