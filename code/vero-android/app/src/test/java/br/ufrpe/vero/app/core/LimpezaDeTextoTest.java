package br.ufrpe.vero.app.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/** As linhas vêm do OCR real dos prints do tec (va2/tec.md, § 3). */
public class LimpezaDeTextoTest {

    @Test
    public void tiraOLixoDaInterfaceEMantemOPost() {
        String ocr = "18:04 4 BG + DN BS al NI%D\n"
                + "Seguir — Posts (X)\n"
                + "O Cristianismo é uma religião que remete a uma desordem moral.\n"
                + "Resposta certa à questão 52 do ENEM 2026!\n"
                + "É desanimador ser professora neste país!\n"
                + "[ER CAL NESSE TO ESA A o\n"
                + "=6, Vo) 4 E\n";
        LimpezaDeTexto.Resultado r = LimpezaDeTexto.limpar(LimpezaDeTexto.linhas(ocr), null);
        assertTrue(r.texto, r.texto.contains("O Cristianismo é uma religião"));
        assertTrue(r.texto.contains("questão 52 do ENEM 2026"));
        assertTrue(r.texto.contains("desanimador ser professora"));
        assertFalse(r.texto, r.texto.contains("NI%D"));
        assertFalse(r.texto.contains("=6, Vo)"));
        // "[ER CAL NESSE TO ESA A o" parece feito de palavras: as regras deixam passar, e só o
        // modelo local (Laya) pode tirar essa linha
    }

    @Test
    public void regrasLinhaALinha() {
        assertTrue(LimpezaDeTexto.pareceTexto("EIFFEL TOWER NO MORE!"));
        assertTrue(LimpezaDeTexto.pareceTexto("Visibilidade limitada: este post pode violar as regras"));
        assertTrue(LimpezaDeTexto.pareceTexto("Seguir"));
        assertFalse(LimpezaDeTexto.pareceTexto("18:30 PB 4IM + DX Ra 6% €"));
        assertFalse(LimpezaDeTexto.pareceTexto("104"));
        assertFalse(LimpezaDeTexto.pareceTexto("@ © ® ~~ ||"));
    }

    @Test
    public void confiancaBaixaDoOcrTiraALinha() {
        LimpezaDeTexto.Resultado r = LimpezaDeTexto.limpar(List.of(
                new LimpezaDeTexto.Linha("Lula defende ajuste fiscal", 91),
                new LimpezaDeTexto.Linha("Ibovespa dispara hoje", 20)), null);
        assertEquals("Lula defende ajuste fiscal", r.texto);
        assertEquals(List.of("Ibovespa dispara hoje"), r.removidas);
    }

    @Test
    public void modeloLocalDecideDepoisDasRegras() {
        LimpezaDeTexto.Resultado r = LimpezaDeTexto.limpar(LimpezaDeTexto.linhas(
                "Faz o L bando de\nCurtir Comentar Compartilhar\nvai acabar o Bolsa Família"),
                linha -> !linha.startsWith("Curtir"));
        assertEquals("Faz o L bando de\nvai acabar o Bolsa Família", r.texto);
    }

    @Test
    public void modeloQueFalhaNaoDerrubaALimpeza() {
        LimpezaDeTexto.Resultado r = LimpezaDeTexto.limpar(LimpezaDeTexto.linhas("texto normal aqui"),
                linha -> { throw new IllegalStateException("sem GPU"); });
        assertEquals("texto normal aqui", r.texto);
    }

    /**
     * Bug achado no print do ENEM: o Tesseract quebra "questão 52 do ENEM 2026!" em duas linhas,
     * e a limpeza tirava "2026!" (sem letras), mudando o que o post diz.
     */
    @Test
    public void numeroBemLidoNumaLinhaSoFica() {
        LimpezaDeTexto.Resultado r = LimpezaDeTexto.limpar(List.of(
                new LimpezaDeTexto.Linha("questão 52 do ENEM", 96),
                new LimpezaDeTexto.Linha("2026!", 96),
                new LimpezaDeTexto.Linha("R$ 5,51", 92),
                new LimpezaDeTexto.Linha("104", 40)), null);
        assertEquals("questão 52 do ENEM\n2026!\nR$ 5,51", r.texto);
    }

    @Test
    public void linhaRepetidaEntraUmaVez() {
        LimpezaDeTexto.Resultado r = LimpezaDeTexto.limpar(
                LimpezaDeTexto.linhas("Torre Eiffel será demolida\nTorre Eiffel será demolida"), null);
        assertEquals("Torre Eiffel será demolida", r.texto);
    }
}
