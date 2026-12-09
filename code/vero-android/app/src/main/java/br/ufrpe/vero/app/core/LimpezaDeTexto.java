package br.ufrpe.vero.app.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Limpa o texto do OCR antes de mandar à checagem, linha por linha. O texto principal de um
 * post costuma vir bem lido; o que sai torto são a barra de status, ícones e botões
 * ("18:04 4 BG + DN BS al NI%D"). Três filtros, nesta ordem:
 * 1. a confiança que o próprio Tesseract deu à linha;
 * 2. regras: pouca letra, muito símbolo, "palavras" curtas demais;
 * 3. opcional, um modelo local (o Laya) que diz se a linha é texto de verdade.
 * O filtro só tira linhas; nunca reescreve uma palavra, para não mudar o que o post diz.
 */
public final class LimpezaDeTexto {

    /** Uma linha lida e a confiança (0 a 100) que o OCR deu a ela; -1 se não houver. */
    public static final class Linha {
        public final String texto;
        public final float confianca;

        public Linha(String texto, float confianca) {
            this.texto = texto;
            this.confianca = confianca;
        }
    }

    /** O filtro do modelo local: true para manter a linha. */
    public interface Modelo {
        boolean manter(String linha) throws Exception;
    }

    public static final class Resultado {
        public final String texto;
        public final List<String> removidas;

        Resultado(String texto, List<String> removidas) {
            this.texto = texto;
            this.removidas = removidas;
        }
    }

    public static final float CONFIANCA_MINIMA = 45f;

    private LimpezaDeTexto() {
    }

    public static Resultado limpar(List<Linha> linhas, Modelo modelo) {
        return limpar(linhas, modelo, true);
    }

    /** @param regras false desliga a confiança e as regras (fica só o modelo, se houver). */
    public static Resultado limpar(List<Linha> linhas, Modelo modelo, boolean regras) {
        StringBuilder fica = new StringBuilder();
        List<String> sai = new ArrayList<>();
        String anterior = "";
        for (Linha l : linhas) {
            String t = l.texto == null ? "" : l.texto.trim().replaceAll("\\s+", " ");
            if (t.isEmpty() || t.equals(anterior)) continue;
            boolean confiavel = l.confianca < 0 || l.confianca >= CONFIANCA_MINIMA;
            // o OCR quebra o post em linhas curtas: "questão 52 do ENEM" / "2026!". Uma linha só
            // de número, bem lida, é continuação do texto (um ano, um valor) e não pode sumir
            boolean numeroBemLido = soNumero(t) && (l.confianca < 0 || l.confianca >= 80);
            boolean manter = !regras || confiavel && (pareceTexto(t) || numeroBemLido);
            if (manter && modelo != null) {
                try {
                    manter = modelo.manter(t);
                } catch (Exception e) {
                    // modelo falhou nesta linha: fica a decisão das regras
                }
            }
            if (manter) fica.append(t).append('\n');
            else sai.add(t);
            anterior = t;
        }
        return new Resultado(fica.toString().trim(), sai);
    }

    static boolean soNumero(String linha) {
        return linha.matches("(R\\$|US\\$|\\$|€)? ?[\\d.,:/%!?()\\-]{1,12}") && linha.matches(".*\\d.*");
    }

    /** Separa um texto corrido em linhas sem confiança (para textos que não vieram do OCR). */
    public static List<Linha> linhas(String texto) {
        List<Linha> l = new ArrayList<>();
        for (String s : (texto == null ? "" : texto).split("\n")) l.add(new Linha(s, -1));
        return l;
    }

    /** Palavras curtas comuns em português e inglês, que contam como palavra de verdade. */
    private static final java.util.Set<String> CURTAS = new java.util.HashSet<>(java.util.Arrays.asList(
            "a", "o", "e", "é", "à", "as", "os", "ao", "de", "da", "do", "em", "no", "na", "um",
            "se", "eu", "tu", "me", "te", "já", "só", "há", "lá", "ou", "nem", "mas", "por",
            "an", "of", "to", "in", "is", "it", "on", "be", "by", "or", "at", "as", "we", "he",
            "i", "my", "no", "so", "up", "us"));

    /**
     * As regras: pelo menos uma palavra de 3+ letras e metade dos pedaços com cara de palavra
     * (3+ letras quase sem símbolo, ou uma palavra curta comum). Lixo de OCR como
     * "BG + DN BS al NI%D" é feito de siglas curtas e símbolos e não passa; linhas de lixo que
     * parecem palavras ("[ER CAL NESSE") passam, e só o modelo local as pega.
     */
    static boolean pareceTexto(String linha) {
        int pedacos = 0, plausiveis = 0, longas = 0;
        for (String p : linha.split(" ")) {
            String so = p.replaceAll("[^\\p{L}]", "");
            if (so.isEmpty()) continue;
            pedacos++;
            String semPontuacao = p.replaceAll("^[\\p{P}]+|[\\p{P}]+$", "");
            boolean limpa = !semPontuacao.isEmpty() && (double) so.length() / semPontuacao.length() >= 0.8;
            if (so.length() >= 3 && limpa) {
                plausiveis++;
                longas++;
            } else if (CURTAS.contains(so.toLowerCase(java.util.Locale.ROOT))) {
                plausiveis++;
            }
        }
        return longas >= 1 && plausiveis * 2 >= pedacos;
    }
}
