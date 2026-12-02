package br.ufrpe.vero.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

import br.ufrpe.vero.app.servico.VeroServico;

/** Pede ao Android a gravação de tela e entrega a autorização ao serviço. */
public final class PermissaoProjecaoActivity extends Activity {

    private static final int PEDIDO = 1;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        MediaProjectionManager m = getSystemService(MediaProjectionManager.class);
        startActivityForResult(m.createScreenCaptureIntent(), PEDIDO);
    }

    @Override
    protected void onActivityResult(int pedido, int codigo, Intent dados) {
        super.onActivityResult(pedido, codigo, dados);
        if (pedido == PEDIDO && codigo == RESULT_OK && dados != null) {
            startForegroundService(new Intent(this, VeroServico.class)
                    .setAction(VeroServico.ACAO_PROJECAO)
                    .putExtra(VeroServico.EXTRA_CODIGO, codigo)
                    .putExtra(VeroServico.EXTRA_DADOS, dados));
        }
        finish();
    }
}
