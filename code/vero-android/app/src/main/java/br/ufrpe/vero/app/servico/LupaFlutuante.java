package br.ufrpe.vero.app.servico;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import br.ufrpe.vero.app.core.Veredito;

/**
 * A lupa que flutua no canto da tela. Toque: checa agora. Toque longo: abre o último
 * veredito. Arrastar: muda de lugar. A cor mostra o último rótulo.
 */
public final class LupaFlutuante {

    public interface Acoes {
        void tocou();

        void tocouLongo();
    }

    private final Context contexto;
    private final WindowManager wm;
    private TextView lupa;
    private WindowManager.LayoutParams params;

    public LupaFlutuante(Context contexto) {
        this.contexto = contexto;
        this.wm = contexto.getSystemService(WindowManager.class);
    }

    public static boolean permitido(Context c) {
        return Settings.canDrawOverlays(c);
    }

    @SuppressLint("ClickableViewAccessibility")
    public void mostrar(Acoes acoes) {
        if (lupa != null || !permitido(contexto)) return;
        int tamanho = (int) (52 * contexto.getResources().getDisplayMetrics().density);
        lupa = new TextView(contexto);
        lupa.setText("🔍");
        lupa.setTextSize(22);
        lupa.setGravity(Gravity.CENTER);
        definirCor(Color.parseColor("#455A64"));
        params = new WindowManager.LayoutParams(tamanho, tamanho,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 16;
        params.y = 400;
        lupa.setOnTouchListener(new ArrastarOuTocar(acoes));
        wm.addView(lupa, params);
    }

    public void esconder() {
        if (lupa != null) wm.removeView(lupa);
        lupa = null;
    }

    /** Some por um instante para não sair no print. */
    public void ficarInvisivel(boolean invisivel) {
        if (lupa != null) lupa.setVisibility(invisivel ? View.INVISIBLE : View.VISIBLE);
    }

    public void checando() {
        if (lupa == null) return;
        lupa.setText("⏳");
        definirCor(Color.parseColor("#455A64"));
    }

    public void mostrarVeredito(Veredito v) {
        if (lupa == null) return;
        lupa.setText("🔍");
        definirCor(v == null ? Color.parseColor("#455A64") : corDe(v.rotulo));
    }

    public static int corDe(Veredito.Rotulo r) {
        switch (r) {
            case CONFIRMADO: return Color.parseColor("#2E7D32");
            case INCOERENTE: return Color.parseColor("#C62828");
            case NAO_TEM_CERTEZA: return Color.parseColor("#F9A825");
            default: return Color.parseColor("#616161");
        }
    }

    private void definirCor(int cor) {
        GradientDrawable fundo = new GradientDrawable();
        fundo.setShape(GradientDrawable.OVAL);
        fundo.setColor(cor);
        fundo.setStroke(3, Color.WHITE);
        lupa.setBackground(fundo);
    }

    private final class ArrastarOuTocar implements View.OnTouchListener {
        private final Acoes acoes;
        private float x0, y0;
        private int px0, py0;
        private long inicio;
        private boolean arrastou;

        ArrastarOuTocar(Acoes acoes) {
            this.acoes = acoes;
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    x0 = e.getRawX(); y0 = e.getRawY(); px0 = params.x; py0 = params.y;
                    inicio = System.currentTimeMillis(); arrastou = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    int dx = (int) (e.getRawX() - x0), dy = (int) (e.getRawY() - y0);
                    if (Math.abs(dx) + Math.abs(dy) > 20) arrastou = true;
                    params.x = px0 + dx; params.y = py0 + dy;
                    wm.updateViewLayout(lupa, params);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!arrastou) {
                        v.performClick();
                        if (System.currentTimeMillis() - inicio > 600) acoes.tocouLongo();
                        else acoes.tocou();
                    }
                    return true;
                default:
                    return false;
            }
        }
    }
}
