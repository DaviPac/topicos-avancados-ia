package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import br.ufrpe.vero.app.core.CacheDeVereditos;
import br.ufrpe.vero.app.core.Veredito;

/**
 * O caminho do tec, no celular: print em tons de cinza → Tesseract → Gemini com busca →
 * veredito. Uma checagem por vez; pedidos que chegam durante uma checagem são descartados.
 */
public final class Checador {

    public interface Ouvinte {
        void comecou(String origem);

        /** v é null quando não havia texto suficiente para checar. */
        void terminou(Veredito v, String origem);
    }

    private static final int MINIMO_DE_LETRAS = 30;

    private final Config config;
    private final Ocr ocr;
    private final ClienteGemini gemini;
    private final Historico historico;
    private final CacheDeVereditos cache = new CacheDeVereditos(30, 0.85);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());
    private final AtomicBoolean ocupado = new AtomicBoolean(false);

    public Checador(Context c, Config config) {
        this.config = config;
        this.ocr = new Ocr(c);
        this.gemini = new ClienteGemini(config);
        this.historico = new Historico(c);
    }

    public ClienteGemini gemini() {
        return gemini;
    }

    public boolean ocupado() {
        return ocupado.get();
    }

    /**
     * @param print o print da tela (pode ser null quando só há texto, ex.: compartilhado)
     * @param textoExtra texto da acessibilidade ou compartilhado; usado se o OCR ler pouco
     * @return false se já havia uma checagem em andamento
     */
    public boolean checar(Bitmap print, String textoExtra, String origem, Ouvinte ouvinte) {
        if (!ocupado.compareAndSet(false, true)) return false;
        principal.post(() -> ouvinte.comecou(origem));
        executor.execute(() -> {
            Veredito v = null;
            try {
                String texto = print == null ? "" : ocr.ler(print, config.idiomasOcr());
                if (letras(texto) < MINIMO_DE_LETRAS && textoExtra != null) texto = textoExtra;
                if (letras(texto) >= MINIMO_DE_LETRAS) v = checarTexto(texto, origem);
            } catch (Exception e) {
                v = Veredito.erro(String.valueOf(e.getMessage()), "", origem);
            } finally {
                if (print != null) print.recycle();
                ocupado.set(false);
            }
            Veredito fim = v;
            principal.post(() -> ouvinte.terminou(fim, origem));
        });
        return true;
    }

    private Veredito checarTexto(String texto, String origem) {
        Veredito guardado = cache.procurar(texto);
        if (guardado != null) return guardado;
        Veredito v = gemini.checar(texto, origem);
        cache.guardar(texto, v);
        historico.adicionar(v);
        return v;
    }

    private static int letras(String s) {
        return s == null ? 0 : s.replaceAll("[^\\p{L}]", "").length();
    }

    public void fechar() {
        executor.execute(ocr::fechar);
        executor.shutdown();
    }
}
