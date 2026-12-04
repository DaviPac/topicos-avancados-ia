package br.ufrpe.vero.app.servico;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import org.junit.Test;

import java.util.List;

import br.ufrpe.vero.app.core.Prompts;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.core.provedor.Adaptador;
import br.ufrpe.vero.app.core.provedor.Mensagem;
import br.ufrpe.vero.app.core.provedor.Predefinicoes;
import br.ufrpe.vero.app.core.provedor.Provedor;

/**
 * Chama a Gemini API de verdade pelo provedor padrão. Só roda com GEMINI_API_KEY no ambiente
 * (gasta crédito): set -a && . ../../segredos.env && set +a && ./gradlew testDebugUnitTest
 */
public class ClienteModeloIntegracaoTest {

    private static final String CHAVE = System.getenv("GEMINI_API_KEY");

    private static Provedor gemini() {
        assumeTrue(CHAVE != null && !CHAVE.isEmpty());
        return Predefinicoes.gemini(CHAVE);
    }

    @Test
    public void checaBoatoDaTorreEiffel() {
        Veredito v = ClienteModelo.checar(gemini(), "EIFFEL TOWER NO MORE! Most iconic landmark "
                + "in Paris, Eiffel Tower is going to be demolished next year after lease expiry, "
                + "due to rising complaints!", "teste");
        assertEquals(v.respostaDoModelo, Veredito.Rotulo.INCOERENTE, v.rotulo);
    }

    @Test
    public void triagemSeparaBoatoDeConversa() throws Exception {
        Provedor p = gemini();
        assertTrue(ClienteModelo.triagem(p, "URGENTE: governo vai cortar o Bolsa Família de quem "
                + "votou no Bolsonaro, compartilhe!"));
        assertFalse(ClienteModelo.triagem(p, "Oi amor, chego em casa às 19h, compra pão?"));
    }

    @Test
    public void conversaUsaOContextoDaTela() throws Exception {
        Provedor p = gemini();
        Veredito v = new Veredito(Veredito.Rotulo.INCOERENTE, "veredito: incoerente",
                List.of(), "A Torre Eiffel será demolida em 2027.", "teste", 0, 0);
        String sistema = Prompts.sistemaDaConversa(v.textoLido, v);
        Adaptador.Resposta r = ClienteModelo.conversar(p, sistema,
                List.of(Mensagem.usuario("Qual monumento o post dizia que seria demolido? "
                        + "Responda só o nome.")));
        assertTrue(r.texto, r.texto.toLowerCase().contains("eiffel"));
    }

    @Test
    public void listaModelosDoGemini() throws Exception {
        List<String> ids = ClienteModelo.listarModelos(gemini());
        assertTrue(ids.contains("gemini-4-hydrogen"));
    }

    @Test
    public void chaveErradaViraVereditoDeErro() {
        Veredito v = ClienteModelo.checar(Predefinicoes.gemini("chave-invalida"), "qualquer", "t");
        assertEquals(Veredito.Rotulo.ERRO, v.rotulo);
    }
}
