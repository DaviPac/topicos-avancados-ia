package br.ufrpe.vero.app.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** O resultado de uma checagem: o rótulo da lupa, o texto do modelo e as fontes da busca. */
public final class Veredito {

    public enum Rotulo {
        CONFIRMADO("confirmado"),
        INCOERENTE("incoerente"),
        NAO_TEM_CERTEZA("não tem certeza"),
        ERRO("erro");

        public final String texto;

        Rotulo(String texto) {
            this.texto = texto;
        }
    }

    /** Uma fonte da busca, tirada dos metadados da resposta (não do texto do modelo). */
    public static final class Fonte {
        public final String titulo;
        public final String link;

        public Fonte(String titulo, String link) {
            this.titulo = titulo;
            this.link = link;
        }
    }

    public final Rotulo rotulo;
    public final String respostaDoModelo;
    public final List<Fonte> fontes;
    public final String textoLido;
    public final String origem;
    public final long quando;
    public final long duracaoMs;
    /** Diagnóstico: o texto do OCR antes da limpeza e o print em cinza que foi lido. */
    public String textoBruto = "";
    public String imagem = "";
    /** Se o provedor tinha a busca na internet ligada, e quantas vezes o modelo foi chamado. */
    public boolean buscaLigada = false;
    public int tentativas = 1;

    public Veredito(Rotulo rotulo, String respostaDoModelo, List<Fonte> fontes,
                    String textoLido, String origem, long quando, long duracaoMs) {
        this.rotulo = rotulo;
        this.respostaDoModelo = respostaDoModelo;
        this.fontes = Collections.unmodifiableList(new ArrayList<>(fontes));
        this.textoLido = textoLido;
        this.origem = origem;
        this.quando = quando;
        this.duracaoMs = duracaoMs;
    }

    public static Veredito erro(String motivo, String textoLido, String origem) {
        return new Veredito(Rotulo.ERRO, motivo, new ArrayList<>(), textoLido, origem,
                System.currentTimeMillis(), 0);
    }

    public JSONObject paraJson() throws JSONException {
        JSONArray lista = new JSONArray();
        for (Fonte f : fontes) {
            lista.put(new JSONObject().put("titulo", f.titulo).put("link", f.link));
        }
        return new JSONObject()
                .put("rotulo", rotulo.name())
                .put("resposta", respostaDoModelo)
                .put("fontes", lista)
                .put("texto", textoLido)
                .put("origem", origem)
                .put("quando", quando)
                .put("duracao", duracaoMs)
                .put("bruto", textoBruto)
                .put("imagem", imagem)
                .put("buscaLigada", buscaLigada)
                .put("tentativas", tentativas);
    }

    public static Veredito deJson(JSONObject o) throws JSONException {
        List<Fonte> fontes = new ArrayList<>();
        JSONArray lista = o.optJSONArray("fontes");
        for (int i = 0; lista != null && i < lista.length(); i++) {
            JSONObject f = lista.getJSONObject(i);
            fontes.add(new Fonte(f.optString("titulo"), f.optString("link")));
        }
        Veredito v = new Veredito(Rotulo.valueOf(o.getString("rotulo")), o.optString("resposta"),
                fontes, o.optString("texto"), o.optString("origem"),
                o.optLong("quando"), o.optLong("duracao"));
        v.textoBruto = o.optString("bruto");
        v.imagem = o.optString("imagem");
        v.buscaLigada = o.optBoolean("buscaLigada", false);
        v.tentativas = o.optInt("tentativas", 1);
        return v;
    }
}
