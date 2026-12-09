package br.ufrpe.vero.app.servico;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.provider.Settings;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.ui.Ilha;

/**
 * Põe o Vero no notch: acha o recorte da câmera (DisplayCutout), cola a ilha preta em volta
 * dele, no topo da tela, e abre/fecha a ilha ao toque. Toque longo abre a conversa.
 */
public final class Notch implements Humor.Ouvinte {

    private final Context ctx;
    private final WindowManager wm;
    private final Ilha.Acoes acoes;
    private final Historico historico;
    private Ilha ilha;
    private WindowManager.LayoutParams lp;
    private final Rect camera = new Rect();
    private boolean aberta = false;

    public Notch(Context servico, Ilha.Acoes acoes) {
        Context c = servico;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Display d = servico.getSystemService(DisplayManager.class)
                    .getDisplay(Display.DEFAULT_DISPLAY);
            c = servico.createDisplayContext(d).createWindowContext(
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null);
        }
        this.ctx = c;
        this.wm = c.getSystemService(WindowManager.class);
        this.acoes = acoes;
        this.historico = new Historico(servico);
    }

    public static boolean permitido(Context c) {
        return Settings.canDrawOverlays(c);
    }

    @SuppressLint("ClickableViewAccessibility")
    public void mostrar() {
        if (ilha != null || !permitido(ctx)) return;
        acharCamera();
        ilha = new Ilha(ctx, camera.width() + dp(8), new Ilha.Acoes() {
            public void checar() { fechar(); acoes.checar(); }
            public void conversar() { fechar(); acoes.conversar(); }
            public void detalhes() { fechar(); acoes.detalhes(); }
        });
        lp = new WindowManager.LayoutParams(largura(false), altura(false),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                        // segura: o Vero sai preto em qualquer print, nunca como texto para o OCR
                        | WindowManager.LayoutParams.FLAG_SECURE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        posicionar();
        ilha.setOnTouchListener(this::toque);
        ilha.setOnLongClickListener(v -> { fechar(); acoes.conversar(); return true; });
        wm.addView(ilha, lp);
        Humor.ouvir(this);
    }

    private long inicioDoToque;

    private boolean toque(View v, MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_OUTSIDE) {
            fechar();
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_DOWN) inicioDoToque = System.currentTimeMillis();
        if (e.getAction() == MotionEvent.ACTION_UP && !aberta) {
            if (System.currentTimeMillis() - inicioDoToque > 550) v.performLongClick();
            else abrir();
            return true;
        }
        return aberta ? false : true;
    }

    private void abrir() {
        aberta = true;
        ilha.setAberta(true);
        lp.width = largura(true);
        lp.height = altura(true);
        posicionar();
        wm.updateViewLayout(ilha, lp);
    }

    public void fechar() {
        if (ilha == null || !aberta) return;
        aberta = false;
        ilha.setAberta(false);
        lp.width = largura(false);
        lp.height = altura(false);
        posicionar();
        wm.updateViewLayout(ilha, lp);
    }

    @Override
    public void mudou(Estado estado, String detalhe) {
        if (ilha != null) ilha.mostrar(estado, detalhe, historico.item(0));
    }

    public void ficarInvisivel(boolean invisivel) {
        if (ilha != null) ilha.setVisibility(invisivel ? View.INVISIBLE : View.VISIBLE);
    }

    public void esconder() {
        Humor.parar(this);
        if (ilha != null) wm.removeView(ilha);
        ilha = null;
    }

    /** O recorte da câmera no topo; sem recorte, finge um pequeno no centro. */
    private void acharCamera() {
        int largTela = ctx.getResources().getDisplayMetrics().widthPixels;
        camera.set(largTela / 2 - dp(12), 0, largTela / 2 + dp(12), dp(28));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        DisplayCutout corte = wm.getCurrentWindowMetrics().getWindowInsets().getDisplayCutout();
        if (corte == null) return;
        for (Rect r : corte.getBoundingRects()) {
            if (r.top == 0 && r.width() < largTela / 2) camera.set(r);
        }
    }

    private void posicionar() {
        lp.x = camera.centerX() - lp.width / 2;
        lp.y = aberta ? 0 : Math.max(0, camera.top - dp(2));
    }

    private int largura(boolean abertaAgora) {
        int tela = ctx.getResources().getDisplayMetrics().widthPixels;
        return abertaAgora ? Math.min(tela - dp(16), dp(360)) : camera.width() + dp(150);
    }

    private int altura(boolean abertaAgora) {
        return abertaAgora ? dp(250) : Math.max(camera.bottom + dp(6), dp(34));
    }

    private int dp(int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density);
    }
}
