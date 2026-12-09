package br.ufrpe.vero.app.servico;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;

import br.ufrpe.vero.app.captura.CapturaPorAcessibilidade;
import br.ufrpe.vero.app.captura.CapturaPorProjecao;
import br.ufrpe.vero.app.captura.Capturador;
import br.ufrpe.vero.app.captura.TextoDaTela;
import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.ui.ChatActivity;
import br.ufrpe.vero.app.ui.Ilha;
import br.ufrpe.vero.app.ui.ResultadoActivity;

/** O serviço em primeiro plano: segura o Vero no notch, a captura e o disparador do modo. */
public final class VeroServico extends Service implements Checador.Ouvinte {

    public static final String ACAO_INICIAR = "iniciar";
    public static final String ACAO_PARAR = "parar";
    public static final String ACAO_CHECAR = "checar";
    public static final String ACAO_CHECAR_TEXTO = "checar_texto";
    public static final String ACAO_PROJECAO = "projecao";
    public static final String EXTRA_CODIGO = "codigo";
    public static final String EXTRA_DADOS = "dados";
    public static final String EXTRA_TEXTO = "texto";

    private static volatile boolean rodando = false;

    private final Handler principal = new Handler(Looper.getMainLooper());
    private Config config;
    private Notificador notificador;
    private Checador checador;
    private Notch notch;
    private Disparador disparador;
    private final CapturaPorAcessibilidade porAcessibilidade = new CapturaPorAcessibilidade();
    private CapturaPorProjecao porProjecao;

    public static boolean rodando() {
        return rodando;
    }

    public static void enviar(Context c, String acao) {
        c.startForegroundService(new Intent(c, VeroServico.class).setAction(acao));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        config = new Config(this);
        notificador = new Notificador(this);
        checador = new Checador(this, config);
        notch = new Notch(this, new Ilha.Acoes() {
            public void checar() { checarAgora("manual", null); }
            public void conversar() { abrir(ChatActivity.class); }
            public void detalhes() { abrir(ResultadoActivity.class); }
        });
        porProjecao = new CapturaPorProjecao(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String acao = intent == null ? ACAO_INICIAR : String.valueOf(intent.getAction());
        if (ACAO_PARAR.equals(acao)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        boolean comProjecao = ACAO_PROJECAO.equals(acao);
        entrarEmPrimeiroPlano(comProjecao);
        if (comProjecao) {
            porProjecao.iniciar(intent.getIntExtra(EXTRA_CODIGO, 0),
                    intent.getParcelableExtra(EXTRA_DADOS));
        }
        if (!rodando || ACAO_INICIAR.equals(acao)) ligar();
        if (ACAO_CHECAR.equals(acao)) checarAgora("manual", null);
        if (ACAO_CHECAR_TEXTO.equals(acao)) {
            checador.checar(null, intent.getStringExtra(EXTRA_TEXTO), "compartilhado", this);
        }
        return START_STICKY;
    }

    private void entrarEmPrimeiroPlano(boolean comProjecao) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            int tipo = ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE;
            if (comProjecao || porProjecao.disponivel()) {
                tipo |= ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION;
            }
            startForeground(Notificador.ID_SERVICO, notificador.doServico(config.modo().titulo), tipo);
        } else {
            startForeground(Notificador.ID_SERVICO, notificador.doServico(config.modo().titulo));
        }
    }

    private void ligar() {
        rodando = true;
        if (disparador != null) disparador.parar();
        notch.mostrar();
        Humor.publicar(Estado.OCIOSO, config.modo().titulo);
        disparador = new Disparador(this, config, checador);
        disparador.iniciar(config.modo());
    }

    /** Esconde o Vero do notch, tira o print e manda para o checador. */
    void checarAgora(String origem, String textoExtra) {
        if (checador.ocupado()) return;
        // nunca checa as telas do próprio Vero (era daí que vinha "confirmado" sobre a interface)
        if (getPackageName().equals(TextoDaTela.primeiroPlano())) {
            if ("manual".equals(origem)) avisar("Abra o post que você quer checar e toque no Vero de novo.");
            return;
        }
        final String extra = textoExtra != null ? textoExtra : TextoDaTela.textoAtual(15_000);
        Capturador cap = porAcessibilidade.disponivel() ? porAcessibilidade
                : porProjecao.disponivel() ? porProjecao : null;
        if (cap == null) {
            if (extra != null) checador.checar(null, extra, origem, this);
            else avisar("Sem como tirar print: ligue a acessibilidade do Vero ou autorize a gravação de tela.");
            return;
        }
        notch.fechar();
        notch.ficarInvisivel(true);
        // espera o Android desenhar a tela sem o Vero antes do print
        principal.postDelayed(() -> cap.capturar((print, erro) -> principal.post(() -> {
            notch.ficarInvisivel(false);
            if (print == null) {
                if (!"intervalo".equals(origem)) avisar("Print falhou: " + erro);
                return;
            }
            checador.checar(print, extra, origem, this);
        })), 300);
    }

    @Override
    public void comecou(String origem) {
        // o Checador publica o estado no Humor; o notch escuta de lá
    }

    @Override
    public void terminou(Veredito v, String origem) {
        if (v != null) notificador.doVeredito(v);
        else if ("manual".equals(origem) || "compartilhado".equals(origem)) {
            avisar("Pouco texto na tela para checar.");
        }
    }

    private void abrir(Class<?> tela) {
        startActivity(new Intent(this, tela).putExtra(ResultadoActivity.EXTRA_INDICE, 0)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void avisar(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroy() {
        rodando = false;
        if (disparador != null) disparador.parar();
        notch.esconder();
        Humor.publicar(Estado.DORMINDO, "");
        porProjecao.parar();
        checador.fechar();
        LayaLocal.fechar();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
