package br.ufrpe.vero.app.captura;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.view.Display;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Print pela acessibilidade (Android 11+): não precisa da permissão de gravar a tela. */
public final class CapturaPorAcessibilidade implements Capturador {

    private final Executor executor = Executors.newSingleThreadExecutor();

    @Override
    public boolean disponivel() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                && VeroAcessibilidade.instancia() != null;
    }

    @Override
    public void capturar(Resultado resultado) {
        VeroAcessibilidade s = VeroAcessibilidade.instancia();
        if (s == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            resultado.pronto(null, "acessibilidade desligada");
            return;
        }
        s.takeScreenshot(Display.DEFAULT_DISPLAY, executor,
                new AccessibilityService.TakeScreenshotCallback() {
                    @Override
                    public void onSuccess(AccessibilityService.ScreenshotResult r) {
                        HardwareBuffer buffer = r.getHardwareBuffer();
                        Bitmap hw = Bitmap.wrapHardwareBuffer(buffer, r.getColorSpace());
                        Bitmap copia = hw == null ? null
                                : hw.copy(Bitmap.Config.ARGB_8888, false);
                        buffer.close();
                        resultado.pronto(copia, copia == null ? "print vazio" : null);
                    }

                    @Override
                    public void onFailure(int codigo) {
                        resultado.pronto(null, "acessibilidade não tirou o print (" + codigo + ")");
                    }
                });
    }

    @Override
    public String nome() {
        return "acessibilidade";
    }
}
