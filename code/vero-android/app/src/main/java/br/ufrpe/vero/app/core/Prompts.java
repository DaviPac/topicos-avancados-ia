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

    /**
     * Segunda tentativa, quando o modelo respondeu "não tem certeza" sem buscar: o tec mostrou
     * que a busca é opcional para o modelo, e sem ela um post recente fica sem resposta.
     */
    public static String checagemInsistindo(String textoDoPost) {
        return "Antes de responder, faça pelo menos uma busca na internet sobre a afirmação "
                + "principal do post. " + checagem(textoDoPost);
    }

    /** Vale a segunda tentativa: havia busca, o modelo não buscou e ficou sem certeza. */
    public static boolean deveInsistir(Veredito v, boolean buscaLigada) {
        return buscaLigada && v.rotulo == Veredito.Rotulo.NAO_TEM_CERTEZA && v.fontes.isEmpty();
    }

    /** Para provedores sem busca na internet: o modelo julga só com o que sabe. */
    public static String checagemSemBusca(String textoDoPost) {
        return "Sem acesso à internet, com o que você sabe, diga se o post abaixo é: "
                + "confirmado, incoerente ou não tem certeza. Se for algo recente demais para "
                + "você saber, diga não tem certeza. Responda em uma linha: "
                + "\"veredito: <rótulo>\".\n\n" + textoDoPost;
    }

    /** As instruções da conversa, com a tela e o veredito no contexto. */
    public static String sistemaDaConversa(String textoDaTela, Veredito v) {
        StringBuilder sb = new StringBuilder("Você é o Vero, um companheiro de checagem de "
                + "fatos que mora no notch do celular. Fale em português, curto e simpático, "
                + "sem inventar fatos nem links. Se não souber, diga. Ajude a pessoa a entender "
                + "o post que estava na tela e o veredito da lupa.");
        if (textoDaTela != null && !textoDaTela.trim().isEmpty()) {
            sb.append("\n\n## texto da tela (lido por OCR, pode ter erros)\n")
                    .append(textoDaTela.trim());
        }
        if (v != null) {
            sb.append("\n\n## veredito da lupa\n").append(v.rotulo.texto)
                    .append("\n\n## resposta do modelo na checagem\n").append(v.respostaDoModelo);
            for (Veredito.Fonte f : v.fontes) {
                sb.append("\n- fonte: ").append(f.titulo).append(" (").append(f.link).append(")");
            }
        }
        return sb.toString();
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
