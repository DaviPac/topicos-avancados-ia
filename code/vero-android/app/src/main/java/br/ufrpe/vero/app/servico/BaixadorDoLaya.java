package br.ufrpe.vero.app.servico;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Baixa os arquivos do Laya do Hugging Face (litert-community/Laya-Multilingual-LiteRT,
 * Apache-2.0), numa revisão fixa, conferindo o tamanho e o SHA-256 de cada um. Ficam nos
 * arquivos privados do app, onde o LayaEngine os procura.
 */
public final class BaixadorDoLaya {

    public interface Progresso {
        void andou(long baixado, long total, String arquivo);
    }

    private static final String REVISAO = "53cb62ab7d44fe887b3850dd2436a636ead529a1";
    private static final String BASE = "https://huggingface.co/litert-community/"
            + "Laya-Multilingual-LiteRT/resolve/" + REVISAO + "/";

    /** Nome → {tamanho em bytes, SHA-256}, conferidos em 09/12/2026 no SHA256SUMS da revisão. */
    static final Map<String, String[]> ARQUIVOS = new LinkedHashMap<>();

    static {
        ARQUIVOS.put("laya_ml_calibration.json", new String[]{"9074",
                "357d2b81bce58dfdcf7ac48386cfea912d6cf90509715e4ce546c071f05e5e82"});
        ARQUIVOS.put("tokenizer_config.json", new String[]{"524",
                "6c6b2d8e3c84ce0e671c129cd6b374b235d6f9863042a5836358d00a89bbb5a1"});
        ARQUIVOS.put("token_embeddings.json", new String[]{"801",
                "8b25844d858ace3833b69354a60536111e9bbcecb2e305bee7971e8dfcbd83ef"});
        ARQUIVOS.put("laya_ml_act_head_fp32.tflite", new String[]{"795816",
                "30da532a8b752fdc82351740b0194d440a13d342ed77b9f8848978f1a96cf16d"});
        ARQUIVOS.put("tokenizer.json", new String[]{"34363188",
                "609d8f4c067cd3950f88594c5a802616cea245823836ef5848ee4fc40aab5b6f"});
        ARQUIVOS.put("laya_ml_s256_embeds_wfp16.tflite", new String[]{"250889040",
                "712f2fea6b2c39759b4c46274cd83b7653f2539fedc4d7569e4c7bf903894ac8"});
        ARQUIVOS.put("token_embeddings_fp16.bin", new String[]{"393216000",
                "58608f7bbd72e03adb3e2db8c4942407058eaeaac38e3abec1d6cb01c1512265"});
    }

    private static volatile boolean baixando = false;

    private BaixadorDoLaya() {
    }

    public static boolean baixando() {
        return baixando;
    }

    public static long total() {
        long t = 0;
        for (String[] a : ARQUIVOS.values()) t += Long.parseLong(a[0]);
        return t;
    }

    /** Arquivos ausentes ou com tamanho errado. */
    public static List<String> faltando(Context c) {
        List<String> f = new ArrayList<>();
        for (Map.Entry<String, String[]> e : ARQUIVOS.entrySet()) {
            File a = new File(c.getFilesDir(), e.getKey());
            if (!a.isFile() || a.length() != Long.parseLong(e.getValue()[0])) f.add(e.getKey());
        }
        return f;
    }

    /** Baixa o que falta. Bloqueia por minutos: chame numa thread própria. */
    public static synchronized void baixar(Context c, Progresso p) throws Exception {
        baixando = true;
        try {
            if (c.getFilesDir().getUsableSpace() < total() + 100_000_000L) {
                throw new IllegalStateException("falta espaço: o Laya precisa de ~700 MB livres");
            }
            long feito = 0;
            for (Map.Entry<String, String[]> e : ARQUIVOS.entrySet()) {
                File destino = new File(c.getFilesDir(), e.getKey());
                long tamanho = Long.parseLong(e.getValue()[0]);
                if (!faltando(c).contains(e.getKey())) {
                    feito += tamanho;
                    continue;
                }
                File parcial = new File(c.getFilesDir(), e.getKey() + ".part");
                baixarArquivo(BASE + e.getKey(), parcial, feito, p, e.getKey());
                if (parcial.length() != tamanho || !sha256(parcial).equals(e.getValue()[1])) {
                    parcial.delete();
                    throw new IllegalStateException("arquivo corrompido: " + e.getKey());
                }
                if (!parcial.renameTo(destino)) throw new IllegalStateException("não salvou " + e.getKey());
                feito += tamanho;
            }
        } finally {
            baixando = false;
        }
    }

    private static void baixarArquivo(String url, File destino, long antes, Progresso p,
                                      String nome) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setConnectTimeout(20_000);
        con.setReadTimeout(60_000);
        con.setInstanceFollowRedirects(true);
        if (con.getResponseCode() >= 400) throw new IllegalStateException("HTTP " + con.getResponseCode());
        long total = total(), lido = 0, ultimoAviso = 0;
        try (InputStream in = con.getInputStream(); OutputStream out = new FileOutputStream(destino)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                lido += n;
                if (lido - ultimoAviso > 4_000_000) {
                    ultimoAviso = lido;
                    p.andou(antes + lido, total, nome);
                }
            }
        }
        p.andou(antes + lido, total, nome);
    }

    static String sha256(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
