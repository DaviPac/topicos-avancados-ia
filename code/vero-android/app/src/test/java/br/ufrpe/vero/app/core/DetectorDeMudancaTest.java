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
        c.guardar("primeiro texto sobre vacina obrigatoria", v);
        c.guardar("segundo texto sobre eleicao municipal", v);
        assertNull(c.procurar("primeiro texto sobre vacina obrigatoria"));
        assertEquals(v, c.procurar("segundo texto sobre eleicao municipal"));
    }
}
