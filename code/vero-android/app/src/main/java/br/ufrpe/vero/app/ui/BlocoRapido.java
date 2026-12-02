package br.ufrpe.vero.app.ui;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.TileService;

import br.ufrpe.vero.app.servico.VeroServico;

/**
 * Modo extra: um bloco nas configurações rápidas (a cortina do Android). Com o Vero ligado,
 * tocar no bloco checa a tela; desligado, abre o app.
 */
public final class BlocoRapido extends TileService {

    @Override
    @android.annotation.SuppressLint("StartActivityAndCollapseDeprecated")
    public void onClick() {
        if (VeroServico.rodando()) {
            startService(new Intent(this, VeroServico.class).setAction(VeroServico.ACAO_CHECAR));
            return;
        }
        Intent abrir = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, abrir,
                    PendingIntent.FLAG_IMMUTABLE));
        } else {
            startActivityAndCollapse(abrir);
        }
    }
}
