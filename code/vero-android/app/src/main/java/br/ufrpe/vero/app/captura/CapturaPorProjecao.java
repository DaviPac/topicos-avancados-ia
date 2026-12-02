package br.ufrpe.vero.app.captura;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.DisplayMetrics;

import java.nio.ByteBuffer;

/**
 * Print pela gravação de tela (MediaProjection): funciona sem acessibilidade, mas o Android
 * pede autorização a cada vez que a gravação começa.
 */
public final class CapturaPorProjecao implements Capturador {

    private final Context contexto;
    private MediaProjection projecao;
    private VirtualDisplay tela;
    private ImageReader leitor;
    private HandlerThread thread;

    public CapturaPorProjecao(Context contexto) {
        this.contexto = contexto.getApplicationContext();
    }

    /** Chamar só depois do startForeground com o tipo mediaProjection. */
    public void iniciar(int codigo, Intent dados) {
        parar();
        MediaProjectionManager m = contexto.getSystemService(MediaProjectionManager.class);
        projecao = m.getMediaProjection(codigo, dados);
        if (projecao == null) return;
        thread = new HandlerThread("vero-projecao");
        thread.start();
        Handler h = new Handler(thread.getLooper());
        projecao.registerCallback(new MediaProjection.Callback() {
            @Override
            public void onStop() {
                liberar();
            }
        }, h);
        DisplayMetrics dm = contexto.getResources().getDisplayMetrics();
        leitor = ImageReader.newInstance(dm.widthPixels, dm.heightPixels,
                PixelFormat.RGBA_8888, 2);
        tela = projecao.createVirtualDisplay("vero", dm.widthPixels, dm.heightPixels,
                dm.densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                leitor.getSurface(), null, h);
    }

    @Override
    public boolean disponivel() {
        return projecao != null && leitor != null;
    }

    @Override
    public void capturar(Resultado resultado) {
        if (!disponivel()) {
            resultado.pronto(null, "gravação de tela não autorizada");
            return;
        }
        Image img = leitor.acquireLatestImage();
        if (img == null) {
            resultado.pronto(null, "a tela ainda não mandou nenhum quadro");
            return;
        }
        try {
            resultado.pronto(paraBitmap(img), null);
        } finally {
            img.close();
        }
    }

    private static Bitmap paraBitmap(Image img) {
        Image.Plane plano = img.getPlanes()[0];
        ByteBuffer buf = plano.getBuffer();
        int passoPixel = plano.getPixelStride();
        int largura = img.getWidth();
        int sobra = plano.getRowStride() - passoPixel * largura;
        Bitmap b = Bitmap.createBitmap(largura + sobra / passoPixel, img.getHeight(),
                Bitmap.Config.ARGB_8888);
        b.copyPixelsFromBuffer(buf);
        return Bitmap.createBitmap(b, 0, 0, largura, img.getHeight());
    }

    public void parar() {
        if (projecao != null) projecao.stop();
        liberar();
    }

    private void liberar() {
        if (tela != null) tela.release();
        if (leitor != null) leitor.close();
        if (thread != null) thread.quitSafely();
        tela = null;
        leitor = null;
        thread = null;
        projecao = null;
    }

    @Override
    public String nome() {
        return "gravação de tela";
    }
}
