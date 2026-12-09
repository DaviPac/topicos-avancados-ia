package br.ufrpe.vero.app.servico;

import android.content.Context;

import com.laya.LayaDecoder;
import com.laya.LayaEngine;
import com.laya.LayaSequence;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

import br.ufrpe.vero.app.core.LimpezaDeTexto;
import br.ufrpe.vero.app.core.Triagem;

/**
 * O Laya multilíngue (convaiinnovations/laya, pelo LiteRT) rodando no celular: responde
 * perguntas de sim ou não sobre um texto em ~50 ms, sem rede. O Vero usa duas perguntas:
 * a triagem ("vale checar?") e a limpeza do OCR ("esta linha é texto de verdade?").
 * Os arquivos (~680 MB) são baixados pelo {@link BaixadorDoLaya}.
 */
public final class LayaLocal {

    private static LayaEngine motor;
    private static LayaEngine.Backend acelerador;

    private LayaLocal() {
    }

    public static boolean instalado(Context c) {
        return BaixadorDoLaya.faltando(c).isEmpty();
    }

    /** Probabilidade de "sim" (0 a 1) para a pergunta sobre o texto. Bloqueia: fora da UI. */
    public static synchronized double sim(Context c, String texto, String pergunta) throws Exception {
        if (motor == null) iniciar(c);
        Map<String, Object> q = new LinkedHashMap<>();
        q.put("type", "noul");
        q.put("instructions", pergunta);
        LayaSequence seq = motor.prepare(texto, q, 256, "");
        LayaEngine.RawResult raw = motor.runRaw(seq, acelerador, 256);
        if (!raw.getFinite()) throw new IllegalStateException("Laya devolveu um número inválido");
        Map<String, Object> resposta = LayaDecoder.INSTANCE.decode(raw.getMarkerLogits(),
                raw.getActLogits(), seq.getQuestion(), motor.getCalibration());
        return ((Number) resposta.get("noul")).doubleValue();
    }

    /** GPU com FP32, como pede o README do Laya; se a GPU falhar, CPU. */
    private static void iniciar(Context c) throws Exception {
        if (!instalado(c)) throw new IllegalStateException("o Laya não está baixado");
        motor = new LayaEngine(c.getApplicationContext(), LayaEngine.Storage.WFP16);
        try {
            motor.initialize(LayaEngine.Backend.GPU, 256);
            acelerador = LayaEngine.Backend.GPU;
        } catch (Throwable gpu) {
            motor.initialize(LayaEngine.Backend.CPU, 256);
            acelerador = LayaEngine.Backend.CPU;
        }
    }

    public static synchronized String acelerador() {
        return acelerador == null ? "não iniciado" : acelerador.name();
    }

    public static synchronized void fechar() {
        if (motor != null) motor.close();
        motor = null;
        acelerador = null;
    }

    public static synchronized void remover(Context c) {
        fechar();
        for (String nome : BaixadorDoLaya.ARQUIVOS.keySet()) {
            new File(c.getFilesDir(), nome).delete();
        }
    }

    /** Limpeza do OCR: mantém a linha se o Laya acha que ela é texto legível de um post. */
    public static LimpezaDeTexto.Modelo filtro(Context c) {
        return linha -> sim(c, linha, "Esta linha é um texto legível de uma publicação ou "
                + "notícia, com palavras de verdade, e não lixo de leitura de imagem, horário, "
                + "ícones ou botões da interface do aplicativo?") >= 0.5;
    }

    /** Triagem do modo automático no celular, como no passo 4b do flx. */
    public static Triagem triagem(Context c) {
        return new Triagem() {
            @Override
            public boolean deveChecar(String textoDaTela) {
                try {
                    return sim(c, textoDaTela, "Há neste texto de uma tela de celular uma "
                            + "afirmação factual (notícia, dado, promessa, acusação, saúde, "
                            + "política ou golpe) que valha checar se é falsa?") >= 0.5;
                } catch (Exception e) {
                    return new br.ufrpe.vero.app.core.TriagemLocal(60).deveChecar(textoDaTela);
                }
            }

            @Override
            public String nome() {
                return "Laya no celular";
            }
        };
    }
}
