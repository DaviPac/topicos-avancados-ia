package br.ufrpe.vero.app.core;

/** Os pedidos feitos aos modelos. O da checagem é o mesmo do tec (code/vero/exemplo.py). */
public final class Prompts {

    private Prompts() {
    }

    public static String checagem(String textoDoPost) {
        return "Busque na internet e diga se o post abaixo é: confirmado, incoerente "
                + "ou não tem certeza. Responda em uma linha: \"veredito: <rótulo>\".\n\n"
                + textoDoPost;
    }

    public static String triagem(String textoDaTela) {
        return "Você faz a triagem de um verificador de fatos. Leia o texto de uma tela de "
                + "celular abaixo e responda só SIM ou NAO: há nele uma afirmação factual "
                + "(notícia, dado, promessa, acusação, saúde, política, golpe) que valha "
                + "checar se é falsa? Conversas pessoais, menus e propaganda comum são NAO.\n\n"
                + textoDaTela;
    }

    /** Lê a resposta da triagem: só "sim" no começo conta como sim. */
    public static boolean triagemDisseSim(String resposta) {
        String r = LeitorDeVeredito.normalizar(resposta).trim();
        return r.startsWith("sim");
    }
}
