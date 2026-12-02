package br.ufrpe.vero.app.captura;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Onde o serviço de acessibilidade publica o texto da tela atual, e o serviço do Vero
 * escuta. Também guarda se a tela está rolando (para o modo "ao parar de rolar").
 */
public final class TextoDaTela {

    public interface Ouvinte {
        /** Uma tela nova estabilizou (sem eventos por um instante). */
        void telaNova(String pacote, String texto);

        /** O usuário rolou a tela. */
        default void rolou() {
        }
    }

    private static final CopyOnWriteArrayList<Ouvinte> ouvintes = new CopyOnWriteArrayList<>();
    private static volatile String ultimoTexto = "";
    private static volatile String ultimoPacote = "";
    private static volatile long ultimaRolagem = 0;

    private TextoDaTela() {
    }

    public static void ouvir(Ouvinte o) {
        ouvintes.addIfAbsent(o);
    }

    public static void parar(Ouvinte o) {
        ouvintes.remove(o);
    }

    public static String ultimoTexto() {
        return ultimoTexto;
    }

    public static String ultimoPacote() {
        return ultimoPacote;
    }

    public static long ultimaRolagem() {
        return ultimaRolagem;
    }

    static void publicar(String pacote, String texto) {
        ultimoPacote = pacote;
        ultimoTexto = texto;
        for (Ouvinte o : ouvintes) o.telaNova(pacote, texto);
    }

    static void publicarRolagem() {
        ultimaRolagem = System.currentTimeMillis();
        for (Ouvinte o : ouvintes) o.rolou();
    }
}
