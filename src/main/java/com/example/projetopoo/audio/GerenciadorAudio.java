
package com.example.projetopoo.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GerenciadorAudio {

    private MediaPlayer musica;
    private String caminhoMusicaAtual;

    // Players reutilizáveis dos efeitos contínuos.
    private final Map<String, MediaPlayer> efeitosContinuos = new HashMap<>();

    // Arquivos e volumes cadastrados.
    private final Map<String, Media> midiasEfeitos = new HashMap<>();
    private final Map<String, Double> volumesEfeitos = new HashMap<>();

    // Players dos efeitos comuns que ainda estão tocando.
    private final Set<MediaPlayer> efeitosAtivos = new HashSet<>();

    // =========================
    // MÚSICAS
    // =========================

    public void tocarMusica(String caminho) {

        if (caminho == null) {
            pararMusica();
            return;
        }

        // Evita reiniciar a mesma música desnecessariamente.
        if (caminho.equals(caminhoMusicaAtual)
                && musica != null
                && musica.getStatus() != MediaPlayer.Status.DISPOSED) {

            return;
        }

        // Interrompe completamente a música anterior.
        pararMusica();

        URL recurso = getClass().getResource(caminho);

        if (recurso == null) {
            System.err.println("Música não encontrada: " + caminho);
            return;
        }

        try {
            Media media = new Media(recurso.toExternalForm());

            MediaPlayer novoPlayer = new MediaPlayer(media);

            novoPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            novoPlayer.setVolume(0.35);

            novoPlayer.setOnError(() -> {
                System.err.println(
                        "Erro na música " + caminho + ": "
                                + novoPlayer.getError()
                );

                if (musica == novoPlayer) {
                    musica = null;
                    caminhoMusicaAtual = null;
                }

                novoPlayer.stop();
                novoPlayer.dispose();
            });

            musica = novoPlayer;
            caminhoMusicaAtual = caminho;

            novoPlayer.play();

        } catch (Exception e) {
            System.err.println("Falha ao reproduzir música: " + caminho);
            e.printStackTrace();

            musica = null;
            caminhoMusicaAtual = null;
        }
    }

    public void pararMusica() {

        if (musica != null) {

            MediaPlayer anterior = musica;

            // Limpa as referências antes de encerrar o player.
            musica = null;
            caminhoMusicaAtual = null;

            anterior.stop();
            anterior.dispose();

        } else {
            caminhoMusicaAtual = null;
        }
    }

    // =========================
    // EFEITOS SONOROS
    // =========================

    public void prepararEfeito(String nome, String caminho, double volume) {

        URL recurso = getClass().getResource(caminho);

        if (recurso == null) {
            System.err.println("Efeito não encontrado: " + caminho);
            return;
        }

        MediaPlayer anterior = efeitosContinuos.remove(nome);

        if (anterior != null) {
            anterior.stop();
            anterior.dispose();
        }

        try {
            Media media = new Media(recurso.toExternalForm());

            midiasEfeitos.put(nome, media);
            volumesEfeitos.put(nome, volume);

            media.setOnError(() ->
                    System.err.println(
                            "Erro ao carregar efeito " + nome + ": "
                                    + media.getError()
                    )
            );

        } catch (Exception e) {
            System.err.println("Falha ao preparar efeito " + nome);
            e.printStackTrace();
        }
    }

    public void tocarEfeito(String nome) {
        reproduzirEfeito(nome, null);
    }

    public void tocarEfeitoEAposTerminar(String nome, Runnable acao) {
        reproduzirEfeito(nome, acao);
    }

    private void reproduzirEfeito(String nome, Runnable acao) {

        Media media = midiasEfeitos.get(nome);
        Double volume = volumesEfeitos.get(nome);

        if (media == null || volume == null) {
            System.err.println("Efeito não encontrado: " + nome);

            if (acao != null) {
                acao.run();
            }

            return;
        }

        try {
            MediaPlayer player = new MediaPlayer(media);

            player.setVolume(volume);

            efeitosAtivos.add(player);

            player.setOnReady(player::play);

            player.setOnEndOfMedia(() -> {
                efeitosAtivos.remove(player);
                player.dispose();

                if (acao != null) {
                    acao.run();
                }
            });

            player.setOnError(() -> {
                System.err.println(
                        "Erro ao reproduzir efeito " + nome + ": "
                                + player.getError()
                );

                efeitosAtivos.remove(player);
                player.dispose();

                if (acao != null) {
                    acao.run();
                }
            });

        } catch (Exception e) {
            System.err.println("Falha ao reproduzir efeito: " + nome);
            e.printStackTrace();

            if (acao != null) {
                acao.run();
            }
        }
    }

    // =========================
    // EFEITOS CONTÍNUOS
    // =========================

    public void prepararEfeitoContinuo(
            String nome, String caminho, double volume) {

        prepararEfeito(nome, caminho, volume);

        Media media = midiasEfeitos.get(nome);
        Double volumeEfeito = volumesEfeitos.get(nome);

        if (media == null || volumeEfeito == null) {
            return;
        }

        MediaPlayer player = new MediaPlayer(media);

        player.setVolume(volumeEfeito);
        player.setCycleCount(MediaPlayer.INDEFINITE);

        efeitosContinuos.put(nome, player);

        player.setOnError(() ->
                System.err.println(
                        "Erro no efeito contínuo " + nome + ": "
                                + player.getError()
                )
        );
    }

    public void tocarEfeitoContinuo(String nome) {

        MediaPlayer player = efeitosContinuos.get(nome);

        if (player == null) {
            System.err.println("Efeito contínuo não encontrado: " + nome);
            return;
        }

        if (player.getStatus() != MediaPlayer.Status.PLAYING) {
            player.play();
        }
    }

    public void pararEfeitoContinuo(String nome) {

        MediaPlayer player = efeitosContinuos.get(nome);

        if (player != null
                && player.getStatus() == MediaPlayer.Status.PLAYING) {

            player.stop();
        }
    }

    // =========================
    // ENCERRAMENTO GERAL
    // =========================

    public void pararTodos() {

        pararMusica();

        for (MediaPlayer player : new HashSet<>(efeitosAtivos)) {
            player.stop();
            player.dispose();
        }

        efeitosAtivos.clear();

        for (MediaPlayer player : efeitosContinuos.values()) {
            player.stop();
            player.dispose();
        }

        efeitosContinuos.clear();
        midiasEfeitos.clear();
        volumesEfeitos.clear();
    }
}
