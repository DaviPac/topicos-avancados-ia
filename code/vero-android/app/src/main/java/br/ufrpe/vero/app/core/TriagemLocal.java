package br.ufrpe.vero.app.core;

/**
 * Triagem sem rede, por regras: usada quando a triagem por modelo pequeno está desligada ou
 * falha. Procura marcas de afirmação que costuma circular como boato.
 */
public final class TriagemLocal implements Triagem {

    private static final String[] MARCAS = {
            "urgente", "compartilhe", "repasse", "divulgue", "atencao", "alerta",
            "verdade", "mentira", "fake", "boato", "confirmado", "oficial",
            "governo", "presidente", "lula", "bolsonaro", "stf", "eleicao", "urna",
            "vacina", "cura", "cancer", "remedio", "morreu", "morte", "preso",
            "pix", "golpe", "bolsa familia", "inss", "aposentadoria", "imposto",
            "vai acabar", "proibido", "proibe", "aprovado", "lei", "decreto",
            "breaking", "president", "government", "will be", "banned",
    };

    private final int minimoDeLetras;

    public TriagemLocal(int minimoDeLetras) {
        this.minimoDeLetras = minimoDeLetras;
    }

    @Override
    public boolean deveChecar(String textoDaTela) {
        String t = LeitorDeVeredito.normalizar(textoDaTela);
        if (t.replaceAll("[^a-z]", "").length() < minimoDeLetras) return false;
        String comBordas = " " + t.replaceAll("[^a-z0-9$%]", " ").replaceAll("\\s+", " ") + " ";
        int pontos = 0;
        for (String m : MARCAS) {
            if (comBordas.contains(" " + m + " ")) pontos++;
        }
        if (t.matches(".*\\d+([.,]\\d+)? ?%.*")) pontos++;
        if (t.matches(".*r\\$ ?\\d.*")) pontos++;
        return pontos >= 2;
    }

    @Override
    public String nome() {
        return "regras locais";
    }
}
