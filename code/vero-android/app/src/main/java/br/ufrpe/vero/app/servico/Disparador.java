package br.ufrpe.vero.app.servico;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import br.ufrpe.vero.app.captura.TextoDaTela;
import br.ufrpe.vero.app.core.DetectorDeMudanca;
import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Modo;
import br.ufrpe.vero.app.core.Triagem;
import br.ufrpe.vero.app.core.TriagemLocal;

/** Decide quando checar, conforme o modo. O toque no Vero do notch vale em todos os modos. */
final class Disparador implements TextoDaTela.Ouvinte {

    private static final long PARADA_DE_ROLAGEM_MS = 2500;

    private final VeroServico servico;
    private final Config config;
    private final Checador checador;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService triagemExecutor = Executors.newSingleThreadExecutor();
    private final DetectorDeMudanca mudanca = new DetectorDeMudanca(0.85);
    private Modo modo = Modo.MANUAL;
    private Triagem triagem;
    private volatile boolean ativo = false;

    Disparador(VeroServico servico, Config config, Checador checador) {
        this.servico = servico;
        this.config = config;
        this.checador = checador;
    }

    void iniciar(Modo modo) {
        this.modo = modo;
        ativo = true;
        switch (config.triagem()) {
            case LAYA:
                triagem = LayaLocal.instalado(servico) ? LayaLocal.triagem(servico)
                        : new TriagemPorModelo(checador.provedores());
                break;
            case REGRAS:
                triagem = new TriagemLocal(60);
                break;
            default:
                triagem = new TriagemPorModelo(checador.provedores());
        }
        if (modo == Modo.INTERVALO || modo == Modo.INTERVALO_MUDANCA) {
            handler.postDelayed(tique, config.intervaloSegundos() * 1000L);
        }
        if (modo.precisaDeAcessibilidade()) TextoDaTela.ouvir(this);
    }

    void parar() {
        ativo = false;
        handler.removeCallbacksAndMessages(null);
        TextoDaTela.parar(this);
        triagemExecutor.shutdownNow();
    }

    /** Intervalo: a cada N segundos; no modo "mudança", só se o texto da tela mudou. */
    private final Runnable tique = new Runnable() {
        @Override
        public void run() {
            if (!ativo) return;
            if (modo == Modo.INTERVALO) {
                servico.checarAgora("intervalo", null);
            } else {
                String texto = TextoDaTela.textoAtual(Long.MAX_VALUE);
                if (texto == null) texto = "";
                // ocupado: não registra a tela, para ela ser checada no próximo tique
                if (!texto.isEmpty() && !checador.ocupado() && mudanca.mudou(texto)) {
                    servico.checarAgora("intervalo", texto);
                }
            }
            handler.postDelayed(this, config.intervaloSegundos() * 1000L);
        }
    };

    @Override
    public void telaNova(String pacote, String texto) {
        if (!ativo) return;
        if (modo == Modo.AUTOMATICO) avaliarAutomatico(texto);
    }

    @Override
    public void rolou() {
        if (!ativo || modo != Modo.ROLAGEM) return;
        handler.removeCallbacks(aposRolagem);
        handler.postDelayed(aposRolagem, PARADA_DE_ROLAGEM_MS);
    }

    /** Rolagem: o usuário parou de rolar; checa se a tela é nova. */
    private final Runnable aposRolagem = this::checarAposRolagem;

    private void checarAposRolagem() {
        if (!ativo) return;
        String texto = TextoDaTela.textoAtual(Long.MAX_VALUE);
        if (texto != null && !checador.ocupado() && mudanca.mudou(texto)) {
            servico.checarAgora("rolagem", texto);
        }
    }

    /** Automático: tela nova → triagem pelo modelo pequeno → print e busca. */
    private void avaliarAutomatico(String texto) {
        if (checador.ocupado() || !mudanca.mudou(texto)) return;
        triagemExecutor.execute(() -> {
            if (!ativo) return;
            Humor.publicar(Estado.PENSANDO, "com " + triagem.nome());
            if (!triagem.deveChecar(texto)) {
                Humor.publicar(Estado.OCIOSO, "nada que valha checar");
                return;
            }
            handler.post(() -> {
                if (ativo) servico.checarAgora("automatico", texto);
            });
        });
    }
}
