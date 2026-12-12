package com.example.projetopoo;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;

public class MainAplication extends Application {
    private static final int LARGURA = 1920;
    private static final int ALTURA = 1080;

    // Em qual "tela" o programa está agora
    private enum Estado {
        MENU, CENA, JOGO, CUTSCENE, BOSS, GAME_OVER, VITORIA //amorecos, agora adicionei esses dois finais para serem as últimas telas
    }
    private Estado estado = Estado.MENU;

    //bebes, eu adicionei isso aqui para não atrapalhar a lógica de vcs
    // só coloquei a cena inicial
    private CenaUm cenaUm;
    private Menu menu;
    private GameOver gameOver;
    private Vitoria vitoria;
    private Cutscene cutscene;
    private boolean enterdaCutscene = false;
    private boolean enterPressionado = false;
    private boolean enterDaCena = false;

    @Override
    public void start(Stage stage) throws IOException {
        Canvas canvas = new Canvas(LARGURA, ALTURA);
        GraphicsContext g = canvas.getGraphicsContext2D();

        cenaUm = new CenaUm();

        menu = new Menu(() -> estado = Estado.CENA);

        Jogo jogo = new Jogo();
        jogo.inicializar(LARGURA, ALTURA);



        gameOver = new GameOver(() -> {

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

                if (estado == Estado.MENU) {
                    menu.desenhar(g, w, h);
                } else if (estado == Estado.GAME_OVER) {
                    gameOver.desenhar(g, w, h);
                } else if (estado == Estado.VITORIA) {
                    vitoria.desenhar(g, w, h);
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

                    if (jogo.fimDeJogo()) {
                        jogo.registrarMorte();
                        estado = Estado.GAME_OVER;
                    } else if (jogo.venceu()) {
                        estado = Estado.VITORIA;
                    }
                } else {
                    jogo.atualizar();
                    jogo.desenhar(g);

                    if (jogo.fimDeJogo()) {
                        jogo.registrarMorte();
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
                menu.mouseMovido(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            } else if (estado == Estado.GAME_OVER) {
                gameOver.mouseMovido(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            } else if (estado == Estado.VITORIA) {
                vitoria.mouseMovido(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            }
        });

        scene.setOnMouseClicked(e -> {
            if (estado == Estado.MENU) {
                menu.mouseClicado(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            } else if (estado == Estado.GAME_OVER) {
                gameOver.mouseClicado(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            } else if (estado == Estado.VITORIA) {
                vitoria.mouseClicado(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            }
        });

        scene.setOnKeyPressed(e -> {
            if (estado == Estado.CENA) {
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
            } else if (estado != Estado.GAME_OVER && estado != Estado.VITORIA) {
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

    public static void main(String[] args) {
        launch();
    }
}