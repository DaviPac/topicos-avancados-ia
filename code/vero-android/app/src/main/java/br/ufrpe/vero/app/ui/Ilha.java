package br.ufrpe.vero.app.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Veredito;

/**
 * O conteúdo do Vero no notch. Fechada, é uma pílula preta em volta da câmera, com o
 * rostinho de um lado e o estado do outro: some no preto da barra. Aberta, vira um cartão
 * com o rosto grande, o que ele está fazendo, o último veredito e os botões.
 */
public final class Ilha extends FrameLayout {

    public interface Acoes {
        void checar();

        void conversar();

        void detalhes();
    }

    private final LinearLayout fechada, aberta;
    private final RostoView rostoPequeno, rostoGrande;
    private final TextView estadoCurto, titulo, detalhe, ultimo;
    private final View ponto;

    public Ilha(Context c, int larguraDaCamera, Acoes acoes) {
        super(c);
        setBackground(Tema.fundo(Color.BLACK, dp(22)));
        fechada = new LinearLayout(c);
        fechada.setGravity(Gravity.CENTER_VERTICAL);
        fechada.setPadding(dp(12), 0, dp(10), 0);
        ponto = new View(c);
        fechada.addView(ponto, new LinearLayout.LayoutParams(dp(7), dp(7)));
        estadoCurto = texto(c, 11, Tema.TEXTO);
        estadoCurto.setPadding(dp(6), 0, 0, 0);
        fechada.addView(estadoCurto, new LinearLayout.LayoutParams(0, -2, 1));
        fechada.addView(new View(c), new LinearLayout.LayoutParams(larguraDaCamera, 1));
        rostoPequeno = new RostoView(c);
        fechada.addView(rostoPequeno, new LinearLayout.LayoutParams(0, dp(24), 1));
        addView(fechada, new LayoutParams(-1, -1));

        aberta = new LinearLayout(c);
        aberta.setOrientation(LinearLayout.VERTICAL);
        aberta.setGravity(Gravity.CENTER_HORIZONTAL);
        aberta.setPadding(dp(18), dp(30), dp(18), dp(16));
        rostoGrande = new RostoView(c);
        aberta.addView(rostoGrande, new LinearLayout.LayoutParams(dp(120), dp(56)));
        titulo = texto(c, 18, Tema.TEXTO);
        titulo.setTypeface(Typeface.DEFAULT_BOLD);
        aberta.addView(titulo);
        detalhe = texto(c, 13, Tema.TEXTO_FRACO);
        aberta.addView(detalhe);
        ultimo = texto(c, 13, Tema.TEXTO);
        ultimo.setPadding(dp(4), dp(10), dp(4), dp(10));
        ultimo.setMaxLines(4);
        aberta.addView(ultimo);
        LinearLayout botoes = new LinearLayout(c);
        botoes.addView(botao(c, "Checar", acoes::checar), pesos());
        botoes.addView(botao(c, "Conversar", acoes::conversar), pesos());
        botoes.addView(botao(c, "Detalhes", acoes::detalhes), pesos());
        aberta.addView(botoes, new LinearLayout.LayoutParams(-1, -2));
        aberta.setVisibility(GONE);
        addView(aberta, new LayoutParams(-1, -1));
    }

    public void setAberta(boolean a) {
        fechada.setVisibility(a ? GONE : VISIBLE);
        aberta.setVisibility(a ? VISIBLE : GONE);
    }

    public void mostrar(Estado e, String d, Veredito v) {
        rostoPequeno.setEstado(e);
        rostoGrande.setEstado(e);
        ponto.setBackground(Tema.fundo(Tema.corDoEstado(e), dp(4)));
        estadoCurto.setText(e.rotulo);
        titulo.setText(e.rotulo);
        titulo.setTextColor(Tema.corDoEstado(e));
        detalhe.setText(d == null || d.isEmpty() ? e.descricao : d);
        if (v == null) {
            ultimo.setText("Toque em Checar com um post na tela.");
        } else {
            String fonte = v.fontes.isEmpty() ? "sem fonte" : v.fontes.get(0).titulo;
            ultimo.setText("Último: " + v.rotulo.texto + " · " + fonte + "\n“"
                    + resumo(v.textoLido) + "”");
        }
    }

    private static String resumo(String s) {
        String t = s == null ? "" : s.replaceAll("\\s+", " ").trim();
        return t.length() > 110 ? t.substring(0, 110) + "…" : t;
    }

    private TextView texto(Context c, int sp, int cor) {
        TextView t = new TextView(c);
        t.setTextSize(sp);
        t.setTextColor(cor);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setSingleLine(sp <= 11);
        return t;
    }

    private TextView botao(Context c, String rotulo, Runnable acao) {
        TextView b = texto(c, 13, Tema.TEXTO);
        b.setText(rotulo);
        b.setPadding(0, dp(10), 0, dp(10));
        b.setBackground(Tema.fundo(Tema.CARTAO_ALTO, dp(14)));
        b.setOnClickListener(v -> acao.run());
        return b;
    }

    private LinearLayout.LayoutParams pesos() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(dp(4), 0, dp(4), 0);
        return p;
    }

    int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
