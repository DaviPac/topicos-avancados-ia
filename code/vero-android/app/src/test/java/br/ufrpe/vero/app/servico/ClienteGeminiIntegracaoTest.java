package br.ufrpe.vero.app.servico;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import org.junit.Test;

import br.ufrpe.vero.app.core.Veredito;

/**
 * Chama a Gemini API de verdade. Só roda com GEMINI_API_KEY no ambiente (gasta crédito):
 *   set -a && . ../../segredos.env && set +a && ./gradlew testDebugUnitTest
 * Sem a chave, os testes são pulados.
 */
public class ClienteGeminiIntegracaoTest {

    private static final String CHAVE = System.getenv("GEMINI_API_KEY");

    private static ClienteGemini cliente(String chave) {
        return new ClienteGemini(new ClienteGemini.Ajustes() {
            public String chave() { return chave; }
            public String modelo() { return "gemini-4-hydrogen"; }
            public String modeloTriagem() { return "gemini-3.5-flash-lite"; }
        });
    }

    @Test
    public void checaBoatoDaTorreEiffel() {
        assumeTrue(CHAVE != null && !CHAVE.isEmpty());
        Veredito v = cliente(CHAVE).checar("EIFFEL TOWER NO MORE! Most iconic landmark in "
                + "Paris, Eiffel Tower is going to be demolished next year after lease expiry, "
                + "due to rising complaints!", "teste");
        assertNotEquals(v.respostaDoModelo, Veredito.Rotulo.ERRO, v.rotulo);
        assertEquals(Veredito.Rotulo.INCOERENTE, v.rotulo);
        assertTrue(v.duracaoMs > 0);
    }

    @Test
    public void triagemSeparaBoatoDeConversa() throws Exception {
        assumeTrue(CHAVE != null && !CHAVE.isEmpty());
        ClienteGemini c = cliente(CHAVE);
        assertTrue(c.triagem("URGENTE: governo vai cortar o Bolsa Família de quem votou no "
                + "Bolsonaro, compartilhe!"));
        assertFalse(c.triagem("Oi amor, chego em casa às 19h, compra pão na padaria?"));
    }

    @Test
    public void chaveErradaViraVereditoDeErro() {
        Veredito v = cliente("chave-invalida").checar("qualquer texto", "teste");
        assertEquals(Veredito.Rotulo.ERRO, v.rotulo);
    }
}
