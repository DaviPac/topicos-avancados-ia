package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

import com.googlecode.tesseract.android.ResultIterator;
import com.googlecode.tesseract.android.TessBaseAPI;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import br.ufrpe.vero.app.core.LimpezaDeTexto;

/**
 * OCR do print com o Tesseract (Tesseract4Android), depois de passar a imagem para tons de
 * cinza, como os prints do tec. Não é thread-safe: use sempre da mesma thread.
 */
public final class Ocr {

    private final Context contexto;
    private TessBaseAPI tess;
    private String idiomasCarregados = "";

    public Ocr(Context contexto) {
        this.contexto = contexto.getApplicationContext();
    }

    /** O que saiu de um print: o texto bruto, as linhas com a confiança e a imagem em cinza. */
    public static final class Leitura {
        public final String bruto;
        public final List<LimpezaDeTexto.Linha> linhas;
        public final Bitmap cinza;

        Leitura(String bruto, List<LimpezaDeTexto.Linha> linhas, Bitmap cinza) {
            this.bruto = bruto;
            this.linhas = linhas;
            this.cinza = cinza;
        }
    }

    /** Lê o print. Quem chama recicla o leitura.cinza quando não precisar mais dele. */
    public Leitura ler(Bitmap print, String idiomas) throws Exception {
        if (tess == null || !idiomas.equals(idiomasCarregados)) iniciar(idiomas);
        Bitmap cinza = tonsDeCinza(print);
        tess.setImage(cinza);
        String texto = tess.getUTF8Text();
        List<LimpezaDeTexto.Linha> linhas = new ArrayList<>();
        ResultIterator it = tess.getResultIterator();
        if (it != null) {
            int nivel = TessBaseAPI.PageIteratorLevel.RIL_TEXTLINE;
            it.begin();
            do {
                String linha = it.getUTF8Text(nivel);
                if (linha != null) linhas.add(new LimpezaDeTexto.Linha(linha.trim(), it.confidence(nivel)));
            } while (it.next(nivel));
            it.delete();
        }
        tess.clear();
        String bruto = texto == null ? "" : texto.trim();
        if (linhas.isEmpty()) linhas = LimpezaDeTexto.linhas(bruto);
        return new Leitura(bruto, linhas, cinza);
    }

    /** O mesmo que Image.convert('L') do Pillow, feito com uma ColorMatrix sem saturação. */
    public static Bitmap tonsDeCinza(Bitmap original) {
        Bitmap cinza = Bitmap.createBitmap(original.getWidth(), original.getHeight(),
                Bitmap.Config.ARGB_8888);
        ColorMatrix m = new ColorMatrix();
        m.setSaturation(0);
        Paint p = new Paint();
        p.setColorFilter(new ColorMatrixColorFilter(m));
        new Canvas(cinza).drawBitmap(original, 0, 0, p);
        return cinza;
    }

    public void fechar() {
        if (tess != null) tess.recycle();
        tess = null;
    }

    private void iniciar(String idiomas) throws Exception {
        fechar();
        File pasta = new File(contexto.getFilesDir(), "tesseract");
        for (String idioma : idiomas.split("\\+")) copiarModelo(pasta, idioma);
        tess = new TessBaseAPI();
        if (!tess.init(pasta.getAbsolutePath(), idiomas)) {
            tess.recycle();
            tess = null;
            throw new IllegalStateException("Tesseract não iniciou (" + idiomas + ")");
        }
        idiomasCarregados = idiomas;
    }

    private void copiarModelo(File pasta, String idioma) throws Exception {
        File arquivo = new File(pasta, "tessdata/" + idioma + ".traineddata");
        if (arquivo.exists()) return;
        arquivo.getParentFile().mkdirs();
        try (InputStream in = contexto.getAssets().open("tessdata/" + idioma + ".traineddata");
             OutputStream out = new FileOutputStream(arquivo)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
    }
}
