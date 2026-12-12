
package com.example.projetopoo.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

public class GerenciadorAudio {

    private MediaPlayer musica;
    private MediaPlayer efeito;
    private MediaPlayer hover;

    public void tocarMusica(String caminho) {
        pararMusica();

        URL recurso = getClass().getResource(caminho);

        if (recurso == null) {
            System.err.println("Música não encontrada: " + caminho);
            return;
        }

        Media media = new Media(recurso.toExternalForm());

        musica = new MediaPlayer(media);
        musica.setCycleCount(MediaPlayer.INDEFINITE);
        musica.setVolume(0.35);
        musica.play();
    }

    public void pararMusica() {
        if (musica != null) {
            musica.stop();
            musica.dispose();
            musica = null;
        }
    }

    public void tocarEfeito() {
        if (efeito != null) {
            efeito.stop();
            efeito.seek(javafx.util.Duration.ZERO);
            efeito.play();
        }
    }

    public void pararTodos() {
        pararMusica();

        if (efeito != null) {
            efeito.stop();
            efeito.dispose();
            efeito = null;
        }

        if (hover != null) {
            hover.stop();
            hover.dispose();
            hover = null;
        }
    }

    public void prepararEfeito(String caminho) {
        URL recurso = getClass().getResource(caminho);

        if (recurso == null) {
            System.err.println("Efeito não encontrado: " + caminho);
            return;
        }

        Media media = new Media(recurso.toExternalForm());
        efeito = new MediaPlayer(media);
        efeito.setVolume(0.65);
    }

    public void prepararHover(String caminho) {
        URL recurso = getClass().getResource(caminho);

        if (recurso == null) {
            System.err.println("Efeito não encontrado: " + caminho);
            return;
        }

        Media media = new Media(recurso.toExternalForm());

        hover = new MediaPlayer(media);
        hover.setVolume(0.45);

        hover.setOnError(() ->
                System.err.println("Erro no áudio hover: " + hover.getError())
        );
    }

    public void tocarHover() {
        if (hover != null) {
            hover.stop();
            hover.seek(javafx.util.Duration.ZERO);
            hover.play();
        }
    }
}
