package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** A casa do app: quatro abas (Início, Modos, Modelos, Histórico) e uma barra embaixo. */
public final class MainActivity extends Activity {

    /** Uma aba: monta a sua tela e se atualiza quando o app volta ao primeiro plano. */
    interface Pagina {
        View criar();

        default void atualizar() {
        }

        default void sair() {
        }
    }

    private static final String[][] ABAS = {
            {"◉", "Início"}, {"◎", "Modos"}, {"✦", "Modelos"}, {"☰", "Histórico"}};

    private FrameLayout conteudo;
    private LinearLayout barra;
    private Pagina atual;
    private int aba = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Componentes.janelaEscura(this);
        LinearLayout tela = Componentes.coluna(this);
        tela.setBackgroundColor(Tema.FUNDO);
        conteudo = new FrameLayout(this);
        tela.addView(conteudo, new LinearLayout.LayoutParams(-1, 0, 1));
        barra = new LinearLayout(this);
        barra.setPadding(dp(8), dp(6), dp(8), dp(10));
        barra.setBackgroundColor(Tema.CARTAO);
        for (int i = 0; i < ABAS.length; i++) barra.addView(botaoDaAba(i), new LinearLayout.LayoutParams(0, -2, 1));
        tela.addView(barra);
        setContentView(tela);
        Componentes.encaixar(tela);
        if (b != null) aba = b.getInt("aba", 0);
        mostrar(aba);
    }

    @Override
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        b.putInt("aba", aba);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (atual != null) atual.atualizar();
    }

    @Override
    protected void onDestroy() {
        if (atual != null) atual.sair();
        super.onDestroy();
    }

    void mostrar(int i) {
        if (atual != null) atual.sair();
        aba = i;
        switch (i) {
            case 1: atual = new PaginaModos(this); break;
            case 2: atual = new PaginaModelos(this); break;
            case 3: atual = new PaginaHistorico(this); break;
            default: atual = new PaginaInicio(this);
        }
        ScrollView rolagem = new ScrollView(this);
        rolagem.setFillViewport(true);
        View v = atual.criar();
        v.setPadding(dp(16), dp(16), dp(16), dp(24));
        rolagem.addView(v);
        conteudo.removeAllViews();
        conteudo.addView(rolagem);
        atual.atualizar();
        for (int j = 0; j < barra.getChildCount(); j++) {
            barra.getChildAt(j).setAlpha(j == i ? 1f : 0.45f);
        }
    }

    private View botaoDaAba(int i) {
        LinearLayout b = Componentes.coluna(this);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, dp(6), 0, dp(6));
        TextView icone = Componentes.titulo(this, ABAS[i][0], 18);
        icone.setGravity(Gravity.CENTER);
        TextView nome = Componentes.legenda(this, ABAS[i][1]);
        nome.setTextSize(11);
        nome.setGravity(Gravity.CENTER);
        b.addView(icone);
        b.addView(nome);
        b.setOnClickListener(v -> mostrar(i));
        return b;
    }

    int dp(int v) {
        return Componentes.dp(this, v);
    }
}
