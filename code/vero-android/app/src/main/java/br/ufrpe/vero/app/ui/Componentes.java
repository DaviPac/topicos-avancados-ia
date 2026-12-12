package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** As peças da interface, no tema escuro do Vero, sem XML de layout. */
final class Componentes {

    private Componentes() {
    }

    static void janelaEscura(Activity a) {
        a.getWindow().setStatusBarColor(Tema.FUNDO);
        a.getWindow().setNavigationBarColor(Tema.FUNDO);
        a.getWindow().getDecorView().setBackgroundColor(Tema.FUNDO);
        if (a.getActionBar() != null) a.getActionBar().hide();
    }

    /**
     * Encaixa a tela entre as barras do sistema e o teclado. Com targetSdk 35, o Android 15+
     * desenha o app por trás das barras e ignora o adjustResize: sem isto, a barra de digitar
     * da conversa ficava atrás da barra de navegação e do teclado, e não dava para digitar.
     */
    static void encaixar(View raiz) {
        raiz.setOnApplyWindowInsetsListener((v, in) -> {
            int esq, cima, dir, baixo;
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets s = in.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout()
                        | android.view.WindowInsets.Type.ime());
                esq = s.left; cima = s.top; dir = s.right; baixo = s.bottom;
            } else {
                esq = in.getSystemWindowInsetLeft(); cima = in.getSystemWindowInsetTop();
                dir = in.getSystemWindowInsetRight(); baixo = in.getSystemWindowInsetBottom();
            }
            v.setPadding(esq, cima, dir, baixo);
            return in;
        });
        raiz.requestApplyInsets();
    }

    static LinearLayout coluna(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout cartao(Context c) {
        LinearLayout l = coluna(c);
        l.setPadding(dp(c, 18), dp(c, 16), dp(c, 18), dp(c, 16));
        l.setBackground(Tema.fundo(Tema.CARTAO, dp(c, 22)));
        return l;
    }

    static TextView titulo(Context c, String texto, int sp) {
        TextView t = base(c, texto, sp, Tema.TEXTO);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    static TextView secao(Context c, String texto) {
        TextView t = base(c, texto.toUpperCase(java.util.Locale.ROOT), 12, Tema.TEXTO_FRACO);
        t.setLetterSpacing(0.08f);
        t.setPadding(dp(c, 4), dp(c, 20), 0, dp(c, 8));
        return t;
    }

    static TextView texto(Context c, String texto) {
        TextView t = base(c, texto, 15, Tema.TEXTO);
        t.setLineSpacing(0, 1.2f);
        return t;
    }

    static TextView legenda(Context c, String texto) {
        TextView t = base(c, texto, 13, Tema.TEXTO_FRACO);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    static TextView botaoPrincipal(Context c, String rotulo, View.OnClickListener acao) {
        TextView b = base(c, rotulo, 15, Tema.FUNDO);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 20), dp(c, 14), dp(c, 20), dp(c, 14));
        b.setBackground(Tema.fundo(Tema.ACENTO, dp(c, 18)));
        b.setOnClickListener(acao);
        return b;
    }

    static TextView botao(Context c, String rotulo, View.OnClickListener acao) {
        TextView b = base(c, rotulo, 15, Tema.TEXTO);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 16), dp(c, 13), dp(c, 16), dp(c, 13));
        b.setBackground(Tema.contorno(Tema.CARTAO_ALTO, Tema.BORDA, dp(c, 18), dp(c, 1)));
        b.setOnClickListener(acao);
        return b;
    }

    static TextView pilula(Context c, String rotulo, View.OnClickListener acao) {
        TextView b = base(c, rotulo, 13, Tema.TEXTO);
        b.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
        b.setBackground(Tema.contorno(Tema.CARTAO, Tema.BORDA, dp(c, 16), dp(c, 1)));
        b.setOnClickListener(acao);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMargins(dp(c, 4), 0, dp(c, 4), 0);
        b.setLayoutParams(lp);
        return b;
    }

    static EditText campo(Context c, String dica) {
        EditText e = new EditText(c);
        e.setHint(dica);
        e.setTextColor(Tema.TEXTO);
        e.setHintTextColor(Tema.TEXTO_FRACO);
        e.setTextSize(15);
        e.setPadding(dp(c, 16), dp(c, 12), dp(c, 16), dp(c, 12));
        e.setBackground(Tema.contorno(Tema.CARTAO, Tema.BORDA, dp(c, 16), dp(c, 1)));
        return e;
    }

    /** Balão da conversa: o do usuário à direita, em lilás; o do Vero à esquerda. */
    static TextView balao(Context c, String texto, boolean doUsuario) {
        TextView t = base(c, texto, 15, doUsuario ? Tema.FUNDO : Tema.TEXTO);
        t.setTextIsSelectable(true);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        t.setBackground(Tema.fundo(doUsuario ? Tema.ACENTO : Tema.CARTAO_ALTO, dp(c, 18)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.gravity = doUsuario ? Gravity.END : Gravity.START;
        lp.setMargins(doUsuario ? dp(c, 48) : 0, dp(c, 4), doUsuario ? 0 : dp(c, 48), dp(c, 4));
        t.setLayoutParams(lp);
        return t;
    }

    static LinearLayout.LayoutParams margens(Context c, int e, int t, int d, int b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(c, e), dp(c, t), dp(c, d), dp(c, b));
        return lp;
    }

    static View espaco(Context c, int alturaDp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, alturaDp)));
        return v;
    }

    private static TextView base(Context c, String texto, int sp, int cor) {
        TextView t = new TextView(c);
        t.setText(texto);
        t.setTextSize(sp);
        t.setTextColor(cor);
        return t;
    }

    static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }
}
