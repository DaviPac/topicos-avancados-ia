package br.ufrpe.vero.app.core;

/** Decide, pelo texto da tela, se vale gastar uma checagem completa (com busca). */
public interface Triagem {

    boolean deveChecar(String textoDaTela);

    String nome();
}
