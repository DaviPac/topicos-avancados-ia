package br.ufrpe.vero.app.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Pequenos construtores de tela, para não precisar de XML de layout. */
final class Componentes {

    private Componentes() {
    }

    static LinearLayout coluna(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        return l;
    }

    static TextView titulo(Context c, String texto) {
        TextView t = new TextView(c);
        t.setText(texto);
        t.setTextSize(18);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(c, 16), 0, dp(c, 4));
        return t;
    }

    static TextView texto(Context c, String texto) {
        TextView t = new TextView(c);
        t.setText(texto);
        t.setTextIsSelectable(true);
        t.setPadding(0, dp(c, 2), 0, dp(c, 2));
        return t;
    }

    static Button botao(Context c, String texto, View.OnClickListener acao) {
        Button b = new Button(c);
        b.setText(texto);
        b.setAllCaps(false);
        b.setOnClickListener(acao);
        return b;
    }

    static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }
}
