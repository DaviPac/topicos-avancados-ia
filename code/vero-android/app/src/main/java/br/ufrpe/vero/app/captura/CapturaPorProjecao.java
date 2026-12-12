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
    private Image ultimo;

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
                PixelFormat.RGBA_8888, 3);
        // consome cada quadro na hora e guarda só o mais novo: sem isso a fila do ImageReader
        // enche, a tela virtual para de mandar quadros e o "print" vira uma tela antiga
        leitor.setOnImageAvailableListener(r -> {
            Image novo = r.acquireLatestImage();
            if (novo == null) return;
            synchronized (this) {
                if (ultimo != null) ultimo.close();
                ultimo = novo;
            }
        }, h);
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
        Bitmap copia;
        synchronized (this) {
            copia = ultimo == null ? null : paraBitmap(ultimo);
        }
        resultado.pronto(copia, copia == null ? "a tela ainda não mandou nenhum quadro" : null);
    }

    private static Bitmap paraBitmap(Image img) {
        Image.Plane plano = img.getPlanes()[0];
        ByteBuffer buf = plano.getBuffer();
        int passoPixel = plano.getPixelStride();
        int largura = img.getWidth();
        int sobra = plano.getRowStride() - passoPixel * largura;
        Bitmap b = Bitmap.createBitmap(largura + sobra / passoPixel, img.getHeight(),
                Bitmap.Config.ARGB_8888);
        buf.rewind();
        b.copyPixelsFromBuffer(buf);
        Bitmap recorte = Bitmap.createBitmap(b, 0, 0, largura, img.getHeight());
        if (recorte != b) b.recycle();
        return recorte;
    }

    public void parar() {
        if (projecao != null) projecao.stop();
        liberar();
    }

    private void liberar() {
        synchronized (this) {
            if (ultimo != null) ultimo.close();
            ultimo = null;
        }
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
