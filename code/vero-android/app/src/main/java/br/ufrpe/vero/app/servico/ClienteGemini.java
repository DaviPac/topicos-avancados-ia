package br.ufrpe.vero.app.servico;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;
import org.json.JSONObject;

import br.ufrpe.vero.app.core.LeitorDeVeredito;
import br.ufrpe.vero.app.core.Prompts;
import br.ufrpe.vero.app.core.Veredito;

/**
 * Chama a Gemini API pela REST (o mesmo "generateContent" que o SDK google-genai usa no tec),
 * com a ferramenta de busca na internet ligada na checagem. Bloqueia: chame fora da UI.
 */
public final class ClienteGemini {

    private static final String BASE = "https://generativelanguage.googleapis.com/v1/models/";

    /** O que o cliente precisa saber; a Config do app implementa. */
    public interface Ajustes {
        String chave();

        String modelo();

        String modeloTriagem();
    }

    private final Ajustes config;

    public ClienteGemini(Ajustes config) {
        this.config = config;
    }

    public Veredito checar(String texto, String origem) {
        long inicio = System.currentTimeMillis();
        try {
            JSONObject r = gerar(config.modelo(), Prompts.checagem(texto), true, 90_000);
            String resposta = LeitorDeVeredito.textoDaResposta(r);
            return new Veredito(LeitorDeVeredito.rotulo(resposta), resposta,
                    LeitorDeVeredito.fontes(r), texto, origem, inicio,
                    System.currentTimeMillis() - inicio);
        } catch (Exception e) {
            return Veredito.erro(e.getMessage(), texto, origem);
        }
    }

    /** Triagem rápida com o modelo pequeno, sem busca. */
    public boolean triagem(String texto) throws Exception {
        JSONObject r = gerar(config.modeloTriagem(), Prompts.triagem(texto), false, 15_000);
        return Prompts.triagemDisseSim(LeitorDeVeredito.textoDaResposta(r));
    }

    private JSONObject gerar(String modelo, String prompt, boolean comBusca, int timeoutMs)
            throws Exception {
        String chave = config.chave();
        if (chave.isEmpty()) throw new IllegalStateException("sem chave do Gemini");
        JSONObject corpo = new JSONObject().put("contents", new JSONArray().put(
                new JSONObject().put("parts", new JSONArray().put(
                        new JSONObject().put("text", prompt)))));
        if (comBusca) {
            corpo.put("tools", new JSONArray().put(
                    new JSONObject().put("google_search", new JSONObject())));
        }
        HttpURLConnection con = (HttpURLConnection)
                new URL(BASE + modelo + ":generateContent").openConnection();
        con.setRequestMethod("POST");
        con.setConnectTimeout(15_000);
        con.setReadTimeout(timeoutMs);
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("x-goog-api-key", chave);
        try (OutputStream out = con.getOutputStream()) {
            out.write(corpo.toString().getBytes(StandardCharsets.UTF_8));
        }
        int status = con.getResponseCode();
        String texto = ler(status < 400 ? con.getInputStream() : con.getErrorStream());
        if (status >= 400) {
            String msg = new JSONObject(texto).optJSONObject("error") != null
                    ? new JSONObject(texto).getJSONObject("error").optString("message")
                    : texto;
            throw new IllegalStateException("Gemini " + status + ": " + msg);
        }
        return new JSONObject(texto);
    }

    private static String ler(InputStream in) throws Exception {
        if (in == null) return "{}";
        try (InputStream i = in) {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = i.read(buf)) > 0) b.write(buf, 0, n);
            return b.toString("UTF-8");
        }
    }
}
