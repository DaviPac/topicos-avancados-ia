package br.ufrpe.vero.app.captura;

import android.graphics.Bitmap;

/** Tira um print da tela. O resultado chega no callback (ou null, se não deu). */
public interface Capturador {

    interface Resultado {
        void pronto(Bitmap print, String erro);
    }

    boolean disponivel();

    void capturar(Resultado resultado);

    String nome();
}
