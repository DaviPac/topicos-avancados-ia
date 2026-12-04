package br.ufrpe.vero.app.ui;

import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.servico.Config;
import br.ufrpe.vero.app.servico.Historico;
import br.ufrpe.vero.app.servico.Humor;
import br.ufrpe.vero.app.servico.Provedores;
import br.ufrpe.vero.app.servico.VeroServico;

/** Início: o Vero grande, ligar/desligar, atalhos, o que falta autorizar e o último veredito. */
final class PaginaInicio implements MainActivity.Pagina, Humor.Ouvinte {

    private final MainActivity a;
    private RostoView rosto;
    private TextView estado, detalhe, resumo;
    private TextView ligar;
    private LinearLayout autorizacoes, ultimo;

    PaginaInicio(MainActivity a) {
        this.a = a;
    }

    @Override
    public View criar() {
        LinearLayout tela = Componentes.coluna(a);
        LinearLayout heroi = Componentes.cartao(a);
        heroi.setGravity(Gravity.CENTER_HORIZONTAL);
        heroi.setBackground(Tema.fundo(android.graphics.Color.BLACK, a.dp(28)));
        rosto = new RostoView(a);
        heroi.addView(rosto, new LinearLayout.LayoutParams(a.dp(170), a.dp(90)));
        estado = Componentes.titulo(a, "", 24);
        estado.setGravity(Gravity.CENTER);
        heroi.addView(estado);
        detalhe = Componentes.legenda(a, "");
        detalhe.setGravity(Gravity.CENTER);
        heroi.addView(detalhe);
        heroi.addView(Componentes.espaco(a, 14));
        resumo = Componentes.legenda(a, "");
        resumo.setGravity(Gravity.CENTER);
        heroi.addView(resumo);
        heroi.addView(Componentes.espaco(a, 14));
        ligar = Componentes.botaoPrincipal(a, "", v -> alternar());
        heroi.addView(ligar, new LinearLayout.LayoutParams(-1, -2));
        tela.addView(heroi);

        LinearLayout atalhos = new LinearLayout(a);
        atalhos.addView(Componentes.botao(a, "Checar agora", v ->
                VeroServico.enviar(a, VeroServico.ACAO_CHECAR)), new LinearLayout.LayoutParams(0, -2, 1));
        atalhos.addView(Componentes.espaco(a, 1), new LinearLayout.LayoutParams(a.dp(10), 1));
        atalhos.addView(Componentes.botao(a, "Conversar", v ->
                a.startActivity(new Intent(a, ChatActivity.class))), new LinearLayout.LayoutParams(0, -2, 1));
        tela.addView(atalhos, Componentes.margens(a, 0, 12, 0, 0));

        autorizacoes = Componentes.coluna(a);
        tela.addView(autorizacoes);
        ultimo = Componentes.coluna(a);
        tela.addView(ultimo);
        Humor.ouvir(this);
        return tela;
    }

    @Override
    public void atualizar() {
        boolean rodando = VeroServico.rodando();
        ligar.setText(rodando ? "Pôr o Vero para dormir" : "Acordar o Vero");
        Config c = new Config(a);
        resumo.setText("modo " + c.modo().titulo.toLowerCase(java.util.Locale.ROOT) + " · "
                + new Provedores(a).ativo().nome);
        Permissoes.montar(a, autorizacoes);
        ultimo.removeAllViews();
        Veredito v = new Historico(a).item(0);
        if (v != null) {
            ultimo.addView(Componentes.secao(a, "Último veredito"));
            ultimo.addView(PaginaHistorico.cartaoDoVeredito(a, v, 0));
        }
    }

    private void alternar() {
        if (VeroServico.rodando()) {
            a.startService(new Intent(a, VeroServico.class).setAction(VeroServico.ACAO_PARAR));
        } else {
            if (!new Provedores(a).ativo().pronto()) {
                Toast.makeText(a, "Configure um modelo na aba Modelos.", Toast.LENGTH_LONG).show();
                return;
            }
            VeroServico.enviar(a, VeroServico.ACAO_INICIAR);
        }
        ligar.postDelayed(this::atualizar, 400);
    }

    @Override
    public void mudou(Estado e, String d) {
        rosto.setEstado(e);
        estado.setText(e.rotulo);
        estado.setTextColor(Tema.corDoEstado(e));
        detalhe.setText(d == null || d.isEmpty() ? e.descricao : d);
    }

    @Override
    public void sair() {
        Humor.parar(this);
    }
}
