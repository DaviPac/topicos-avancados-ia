package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import br.ufrpe.vero.app.core.CacheDeVereditos;
import br.ufrpe.vero.app.core.Estado;
import br.ufrpe.vero.app.core.LimpezaDeTexto;
import br.ufrpe.vero.app.core.Veredito;

/**
 * O caminho do tec, no celular: print em tons de cinza → Tesseract → modelo do provedor ativo
 * (no Gemini, com busca) → veredito. Uma checagem por vez; pedidos que chegam durante uma
 * checagem são descartados. Cada etapa é publicada no Humor, para o rostinho reagir.
 */
public final class Checador {

    public interface Ouvinte {
        void comecou(String origem);

        /** v é null quando não havia texto suficiente para checar. */
        void terminou(Veredito v, String origem);
    }

    private static final int MINIMO_DE_LETRAS = 30;

    private final Context contexto;
    private final Config config;
    private final Ocr ocr;
    private final Provedores provedores;
    private final Historico historico;
    private final CacheDeVereditos cache = new CacheDeVereditos(30, 0.85);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());
    private final AtomicBoolean ocupado = new AtomicBoolean(false);

    public Checador(Context c, Config config) {
        this.contexto = c.getApplicationContext();
        this.config = config;
        this.ocr = new Ocr(c);
        this.provedores = new Provedores(c);
        this.historico = new Historico(c);
    }

    public Provedores provedores() {
        return provedores;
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
                Humor.publicar(Estado.LENDO, print == null ? "lendo o que você mandou" : "");
                Leitura l = ler(print, textoExtra);
                if (letras(l.texto) >= MINIMO_DE_LETRAS) {
                    Veredito guardado = cache.procurar(l.texto);
                    if (guardado != null) {
                        v = guardado;
                    } else {
                        Humor.publicar(Estado.ANALISANDO, "com " + provedores.ativo().nome);
                        v = ClienteModelo.checar(provedores.ativo(), l.texto, origem);
                        v.textoBruto = l.bruto;
                        v.imagem = l.imagem;
                        cache.guardar(l.texto, v);
                        historico.adicionar(v);
                    }
                    Humor.publicar(Estado.deVeredito(v), v.rotulo == Veredito.Rotulo.ERRO
                            ? v.respostaDoModelo : resumoDasFontes(v));
                } else {
                    Humor.publicar(Estado.OCIOSO, "pouco texto na tela");
                }
            } catch (Exception e) {
                v = Veredito.erro(String.valueOf(e.getMessage()), "", origem);
                Humor.publicar(Estado.ERRO, v.respostaDoModelo);
            } finally {
                if (print != null) print.recycle();
                ocupado.set(false);
            }
            Veredito fim = v;
            principal.post(() -> ouvinte.terminou(fim, origem));
        });
        return true;
    }

    /** O texto que vai à checagem, já limpo, e o diagnóstico (bruto e print salvo). */
    private static final class Leitura {
        String texto = "", bruto = "", imagem = "";
    }

    private Leitura ler(Bitmap print, String textoExtra) throws Exception {
        Leitura l = new Leitura();
        List<LimpezaDeTexto.Linha> linhas;
        if (print != null) {
            Ocr.Leitura o = ocr.ler(print, config.idiomasOcr());
            l.bruto = o.bruto;
            l.imagem = Prints.salvar(contexto, o.cinza);
            o.cinza.recycle();
            linhas = o.linhas;
        } else {
            l.bruto = textoExtra == null ? "" : textoExtra;
            linhas = LimpezaDeTexto.linhas(l.bruto);
        }
        l.texto = limpar(linhas);
        // o OCR leu pouco (ex.: tela só com imagem): usa o texto da acessibilidade, se veio
        if (letras(l.texto) < MINIMO_DE_LETRAS && print != null && textoExtra != null) {
            l.texto = limpar(LimpezaDeTexto.linhas(textoExtra));
        }
        return l;
    }

    private String limpar(List<LimpezaDeTexto.Linha> linhas) {
        boolean laya = config.limpezaPorLaya() && LayaLocal.instalado(contexto);
        if (laya) Humor.publicar(Estado.LENDO, "limpando o texto com o Laya");
        return LimpezaDeTexto.limpar(linhas, laya ? LayaLocal.filtro(contexto) : null,
                config.limpezaBasica()).texto;
    }

    private static String resumoDasFontes(Veredito v) {
        if (v.fontes.isEmpty()) return "sem fonte da busca";
        return v.fontes.size() + " fonte(s): " + v.fontes.get(0).titulo;
    }

    private static int letras(String s) {
        return s == null ? 0 : s.replaceAll("[^\\p{L}]", "").length();
    }

    public void fechar() {
        executor.execute(ocr::fechar);
        executor.shutdown();
    }
}
