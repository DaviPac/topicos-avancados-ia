package br.ufrpe.vero.app.core.provedor;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Uma "rota" de modelo, no espírito do DeepSeek Harness: um id, o protocolo que ela fala, o
 * endereço, a chave e os modelos escolhidos para cada papel (checagem, triagem, conversa).
 */
public final class Provedor {

    public enum Protocolo {
        GEMINI("Gemini (Google)", true),
        OPENAI("Compatível com OpenAI", false),
        ANTHROPIC("Anthropic Messages", true);

        public final String nome;
        /** Se o protocolo tem uma ferramenta de busca na internet que o app sabe ligar. */
        public final boolean temBusca;

        Protocolo(String nome, boolean temBusca) {
            this.nome = nome;
            this.temBusca = temBusca;
        }
    }

    public final String id;
    public final String nome;
    public final Protocolo protocolo;
    public final String endereco;
    public final String chave;
    public final String modeloChecagem;
    public final String modeloTriagem;
    public final String modeloConversa;
    public final boolean buscaNaWeb;

    public Provedor(String id, String nome, Protocolo protocolo, String endereco, String chave,
                    String modeloChecagem, String modeloTriagem, String modeloConversa,
                    boolean buscaNaWeb) {
        this.id = id;
        this.nome = nome;
        this.protocolo = protocolo;
        this.endereco = semBarraNoFim(endereco);
        this.chave = chave == null ? "" : chave.trim();
        this.modeloChecagem = modeloChecagem == null ? "" : modeloChecagem.trim();
        this.modeloTriagem = modeloTriagem == null ? "" : modeloTriagem.trim();
        this.modeloConversa = modeloConversa == null ? "" : modeloConversa.trim();
        this.buscaNaWeb = buscaNaWeb && protocolo.temBusca;
    }

    /** O modelo da triagem, ou o da checagem se nenhum foi escolhido. */
    public String triagemOuChecagem() {
        return modeloTriagem.isEmpty() ? modeloChecagem : modeloTriagem;
    }

    public String conversaOuChecagem() {
        return modeloConversa.isEmpty() ? modeloChecagem : modeloConversa;
    }

    public boolean pronto() {
        return !modeloChecagem.isEmpty() && (!chave.isEmpty() || endereco.contains("://10.")
                || endereco.contains("://192.168.") || endereco.contains("localhost"));
    }

    public Provedor comChave(String novaChave) {
        return new Provedor(id, nome, protocolo, endereco, novaChave, modeloChecagem,
                modeloTriagem, modeloConversa, buscaNaWeb);
    }

    public JSONObject paraJson() throws JSONException {
        return new JSONObject().put("id", id).put("nome", nome).put("protocolo", protocolo.name())
                .put("endereco", endereco).put("chave", chave)
                .put("checagem", modeloChecagem).put("triagem", modeloTriagem)
                .put("conversa", modeloConversa).put("busca", buscaNaWeb);
    }

    public static Provedor deJson(JSONObject o) {
        return new Provedor(o.optString("id"), o.optString("nome"),
                Protocolo.valueOf(o.optString("protocolo", "OPENAI")), o.optString("endereco"),
                o.optString("chave"), o.optString("checagem"), o.optString("triagem"),
                o.optString("conversa"), o.optBoolean("busca", true));
    }

    static String semBarraNoFim(String s) {
        String t = s == null ? "" : s.trim();
        while (t.endsWith("/")) t = t.substring(0, t.length() - 1);
        return t;
    }
}
