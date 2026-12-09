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
    private enum Estado { MENU, CENA, JOGO }
    private Estado estado = Estado.MENU;

    //bebes, eu adicionei isso aqui para não atrapalhar a lógica de vcs
    // só coloquei a cena inicial
    private CenaUm cenaUm;
    private Menu menu;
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

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double w = canvas.getWidth();
                double h = canvas.getHeight();
                g.clearRect(0, 0, w, h);
                if (estado == Estado.MENU) {
                    menu.desenhar(g, w, h);
                } else if (estado == Estado.CENA) {
                    cenaUm.desenhar(g, w, h, now);
                } else {
                    jogo.atualizar();
                    jogo.desenhar(g);
                }
            }
        }.start();

        Scene scene = new Scene(new Group(canvas));
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());

        scene.setOnMouseMoved(e -> {
            if (estado == Estado.MENU) {
                menu.mouseMovido(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
            }
        });

        scene.setOnMouseClicked(e -> {
            if (estado == Estado.MENU) {
                menu.mouseClicado(e.getX(), e.getY(), canvas.getWidth(), canvas.getHeight());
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
            } else {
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
            }
            if (estado == Estado.JOGO) {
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