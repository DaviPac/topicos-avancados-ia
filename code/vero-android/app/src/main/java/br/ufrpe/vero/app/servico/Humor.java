package br.ufrpe.vero.app.servico;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.CopyOnWriteArrayList;

import br.ufrpe.vero.app.core.Estado;

/**
 * O barramento do estado do Vero: quem trabalha (checador, triagem, conversa) publica, e o
 * rostinho do notch e a tela do app escutam. Os ouvintes são chamados na thread principal.
 */
public final class Humor {

    public interface Ouvinte {
        void mudou(Estado estado, String detalhe);
    }

    private static final long DURACAO_DO_VEREDITO_MS = 9000;
    private static final Handler principal = new Handler(Looper.getMainLooper());
    private static final CopyOnWriteArrayList<Ouvinte> ouvintes = new CopyOnWriteArrayList<>();
    private static volatile Estado atual = Estado.DORMINDO;
    private static volatile String detalhe = "";
    private static final Runnable voltarAoOcioso = () -> publicar(Estado.OCIOSO, "");

    private Humor() {
    }

    public static Estado atual() {
        return atual;
    }

    public static String detalhe() {
        return detalhe;
    }

    public static void ouvir(Ouvinte o) {
        ouvintes.addIfAbsent(o);
        principal.post(() -> o.mudou(atual, detalhe));
    }

    public static void parar(Ouvinte o) {
        ouvintes.remove(o);
    }

    public static void publicar(Estado e, String d) {
        principal.post(() -> {
            atual = e;
            detalhe = d == null ? "" : d;
            principal.removeCallbacks(voltarAoOcioso);
            if (e.passageiro()) principal.postDelayed(voltarAoOcioso, DURACAO_DO_VEREDITO_MS);
            for (Ouvinte o : ouvintes) o.mudou(e, detalhe);
        });
    }
}
