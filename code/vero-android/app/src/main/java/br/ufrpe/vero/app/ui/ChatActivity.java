package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import br.ufrpe.vero.app.captura.TextoDaTela;
import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.core.provedor.Adaptador;
import br.ufrpe.vero.app.core.provedor.Mensagem;
import br.ufrpe.vero.app.servico.Conversa;
import br.ufrpe.vero.app.servico.Historico;
import br.ufrpe.vero.app.servico.Humor;

/**
 * Conversar com o Vero sobre o que estava na tela. O contexto (texto da tela e veredito) vai
 * junto de cada pergunta; dá para trocar pelo último veredito ou pela tela de antes.
 */
public final class ChatActivity extends Activity implements Humor.Ouvinte {

    public static final String EXTRA_INDICE = ResultadoActivity.EXTRA_INDICE;

    private final ExecutorService rede = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());
    private Conversa conversa;
    private RostoView rosto;
    private TextView estado, contexto;
    private LinearLayout falas, sugestoes;
    private ScrollView rolagem;
    private EditText entrada;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Componentes.janelaEscura(this);
        conversa = new Conversa(this);
        if (getIntent().hasExtra(EXTRA_INDICE)) {
            Veredito v = new Historico(this).item(getIntent().getIntExtra(EXTRA_INDICE, 0));
            if (v != null && !mesmoContexto(v)) conversa.carregar(v.textoLido, v);
        }
        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setBackgroundColor(Tema.FUNDO);
        LinearLayout topo = new LinearLayout(this);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        topo.setPadding(dp(16), dp(12), dp(16), dp(8));
        rosto = new RostoView(this);
        topo.addView(rosto, new LinearLayout.LayoutParams(dp(64), dp(40)));
        LinearLayout nomes = new LinearLayout(this);
        nomes.setOrientation(LinearLayout.VERTICAL);
        nomes.setPadding(dp(12), 0, 0, 0);
        nomes.addView(Componentes.titulo(this, "Vero", 20));
        estado = Componentes.legenda(this, "");
        nomes.addView(estado);
        topo.addView(nomes);
        tela.addView(topo);
        contexto = Componentes.legenda(this, "");
        contexto.setPadding(dp(14), dp(10), dp(14), dp(10));
        contexto.setBackground(Tema.fundo(Tema.CARTAO, dp(14)));
        contexto.setMaxLines(3);
        tela.addView(contexto, Componentes.margens(this, 16, 0, 16, 8));
        LinearLayout trocas = new LinearLayout(this);
        trocas.addView(Componentes.pilula(this, "Último veredito", v -> usarUltimo()));
        trocas.addView(Componentes.pilula(this, "Tela de antes", v -> usarTelaDeAntes()));
        trocas.addView(Componentes.pilula(this, "Nova conversa", v -> { conversa.limpar(); redesenhar(); }));
        tela.addView(trocas, Componentes.margens(this, 12, 0, 12, 4));
        falas = new LinearLayout(this);
        falas.setOrientation(LinearLayout.VERTICAL);
        falas.setPadding(dp(12), dp(8), dp(12), dp(8));
        rolagem = new ScrollView(this);
        rolagem.addView(falas);
        tela.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));
        sugestoes = new LinearLayout(this);
        HorizontalScrollView rolarSugestoes = new HorizontalScrollView(this);
        rolarSugestoes.setHorizontalScrollBarEnabled(false);
        rolarSugestoes.addView(sugestoes);
        tela.addView(rolarSugestoes, Componentes.margens(this, 12, 0, 12, 4));
        tela.addView(barraDeEnvio());
        setContentView(tela);
        Componentes.encaixar(tela);
        redesenhar();
    }

    private LinearLayout barraDeEnvio() {
        LinearLayout barra = new LinearLayout(this);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setPadding(dp(12), dp(6), dp(12), dp(14));
        entrada = Componentes.campo(this, "Pergunte ao Vero…");
        entrada.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        entrada.setMinLines(1);
        entrada.setMaxLines(4);
        entrada.setFocusable(true);
        entrada.setFocusableInTouchMode(true);
        barra.addView(entrada, new LinearLayout.LayoutParams(0, -2, 1));
        TextView enviar = Componentes.botaoPrincipal(this, "↑", v -> enviar(entrada.getText().toString()));
        // largura do próprio botão: com MATCH_PARENT (o "margens") ele tomava a barra inteira e
        // o campo de texto, que tem largura 0 e peso 1, sumia
        enviar.setPadding(0, 0, 0, 0);
        enviar.setTextSize(20);
        LinearLayout.LayoutParams lpEnviar = new LinearLayout.LayoutParams(dp(52), dp(52));
        lpEnviar.setMargins(dp(8), 0, 0, 0);
        barra.addView(enviar, lpEnviar);
        return barra;
    }

    private void enviar(String pergunta) {
        String p = pergunta.trim();
        if (p.isEmpty() || Humor.atual() == Estado.CONVERSANDO) return;
        entrada.setText("");
        falas.addView(Componentes.balao(this, p, true));
        TextView pensando = Componentes.balao(this, "…", false);
        falas.addView(pensando);
        rolarParaOFim();
        Humor.publicar(Estado.CONVERSANDO, "");
        rede.execute(() -> {
            String erro = null;
            try {
                conversa.falar(p);
            } catch (Exception e) {
                erro = e.getMessage();
            }
            String fim = erro;
            principal.post(() -> {
                Humor.publicar(fim == null ? Estado.OCIOSO : Estado.ERRO, fim == null ? "" : fim);
                redesenhar();
                if (fim != null) falas.addView(Componentes.balao(this, "Não consegui responder: " + fim, false));
            });
        });
    }

    private void redesenhar() {
        Veredito v = conversa.veredito();
        String tela = conversa.textoDaTela().replaceAll("\\s+", " ").trim();
        contexto.setText(v == null && tela.isEmpty() ? "Sem contexto: pergunte o que quiser."
                : "Contexto: " + (v == null ? "" : v.rotulo.texto + " · ") + "“"
                + (tela.length() > 140 ? tela.substring(0, 140) + "…" : tela) + "”");
        falas.removeAllViews();
        for (Mensagem m : conversa.falas()) {
            falas.addView(Componentes.balao(this, m.texto, m.papel == Mensagem.Papel.USUARIO));
        }
        sugestoes.removeAllViews();
        for (String s : Conversa.sugestoes(v)) {
            sugestoes.addView(Componentes.pilula(this, s, x -> enviar(s)));
        }
        rolarParaOFim();
    }

    private void usarUltimo() {
        Veredito v = new Historico(this).item(0);
        conversa.carregar(v == null ? "" : v.textoLido, v);
        redesenhar();
    }

    private void usarTelaDeAntes() {
        conversa.carregar(TextoDaTela.ultimoTexto(), null);
        redesenhar();
    }

    private boolean mesmoContexto(Veredito v) {
        Veredito atual = conversa.veredito();
        return atual != null && atual.quando == v.quando;
    }

    private void rolarParaOFim() {
        rolagem.post(() -> rolagem.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    public void mudou(Estado e, String d) {
        rosto.setEstado(e);
        estado.setText(e == Estado.CONVERSANDO ? "pensando na resposta…" : e.rotulo);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Humor.ouvir(this);
    }

    @Override
    protected void onStop() {
        Humor.parar(this);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        rede.shutdown();
        super.onDestroy();
    }

    private int dp(int v) {
        return Componentes.dp(this, v);
    }
}
