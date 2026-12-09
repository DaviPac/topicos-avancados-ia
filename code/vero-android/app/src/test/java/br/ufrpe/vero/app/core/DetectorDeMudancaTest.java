package br.ufrpe.vero.app.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;

public class DetectorDeMudancaTest {

    private static final String POST = "18:30 Instagram EIFFEL TOWER NO MORE! Most iconic "
            + "landmark in Paris is going to be demolished next year 3.621 curtidas";

    @Test
    public void primeiraTelaContaComoMudanca() {
        assertTrue(new DetectorDeMudanca(0.85).mudou(POST));
    }

    @Test
    public void relogioECurtidasNaoContamComoMudanca() {
        DetectorDeMudanca d = new DetectorDeMudanca(0.85);
        d.mudou(POST);
        assertFalse(d.mudou(POST.replace("18:30", "18:31").replace("3.621", "3.622")));
    }

    @Test
    public void outroPostContaComoMudanca() {
        DetectorDeMudanca d = new DetectorDeMudanca(0.85);
        d.mudou(POST);
        assertTrue(d.mudou("Lula defende ajuste fiscal e diz que não se pode gastar dinheiro à toa"));
    }

    @Test
    public void esquecerFazAMesmaTelaContarDeNovo() {
        DetectorDeMudanca d = new DetectorDeMudanca(0.85);
        d.mudou(POST);
        d.esquecer();
        assertTrue(d.mudou(POST));
    }

    @Test
    public void cacheReaproveitaTelaQuaseIgual() {
        CacheDeVereditos c = new CacheDeVereditos(2, 0.85);
        Veredito v = new Veredito(Veredito.Rotulo.INCOERENTE, "", new ArrayList<>(), POST, "x", 0, 0);
        c.guardar(POST, v);
        assertNotNull(c.procurar(POST.replace("18:30", "09:12")));
        assertNull(c.procurar("um texto completamente diferente sobre outro assunto qualquer"));
    }

    /** Tela com pouco texto (menu, lixo de OCR) não reaproveita veredito: era um "confirmado" falso. */
    @Test
    public void cacheIgnoraTextoCurto() {
        CacheDeVereditos c = new CacheDeVereditos(2, 0.85);
        Veredito v = new Veredito(Veredito.Rotulo.CONFIRMADO, "", new ArrayList<>(), "", "x", 0, 0);
        c.guardar("Checar Conversar Detalhes confirmado", v);
        assertNull(c.procurar("Checar Conversar Detalhes confirmado"));
    }

    @Test
    public void cacheNaoGuardaErro() {
        CacheDeVereditos c = new CacheDeVereditos(2, 0.85);
        c.guardar(POST, Veredito.erro("sem rede", POST, "x"));
        assertNull(c.procurar(POST));
    }

    @Test
    public void cacheDescartaOMaisAntigo() {
        CacheDeVereditos c = new CacheDeVereditos(1, 0.85);
        Veredito v = new Veredito(Veredito.Rotulo.CONFIRMADO, "", new ArrayList<>(), "", "x", 0, 0);
        String um = "primeiro texto sobre vacina obrigatoria nas escolas publicas do estado";
        String dois = "segundo texto sobre eleicao municipal com urna eletronica fraudada agora";
        c.guardar(um, v);
        c.guardar(dois, v);
        assertNull(c.procurar(um));
        assertEquals(v, c.procurar(dois));
    }
}
