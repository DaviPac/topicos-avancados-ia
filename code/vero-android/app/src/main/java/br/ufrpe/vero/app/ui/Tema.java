package br.ufrpe.vero.app.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.Veredito;

/** As cores e formas do app: fundo escuro, cartões arredondados, um acento lilás. */
public final class Tema {

    public static final int FUNDO = Color.parseColor("#0E0F13");
    public static final int CARTAO = Color.parseColor("#1A1C23");
    public static final int CARTAO_ALTO = Color.parseColor("#242733");
    public static final int BORDA = Color.parseColor("#2E3240");
    public static final int TEXTO = Color.parseColor("#F2F3F7");
    public static final int TEXTO_FRACO = Color.parseColor("#9AA0AE");
    public static final int ACENTO = Color.parseColor("#9B8CFF");
    public static final int VERDE = Color.parseColor("#4ADE80");
    public static final int VERMELHO = Color.parseColor("#F87171");
    public static final int AMARELO = Color.parseColor("#FACC15");
    public static final int AZUL = Color.parseColor("#60A5FA");

    private Tema() {
    }

    public static int corDoEstado(Estado e) {
        switch (e) {
            case CONFIRMADO: return VERDE;
            case INCOERENTE: return VERMELHO;
            case NAO_TEM_CERTEZA: return AMARELO;
            case ERRO: return Color.parseColor("#FB923C");
            case LENDO:
            case PENSANDO: return AZUL;
            case ANALISANDO:
            case CONVERSANDO: return ACENTO;
            case DORMINDO: return TEXTO_FRACO;
            default: return TEXTO;
        }
    }

    public static int corDoRotulo(Veredito.Rotulo r) {
        switch (r) {
            case CONFIRMADO: return corDoEstado(Estado.CONFIRMADO);
            case INCOERENTE: return corDoEstado(Estado.INCOERENTE);
            case NAO_TEM_CERTEZA: return corDoEstado(Estado.NAO_TEM_CERTEZA);
            default: return corDoEstado(Estado.ERRO);
        }
    }

    public static GradientDrawable fundo(int cor, float raio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(cor);
        g.setCornerRadius(raio);
        return g;
    }

    public static GradientDrawable contorno(int cor, int borda, float raio, int espessura) {
        GradientDrawable g = fundo(cor, raio);
        g.setStroke(espessura, borda);
        return g;
    }
}
