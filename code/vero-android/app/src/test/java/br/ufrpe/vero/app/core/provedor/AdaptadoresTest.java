package br.ufrpe.vero.app.core.provedor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

import java.util.List;

public class AdaptadoresTest {

    private static final List<Mensagem> CONVERSA = List.of(
            Mensagem.usuario("oi"), Mensagem.vero("olá"), Mensagem.usuario("e aí?"));

    private static Provedor prov(Provedor.Protocolo p, String url, String chave) {
        return new Provedor("x", "X", p, url, chave, "m", "", "", true);
    }

    @Test
    public void geminiMontaPedidoComPapeisSistemaEBusca() throws Exception {
        Adaptador.Pedido p = new AdaptadorGemini().gerar(Predefinicoes.gemini("k"), "gemini-4-hydrogen",
                "seja breve", CONVERSA, true);
        assertEquals("https://generativelanguage.googleapis.com/v1/models/gemini-4-hydrogen:generateContent", p.url);
        assertEquals("k", p.cabecalhos.get("x-goog-api-key"));
        assertEquals("model", p.corpo.getJSONArray("contents").getJSONObject(1).getString("role"));
        assertEquals("seja breve", p.corpo.getJSONObject("systemInstruction")
                .getJSONArray("parts").getJSONObject(0).getString("text"));
        assertTrue(p.corpo.has("tools"));
    }

    @Test
    public void geminiListaSoModelosDeGeracao() throws Exception {
        JSONObject r = new JSONObject("{\"models\":[{\"name\":\"models/gemini-4-hydrogen\","
                + "\"supportedGenerationMethods\":[\"generateContent\"]},{\"name\":\"models/embed\","
                + "\"supportedGenerationMethods\":[\"embedContent\"]}]}");
        assertEquals(List.of("gemini-4-hydrogen"), new AdaptadorGemini().lerModelos(r));
    }

    @Test
    public void openAiMontaChatCompletionsSemBusca() throws Exception {
        Adaptador.Pedido p = new AdaptadorOpenAi().gerar(prov(Provedor.Protocolo.OPENAI,
                "https://api.deepseek.com/", "sk"), "deepseek-x", "sis", CONVERSA, true);
        assertEquals("https://api.deepseek.com/chat/completions", p.url);
        assertEquals("Bearer sk", p.cabecalhos.get("Authorization"));
        assertEquals("system", p.corpo.getJSONArray("messages").getJSONObject(0).getString("role"));
        assertEquals("assistant", p.corpo.getJSONArray("messages").getJSONObject(2).getString("role"));
        assertFalse(p.corpo.has("tools"));
    }

    @Test
    public void openAiSemChaveNaoMandaAuthorization() throws Exception {
        Adaptador.Pedido p = new AdaptadorOpenAi().gerar(prov(Provedor.Protocolo.OPENAI,
                "http://192.168.0.10:11434/v1", ""), "llama", null, CONVERSA, false);
        assertNull(p.cabecalhos.get("Authorization"));
    }

    @Test
    public void openAiLeRespostaEModelosNasDuasFormas() throws Exception {
        AdaptadorOpenAi a = new AdaptadorOpenAi();
        assertEquals("veredito: confirmado", a.ler(new JSONObject(
                "{\"choices\":[{\"message\":{\"content\":\" veredito: confirmado \"}}]}")).texto);
        assertEquals(List.of("a", "b"), a.lerModelos(new JSONObject("{\"data\":[{\"id\":\"a\"},{\"id\":\"b\"}]}")));
        assertEquals(List.of("rota"), a.lerModelos(new JSONObject(
                "{\"models\":{\"rota\":{\"id\":\"canonico\"},\"versao\":\"1\"}}")));
    }

    @Test
    public void anthropicTrataV1ComoAMesmaRaizELeFontesDaBusca() throws Exception {
        AdaptadorAnthropic a = new AdaptadorAnthropic();
        Adaptador.Pedido p = a.gerar(prov(Provedor.Protocolo.ANTHROPIC, "https://api.anthropic.com/v1", "k"),
                "claude", "sis", CONVERSA, true);
        assertEquals("https://api.anthropic.com/v1/messages", p.url);
        assertEquals("2023-06-01", p.cabecalhos.get("anthropic-version"));
        assertEquals("web_search", p.corpo.getJSONArray("tools").getJSONObject(0).getString("name"));
        Adaptador.Resposta r = a.ler(new JSONObject("{\"content\":["
                + "{\"type\":\"server_tool_use\"},"
                + "{\"type\":\"web_search_tool_result\",\"content\":[{\"type\":\"web_search_result\","
                + "\"url\":\"https://f\",\"title\":\"Fonte\"}]},"
                + "{\"type\":\"text\",\"text\":\"veredito: \"},{\"type\":\"text\",\"text\":\"incoerente\"}]}"));
        assertEquals("veredito: incoerente", r.texto);
        assertEquals("https://f", r.fontes.get(0).link);
    }

    @Test
    public void provedorIdaEVoltaEBuscaSoOndeExiste() throws Exception {
        Provedor p = new Provedor("d", "DeepSeek", Provedor.Protocolo.OPENAI, "https://x/", "k",
                "a", "", "", true);
        assertFalse(p.buscaNaWeb);
        assertEquals("https://x", p.endereco);
        assertEquals("a", p.triagemOuChecagem());
        Provedor q = Provedor.deJson(Predefinicoes.gemini("k").paraJson());
        assertEquals("gemini-3.5-flash-lite", q.modeloTriagem);
        assertTrue(q.buscaNaWeb);
        assertTrue(q.pronto());
    }
}
