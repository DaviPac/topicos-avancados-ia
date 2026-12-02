package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.InputStream;

import br.ufrpe.vero.app.core.Veredito;
import br.ufrpe.vero.app.servico.Checador;
import br.ufrpe.vero.app.servico.Config;

/**
 * Modo extra "compartilhar": qualquer app pode mandar um texto ou uma imagem para o Vero
 * pelo menu de compartilhar, e o veredito abre em seguida. Não precisa de acessibilidade
 * nem de gravação de tela.
 */
public final class CompartilharActivity extends Activity implements Checador.Ouvinte {

    private Checador checador;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        checador = new Checador(this, new Config(this));
        Intent i = getIntent();
        String texto = i.getStringExtra(Intent.EXTRA_TEXT);
        Bitmap imagem = null;
        Uri uri = i.getParcelableExtra(Intent.EXTRA_STREAM);
        if (uri != null) {
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                imagem = BitmapFactory.decodeStream(in);
            } catch (Exception e) {
                imagem = null;
            }
        }
        if (texto == null && imagem == null) {
            Toast.makeText(this, "Nada para checar.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        checador.checar(imagem, texto, "compartilhado", this);
    }

    @Override
    public void comecou(String origem) {
        Toast.makeText(this, "Vero checando…", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void terminou(Veredito v, String origem) {
        if (v == null) {
            Toast.makeText(this, "Pouco texto para checar.", Toast.LENGTH_LONG).show();
        } else {
            startActivity(new Intent(this, ResultadoActivity.class)
                    .putExtra(ResultadoActivity.EXTRA_INDICE, 0));
        }
        checador.fechar();
        finish();
    }
}
