package br.ufrpe.vero.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.LinearInterpolator;

import br.ufrpe.vero.app.core.Estado;

/**
 * O rostinho do Vero, desenhado à mão: dois olhos e uma boca que mudam com o estado.
 * Dormindo fecha os olhos; lendo, os olhos varrem a tela; pensando, olham para cima;
 * analisando, as pupilas giram; e cada veredito tem a sua cara.
 */
public final class RostoView extends View {

    private final Paint olho = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint traco = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bochecha = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path boca = new Path();
    private final ValueAnimator relogio = ValueAnimator.ofFloat(0f, 1f);
    private Estado estado = Estado.OCIOSO;
    private float t = 0f;

    public RostoView(Context c) {
        super(c);
        olho.setColor(Color.WHITE);
        traco.setColor(Color.WHITE);
        traco.setStyle(Paint.Style.STROKE);
        traco.setStrokeCap(Paint.Cap.ROUND);
        bochecha.setColor(Color.parseColor("#66FF8FB1"));
        relogio.setDuration(2400);
        relogio.setRepeatCount(ValueAnimator.INFINITE);
        relogio.setInterpolator(new LinearInterpolator());
        relogio.addUpdateListener(a -> {
            t = (float) a.getAnimatedValue();
            invalidate();
        });
    }

    public void setEstado(Estado e) {
        estado = e;
        olho.setColor(Tema.corDoEstado(e));
        traco.setColor(Tema.corDoEstado(e));
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        relogio.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        relogio.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), u = Math.min(w / 2.4f, h);
        float cx = w / 2f, cy = h * 0.42f, dx = u * 0.42f, ro = u * 0.13f;
        traco.setStrokeWidth(u * 0.07f);
        float ox = 0, oy = 0;
        double ang = t * 2 * Math.PI;
        if (estado == Estado.LENDO) ox = (float) Math.sin(ang * 2) * ro * 0.9f;
        if (estado == Estado.PENSANDO) { ox = ro * 0.5f; oy = -ro * 0.6f; }
        if (estado == Estado.ANALISANDO || estado == Estado.CONVERSANDO) {
            ox = (float) Math.cos(ang * 3) * ro * 0.6f;
            oy = (float) Math.sin(ang * 3) * ro * 0.6f;
        }
        boolean piscando = (t % 0.5f) > 0.47f && !estado.ocupado();
        desenharOlho(c, cx - dx + ox, cy + oy, ro, piscando, -1);
        desenharOlho(c, cx + dx + ox, cy + oy, ro, piscando, 1);
        if (estado == Estado.CONFIRMADO || estado == Estado.OCIOSO) {
            c.drawCircle(cx - dx * 1.6f, cy + ro * 1.6f, ro * 0.7f, bochecha);
            c.drawCircle(cx + dx * 1.6f, cy + ro * 1.6f, ro * 0.7f, bochecha);
        }
        desenharBoca(c, cx, cy + u * 0.42f, u * 0.22f);
    }

    private void desenharOlho(Canvas c, float x, float y, float ro, boolean piscando, int lado) {
        switch (estado) {
            case DORMINDO:
                c.drawLine(x - ro, y, x + ro, y, traco);
                return;
            case CONFIRMADO:
                r.set(x - ro, y - ro * 0.6f, x + ro, y + ro * 1.4f);
                c.drawArc(r, 200, 140, false, traco);
                return;
            case ERRO:
                c.drawLine(x - ro, y - ro, x + ro, y + ro, traco);
                c.drawLine(x - ro, y + ro, x + ro, y - ro, traco);
                return;
            case INCOERENTE:
                c.drawLine(x - ro * 1.1f, y - ro * (1.3f + 0.4f * lado), x + ro * 1.1f,
                        y - ro * (1.3f - 0.4f * lado), traco);
                break;
            default:
                break;
        }
        float alt = piscando ? ro * 0.15f : estado == Estado.NAO_TEM_CERTEZA && lado > 0
                ? ro * 0.6f : ro;
        r.set(x - ro * 0.8f, y - alt, x + ro * 0.8f, y + alt);
        c.drawRoundRect(r, ro, ro, olho);
    }

    private void desenharBoca(Canvas c, float x, float y, float l) {
        boca.reset();
        switch (estado) {
            case CONFIRMADO:
            case OCIOSO:
                boca.moveTo(x - l, y - l * 0.2f);
                boca.quadTo(x, y + l * (estado == Estado.CONFIRMADO ? 0.9f : 0.5f), x + l, y - l * 0.2f);
                break;
            case INCOERENTE:
            case ERRO:
                boca.moveTo(x - l, y + l * 0.4f);
                boca.quadTo(x, y - l * 0.5f, x + l, y + l * 0.4f);
                break;
            case NAO_TEM_CERTEZA:
                boca.moveTo(x - l, y);
                boca.cubicTo(x - l * 0.3f, y - l * 0.4f, x + l * 0.3f, y + l * 0.4f, x + l, y);
                break;
            case LENDO:
            case PENSANDO:
                c.drawCircle(x + l * 0.4f, y, l * 0.22f, traco);
                return;
            case ANALISANDO:
            case CONVERSANDO:
                float abre = (float) Math.abs(Math.sin(t * 12 * Math.PI)) * l * 0.35f + l * 0.05f;
                r.set(x - l * 0.4f, y - abre, x + l * 0.4f, y + abre);
                c.drawOval(r, traco);
                return;
            default:
                boca.moveTo(x - l * 0.6f, y);
                boca.lineTo(x + l * 0.6f, y);
        }
        c.drawPath(boca, traco);
    }
}
