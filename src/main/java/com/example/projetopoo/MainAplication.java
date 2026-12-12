package com.example.projetopoo;

import com.example.projetopoo.audio.GerenciadorAudio;
import com.example.projetopoo.jogo.CenaUm;
import com.example.projetopoo.jogo.Cutscene;
import com.example.projetopoo.jogo.Jogo;
import com.example.projetopoo.persistencia.Salvamento;
import com.example.projetopoo.telas.BotaoPausa;
import com.example.projetopoo.telas.GameOver;
import com.example.projetopoo.telas.Menu;
import com.example.projetopoo.telas.Vitoria;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.scene.image.Image;


import java.io.IOException;

public class MainAplication extends Application {
    private static final int LARGURA = 1920;
    private static final int ALTURA = 1080;

    // Em qual "tela" o programa está agora
    private enum Estado {
        MENU, CENA, JOGO, CUTSCENE, BOSS,
        GAME_OVER, VITORIA, PAUSA, COMO_JOGAR
    }
    private Estado estado = Estado.MENU;

    //bebes, eu adicionei isso aqui para não atrapalhar a lógica de vcs
    // só coloquei a cena inicial
    private CenaUm cenaUm;
    private Menu menu;
    private GameOver gameOver;
    private Vitoria vitoria;
    private Cutscene cutscene;
    private Jogo jogo;
    private BotaoPausa botaoPausa;
    private Estado estadoAntesDaPausa = Estado.JOGO;
    private boolean enterdaCutscene = false;
    private boolean enterPressionado = false;
    private boolean enterDaCena = false;
    private Image imagemComoJogar;
    private GerenciadorAudio audio = new GerenciadorAudio();
    private Estado ultimoEstadoAudio = null;

    @Override
    public void start(Stage stage) throws IOException {
        Canvas canvas = new Canvas(LARGURA, ALTURA);
        GraphicsContext g = canvas.getGraphicsContext2D();

        audio.prepararEfeito("/audio/efeitos/botaoEffect.mp3");
        audio.prepararHover("/audio/efeitos/hoverEffect.wav");

        cenaUm = new CenaUm();

        jogo = new Jogo();
        jogo.inicializar(LARGURA, ALTURA);

        // "Jogar" continua o jogo salvo (se existir); a tecla N começa um jogo novo
        menu = new Menu(this::aoJogar, this::aoNovoJogo);
        audio.tocarMusica("/audio/musicas/menuMusic.mp3");

        botaoPausa = new BotaoPausa();

        java.io.InputStream entradaImagem = getClass().getResourceAsStream(
                "/imagens/ComoJogar.png"
        );

        if (entradaImagem == null) {
            throw new IllegalArgumentException(
                    "Imagem não encontrada: /imagens/como-jogar.png"
            );
        }

        imagemComoJogar = new Image(entradaImagem);



        gameOver = new GameOver(() -> {

            // volta para o início da mesma fase, com a vida cheia
            jogo.reiniciarNoCheckpoint();

            estado = jogo.estaNoBoss() ? Estado.BOSS : Estado.JOGO;

        });

        vitoria = new Vitoria();


        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double w = canvas.getWidth();
                double h = canvas.getHeight();
                g.clearRect(0, 0, w, h);
                atualizarMusica();

                if (estado == Estado.MENU) {
                    menu.desenhar(g, w, h);
                } else if (estado == Estado.GAME_OVER) {
                    gameOver.desenhar(g, w, h);
                } else if (estado == Estado.VITORIA) {
                    vitoria.desenhar(g, w, h);
                } else if (estado == Estado.PAUSA) {
                    jogo.desenhar(g);
                    botaoPausa.desenharMenuPausa(g, w, h);
                } else if (estado == Estado.COMO_JOGAR) {
                    desenharComoJogar(g, w, h);
                } else if (estado == Estado.CENA) {
                    cenaUm.desenhar(g, w, h, now);
                } else if (estado == Estado.CUTSCENE) {
                    cutscene.desenhar(g, w, h, now);

                    if (cutscene.terminou()) {
                        jogo.iniciarBoss();
                        estado = Estado.BOSS;
                    }
                } else if (estado == Estado.BOSS) {
                    jogo.atualizarBoss();
                    jogo.desenharBoss(g);
                    botaoPausa.desenhar(g, w);

                    if (jogo.fimDeJogo()) {
                        estado = Estado.GAME_OVER;
                    } else if (jogo.venceu()) {
                        estado = Estado.VITORIA;
                    }
                } else {
                    jogo.atualizar();
                    jogo.desenhar(g);
                    botaoPausa.desenhar(g, w);

                    if (jogo.fimDeJogo()) {
                        estado = Estado.GAME_OVER;
                    }

                    if (jogo.usarInicioCutscene()) {
                        System.out.println("INICIANDO CUTSCENE!");
                        cutscene = new Cutscene();
                        estado = Estado.CUTSCENE;
                    }
                }
            }
        }.start();

        Scene scene = new Scene(new Group(canvas));
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());

        scene.setOnMouseMoved(e -> {
            if (estado == Estado.MENU) {
                if (menu.mouseMovido(
                        e.getX(),
                        e.getY(),
                        canvas.getWidth(),
                        canvas.getHeight())) {
                    tocarSomHover();
                }
            } else if (estado == Estado.GAME_OVER) {
                gameOver.mouseMovido(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            } else if (estado == Estado.VITORIA) {
                vitoria.mouseMovido(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            } else if (estado == Estado.PAUSA) {
            botaoPausa.mouseMovido(
                    e.getX(),
                    e.getY(),
                    canvas.getWidth(),
                    canvas.getHeight()
            );
        }
        });

        scene.setOnMouseClicked(e -> {

            if (estado == Estado.MENU) {
                if (menu.mouseClicado(
                        e.getX(),
                        e.getY(),
                        canvas.getWidth(),
                        canvas.getHeight())) {
                    tocarSomBotao();
                }
            } else if (estado == Estado.GAME_OVER) {
                gameOver.mouseClicado(
                        e.getX(), e.getY(),
                        canvas.getWidth(), canvas.getHeight()
                );

            } else if (estado == Estado.VITORIA) {
                vitoria.mouseClicado(
                        e.getX(), e.getY(),
                        canvas.getWidth(), canvas.getHeight()
                );

            } else if (estado == Estado.JOGO || estado == Estado.BOSS) {

                if (botaoPausa.foiClicado(
                        e.getX(), e.getY(), canvas.getWidth())) {
                    pausar();
                }

            } else if (estado == Estado.PAUSA) {

                BotaoPausa.Acao acao = botaoPausa.acaoClicada(
                        e.getX(), e.getY(),
                        canvas.getWidth(), canvas.getHeight()
                );

                switch (acao) {
                    case CONTINUAR:
                        retomar();
                        break;

                    case COMO_JOGAR:
                        estado = Estado.COMO_JOGAR;
                        break;

                    case MENU:
                        voltarAoMenu();
                        break;

                    case NENHUMA:
                        break;
                }
            } else if (estado == Estado.COMO_JOGAR) {
                estado = Estado.PAUSA;
            }
        });

        scene.setOnKeyPressed(e -> {

            // ESC controla a pausa e as instruções
            if (e.getCode() == KeyCode.ESCAPE) {

                if (estado == Estado.JOGO || estado == Estado.BOSS) {
                    pausar();

                } else if (estado == Estado.PAUSA) {
                    retomar();

                } else if (estado == Estado.COMO_JOGAR) {
                    estado = Estado.PAUSA;
                }

                return;
            }

            if (estado == Estado.MENU) {
                menu.teclaPressionada(e);

            } else if (estado == Estado.PAUSA
                    || estado == Estado.COMO_JOGAR) {
                // Não encaminha teclas ao jogo enquanto estiver pausado.

            } else if (estado == Estado.CENA) {

                if (e.getCode() == KeyCode.ENTER && !enterPressionado) {
                    enterPressionado = true;
                    enterDaCena = true;
                    cenaUm.avancar();

                    if (cenaUm.terminou()) {
                        estado = Estado.JOGO;
                    }
                }

            } else if (estado == Estado.CUTSCENE) {

                if (e.getCode() == KeyCode.ENTER && !enterPressionado) {
                    enterPressionado = true;
                    enterdaCutscene = true;
                    cutscene.avancar();
                }

            } else if (estado != Estado.GAME_OVER
                    && estado != Estado.VITORIA) {

                jogo.teclaPressionada(e);
            }
        });

        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                enterPressionado = false;

                if (enterDaCena) {
                    enterDaCena = false;
                    return;
                }

                if (enterdaCutscene) {
                    enterdaCutscene = false;
                    return;
                }
            }

            if (estado == Estado.JOGO || estado == Estado.BOSS) {
                jogo.teclaLiberada(e);
            }
        });

        stage.setScene(scene);
        stage.show();
        stage.setMaximized(true);

        scene.widthProperty().addListener((o, a, b) ->
                jogo.atualizarDimensoes(canvas.getWidth(), canvas.getHeight()));

        scene.heightProperty().addListener((o, a, b) ->
                jogo.atualizarDimensoes(canvas.getWidth(), canvas.getHeight()));
    }

    private void aoJogar() {
        if (Salvamento.existe() && jogo.continuarDoSalvamento()) {
            estado = jogo.estaNoBoss() ? Estado.BOSS : Estado.JOGO;
        } else {
            estado = Estado.CENA;
        }
    }

    private void aoNovoJogo() {
        Salvamento.apagar();
        estado = Estado.CENA;
    }

    private void pausar() {
        estadoAntesDaPausa = estado;
        jogo.soltarTeclas();       // ninguém continua andando ao voltar
        jogo.persistir();          // pausar também salva o progresso
        estado = Estado.PAUSA;
    }

    private void retomar() {
        estado = estadoAntesDaPausa; // volta exatamente para a mesma fase
    }

    // chamado ao fechar o programa normalmente (X da janela, Sair, Platform.exit)
    @Override
    public void stop() {
        if (jogo != null && (estado == Estado.JOGO || estado == Estado.BOSS || estado == Estado.PAUSA
                || estado == Estado.GAME_OVER || estado == Estado.CUTSCENE)) {
            jogo.persistir();
        }
    }

    public static void main(String[] args) {
        launch();
    }

    private void desenharComoJogar(
            GraphicsContext g, double largura, double altura) {

        g.drawImage(imagemComoJogar, 0, 0, largura, altura);
    }

    private void voltarAoMenu() {
        jogo.soltarTeclas();
        jogo.persistir();
        estado = Estado.MENU;
    }

    private void atualizarMusica() {
        if (estado != ultimoEstadoAudio) {
            if (estado == Estado.MENU) {
                audio.tocarMusica("/audio/musicas/menuMusic.mp3");
            } else {
                audio.pararMusica();
            }

            ultimoEstadoAudio = estado;
        }
    }

    private void tocarSomBotao() {
        audio.tocarEfeito();
    }

    private void tocarSomHover() {
        audio.tocarHover();
    }
}