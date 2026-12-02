package br.ufrpe.vero.app.core;

import static org.junit.Assert.assertEquals;

import org.json.JSONObject;
import org.junit.Test;

import java.util.List;

public class LeitorDeVereditoTest {

    @Test
    public void linhaSimples() {
        assertEquals(Veredito.Rotulo.INCOERENTE, LeitorDeVeredito.rotulo("veredito: incoerente"));
        assertEquals(Veredito.Rotulo.CONFIRMADO, LeitorDeVeredito.rotulo("Veredito: Confirmado."));
        assertEquals(Veredito.Rotulo.NAO_TEM_CERTEZA,
                LeitorDeVeredito.rotulo("veredito: não tem certeza"));
    }

    /** Caso visto no tec (§ 3): texto longo que só no fim traz o veredito, em negrito. */
    @Test
    public void textoLongoComNegritoNoFim() {
        String r = "De acordo com agências de checagem, o conteúdo é **incoerente** (enganoso). "
                + "O texto foi confirmado como falso pelo Boatos.org.\n\n**veredito:** incoerente.";
        assertEquals(Veredito.Rotulo.INCOERENTE, LeitorDeVeredito.rotulo(r));
    }

    /** Caso visto no tec (§ 3): o Macron veio em parágrafos, sem a linha "veredito:". */
    @Test
    public void semPalavraVereditoUsaOPrimeiroRotulo() {
        String r = "O texto corresponde a uma reportagem real e está confirmado por outros veículos.";
        assertEquals(Veredito.Rotulo.CONFIRMADO, LeitorDeVeredito.rotulo(r));
    }

    @Test
    public void semRotuloNenhumViraNaoTemCerteza() {
        assertEquals(Veredito.Rotulo.NAO_TEM_CERTEZA, LeitorDeVeredito.rotulo("não sei dizer"));
        assertEquals(Veredito.Rotulo.NAO_TEM_CERTEZA, LeitorDeVeredito.rotulo(""));
    }

    @Test
    public void leTextoEFontesDaRespostaDaApi() throws Exception {
        JSONObject r = new JSONObject("{\"candidates\":[{\"content\":{\"parts\":["
                + "{\"text\":\"veredito: \"},{\"text\":\"incoerente\"}]},"
                + "\"groundingMetadata\":{\"groundingChunks\":["
                + "{\"web\":{\"uri\":\"https://a\",\"title\":\"band.com.br\"}},"
                + "{\"retrievedContext\":{}},"
                + "{\"web\":{\"uri\":\"https://b\",\"title\":\"g1.globo.com\"}}]}}]}");
        assertEquals("veredito: incoerente", LeitorDeVeredito.textoDaResposta(r));
        List<Veredito.Fonte> f = LeitorDeVeredito.fontes(r);
        assertEquals(2, f.size());
        assertEquals("band.com.br", f.get(0).titulo);
        assertEquals("https://b", f.get(1).link);
    }

    @Test
    public void respostaSemCandidatosNaoQuebra() throws Exception {
        JSONObject r = new JSONObject("{}");
        assertEquals("", LeitorDeVeredito.textoDaResposta(r));
        assertEquals(0, LeitorDeVeredito.fontes(r).size());
    }

    @Test
    public void vereditoIdaEVoltaEmJson() throws Exception {
        Veredito v = new Veredito(Veredito.Rotulo.CONFIRMADO, "veredito: confirmado",
                List.of(new Veredito.Fonte("t", "https://x")), "texto", "manual", 10, 20);
        Veredito w = Veredito.deJson(v.paraJson());
        assertEquals(v.rotulo, w.rotulo);
        assertEquals("https://x", w.fontes.get(0).link);
        assertEquals(20, w.duracaoMs);
    }
}
