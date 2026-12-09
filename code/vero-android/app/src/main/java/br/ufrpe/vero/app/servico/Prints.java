package br.ufrpe.vero.app.servico;

import android.content.Context;
import android.graphics.Bitmap;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Guarda o print em cinza que foi lido em cada checagem, para o "Detalhes" mostrar o que o
 * Vero viu de verdade. Fica só no aparelho; mantém os últimos 20.
 */
public final class Prints {

    private static final int MAXIMO = 20;

    private Prints() {
    }

    /** Salva e devolve o caminho; "" se não deu. */
    public static String salvar(Context c, Bitmap cinza) {
        try {
            File pasta = new File(c.getFilesDir(), "prints");
            pasta.mkdirs();
            File arquivo = new File(pasta, System.currentTimeMillis() + ".jpg");
            Bitmap menor = Bitmap.createScaledBitmap(cinza, cinza.getWidth() / 2,
                    cinza.getHeight() / 2, true);
            try (FileOutputStream out = new FileOutputStream(arquivo)) {
                menor.compress(Bitmap.CompressFormat.JPEG, 80, out);
            }
            menor.recycle();
            apagarAntigos(pasta);
            return arquivo.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }

    private static void apagarAntigos(File pasta) {
        File[] todos = pasta.listFiles();
        if (todos == null || todos.length <= MAXIMO) return;
        Arrays.sort(todos, Comparator.comparingLong(File::lastModified));
        for (int i = 0; i < todos.length - MAXIMO; i++) todos[i].delete();
    }
}
