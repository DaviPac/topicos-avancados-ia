package br.ufrpe.vero.app.core;

/** Como a checagem é disparada. */
public enum Modo {

    INTERVALO("Intervalo",
            "A cada N segundos tira um print da tela, passa para tons de cinza, lê com o OCR "
                    + "e checa, como no tec."),
    INTERVALO_MUDANCA("Intervalo, só se a tela mudou",
            "Como o intervalo, mas usa a acessibilidade para ler o texto da tela: se for a "
                    + "mesma tela da última checagem, não checa de novo."),
    MANUAL("Manual",
            "Só checa quando você toca na lupa flutuante (ou no bloco das configurações "
                    + "rápidas)."),
    AUTOMATICO("Automático",
            "A acessibilidade lê o texto de cada tela nova; um modelo pequeno decide se há "
                    + "algo que valha checar, e só então tira o print e faz a busca."),
    ROLAGEM("Ao parar de rolar",
            "Extra: espera você parar de rolar o feed por alguns segundos e checa o que "
                    + "ficou na tela, se ela mudou.");

    public final String titulo;
    public final String descricao;

    Modo(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    /** Modos que precisam do serviço de acessibilidade ligado. */
    public boolean precisaDeAcessibilidade() {
        return this == INTERVALO_MUDANCA || this == AUTOMATICO || this == ROLAGEM;
    }

    public static Modo deNome(String nome) {
        for (Modo m : values()) {
            if (m.name().equals(nome)) return m;
        }
        return MANUAL;
    }
}
