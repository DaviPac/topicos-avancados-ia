package br.ufrpe.vero.app.servico;

import br.ufrpe.vero.app.core.Triagem;
import br.ufrpe.vero.app.core.TriagemLocal;

/**
 * Triagem do modo automático por um modelo pequeno (por padrão o gemini-3.5-flash-lite, que
 * responde SIM/NAO em ~1 s). Sem rede ou com erro, cai para as regras locais.
 */
public final class TriagemPorModelo implements Triagem {

    private final ClienteGemini gemini;
    private final TriagemLocal reserva = new TriagemLocal(60);

    public TriagemPorModelo(ClienteGemini gemini) {
        this.gemini = gemini;
    }

    @Override
    public boolean deveChecar(String textoDaTela) {
        if (textoDaTela.replaceAll("\\s", "").length() < 40) return false;
        try {
            return gemini.triagem(textoDaTela);
        } catch (Exception e) {
            return reserva.deveChecar(textoDaTela);
        }
    }

    @Override
    public String nome() {
        return "modelo pequeno";
    }
}
