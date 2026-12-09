package br.ufrpe.vero.app.captura;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Serviço de acessibilidade do Vero. Lê o texto da tela quando ela muda (com uma espera,
 * para não publicar a cada pixel de rolagem) e, no Android 11+, tira prints sem pedir a
 * permissão de gravação de tela.
 */
public final class VeroAcessibilidade extends AccessibilityService {

    private static final long ESPERA_MS = 1200;
    private static final int MAXIMO_DE_LETRAS = 6000;
    private static volatile VeroAcessibilidade instancia;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private String pacoteAtual = "";
    private final Runnable lerTela = this::lerTela;

    public static VeroAcessibilidade instancia() {
        return instancia;
    }

    @Override
    protected void onServiceConnected() {
        instancia = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        CharSequence pacote = e.getPackageName();
        if (pacote == null) return;
        if (e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && !doSistema(pacote.toString())) {
            TextoDaTela.publicarPrimeiroPlano(pacote.toString());
        }
        if (ignorar(pacote.toString())) return;
        pacoteAtual = pacote.toString();
        if (e.getEventType() == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            TextoDaTela.publicarRolagem();
        }
        handler.removeCallbacks(lerTela);
        handler.postDelayed(lerTela, ESPERA_MS);
    }

    private boolean ignorar(String pacote) {
        return pacote.equals(getPackageName()) || doSistema(pacote);
    }

    private static boolean doSistema(String pacote) {
        return pacote.equals("com.android.systemui") || pacote.contains("inputmethod")
                || pacote.contains("keyboard");
    }

    private void lerTela() {
        AccessibilityNodeInfo raiz = getRootInActiveWindow();
        // a leitura é atrasada: se nesse meio-tempo a tela ativa virou a do próprio Vero,
        // não publica (era assim que a interface do Vero entrava como "texto da tela")
        if (raiz == null || raiz.getPackageName() == null
                || ignorar(raiz.getPackageName().toString())) return;
        pacoteAtual = raiz.getPackageName().toString();
        StringBuilder sb = new StringBuilder();
        juntarTexto(raiz, sb);
        String texto = sb.toString().trim();
        if (!texto.isEmpty()) TextoDaTela.publicar(pacoteAtual, texto);
    }

    private static void juntarTexto(AccessibilityNodeInfo no, StringBuilder sb) {
        if (no == null || sb.length() > MAXIMO_DE_LETRAS) return;
        if (!no.isVisibleToUser()) return;
        CharSequence t = no.getText();
        if (t == null) t = no.getContentDescription();
        if (t != null && t.length() > 1) sb.append(t).append('\n');
        for (int i = 0; i < no.getChildCount(); i++) juntarTexto(no.getChild(i), sb);
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        instancia = null;
        handler.removeCallbacks(lerTela);
        super.onDestroy();
    }
}
