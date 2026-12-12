package br.ufrpe.vero.app.core;

/** O que o Vero está fazendo agora; o rostinho no notch reflete isso. */
public enum Estado {
    DORMINDO("dormindo", "serviço desligado"),
    OCIOSO("de olho", "esperando"),
    LENDO("lendo a tela", "tirando o print e lendo o texto"),
    PENSANDO("vale checar?", "decidindo se vale a pena analisar"),
    ANALISANDO("analisando", "buscando e comparando"),
    CONFIRMADO("confirmado", "o post bate com as fontes"),
    INCOERENTE("incoerente", "o post não bate com as fontes"),
    NAO_TEM_CERTEZA("não tem certeza", "não deu para confirmar nem desmentir"),
    ERRO("ops", "algo deu errado"),
    CONVERSANDO("conversando", "respondendo você");

    public final String rotulo;
    public final String descricao;

    Estado(String rotulo, String descricao) {
        this.rotulo = rotulo;
        this.descricao = descricao;
    }

    public static Estado deVeredito(Veredito v) {
        if (v == null) return OCIOSO;
        switch (v.rotulo) {
            case CONFIRMADO: return CONFIRMADO;
            case INCOERENTE: return INCOERENTE;
            case NAO_TEM_CERTEZA: return NAO_TEM_CERTEZA;
            default: return ERRO;
        }
    }

    /** Estados que mostram um resultado e voltam sozinhos para "de olho" depois de um tempo. */
    public boolean passageiro() {
        return this == CONFIRMADO || this == INCOERENTE || this == NAO_TEM_CERTEZA || this == ERRO;
    }

    /** Estados de trabalho, em que o rosto se mexe mais. */
    public boolean ocupado() {
        return this == LENDO || this == PENSANDO || this == ANALISANDO || this == CONVERSANDO;
    }
}
