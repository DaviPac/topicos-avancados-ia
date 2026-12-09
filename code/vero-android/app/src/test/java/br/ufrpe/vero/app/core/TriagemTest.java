package br.ufrpe.vero.app.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TriagemTest {

    private final TriagemLocal local = new TriagemLocal(60);

    @Test
    public void boatoTipicoVaiParaChecagem() {
        assertTrue(local.deveChecar("URGENTE: o governo vai acabar com o Bolsa Família depois "
                + "da eleição, compartilhe antes que apaguem!"));
    }

    @Test
    public void conversaComumNaoVai() {
        assertFalse(local.deveChecar("oi tudo bem? vamos almoçar amanhã no restaurante perto "
                + "da faculdade, me avisa que horas você sai da aula"));
    }

    @Test
    public void textoCurtoNaoVai() {
        assertFalse(local.deveChecar("urgente governo"));
    }

    @Test
    public void palavraDentroDeOutraNaoConta() {
        // "lei" dentro de "leite" e "eleitoral" não pode somar ponto
        assertFalse(local.deveChecar("comprei leite e pão na padaria hoje cedo, o leite "
                + "estava mais barato que na semana passada, que coisa boa"));
    }

    @Test
    public void respostaDaTriagemPorModelo() {
        assertTrue(Prompts.triagemDisseSim("SIM"));
        assertTrue(Prompts.triagemDisseSim("Sim, há uma afirmação."));
        assertFalse(Prompts.triagemDisseSim("NAO"));
        assertFalse(Prompts.triagemDisseSim("Não"));
        assertFalse(Prompts.triagemDisseSim(""));
    }

    @Test
    public void promptDaChecagemEOMesmoDoTec() {
        assertEquals("Busque na internet e diga se o post abaixo é: confirmado, incoerente "
                + "ou não tem certeza. Responda em uma linha: \"veredito: <rótulo>\".\n\nX",
                Prompts.checagem("X"));
    }

    /** Caso do ENEM: "não tem certeza" sem fonte com a busca ligada pede uma segunda tentativa. */
    @Test
    public void insisteNaBuscaSoQuandoFaltouBusca() {
        Veredito semFonte = new Veredito(Veredito.Rotulo.NAO_TEM_CERTEZA, "", java.util.List.of(),
                "", "", 0, 0);
        Veredito comFonte = new Veredito(Veredito.Rotulo.NAO_TEM_CERTEZA, "",
                java.util.List.of(new Veredito.Fonte("t", "u")), "", "", 0, 0);
        Veredito incoerente = new Veredito(Veredito.Rotulo.INCOERENTE, "", java.util.List.of(),
                "", "", 0, 0);
        assertTrue(Prompts.deveInsistir(semFonte, true));
        assertFalse(Prompts.deveInsistir(semFonte, false));
        assertFalse(Prompts.deveInsistir(comFonte, true));
        assertFalse(Prompts.deveInsistir(incoerente, true));
        assertTrue(Prompts.checagemInsistindo("X").endsWith(Prompts.checagem("X")));
    }

    @Test
    public void modoDeNomeDesconhecidoViraManual() {
        assertEquals(Modo.MANUAL, Modo.deNome("qualquer"));
        assertEquals(Modo.AUTOMATICO, Modo.deNome("AUTOMATICO"));
        assertTrue(Modo.AUTOMATICO.precisaDeAcessibilidade());
        assertFalse(Modo.INTERVALO.precisaDeAcessibilidade());
    }
}
