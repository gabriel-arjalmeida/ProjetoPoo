package com.example.projetopoo;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;

public class MainAplication extends Application {
        private static final int LARGURA = 1920;
        private static final int ALTURA = 1080;
        Image cenario;
    @Override
    public void start(Stage stage) throws IOException {
        Canvas canvas = new Canvas(LARGURA,ALTURA);

        GraphicsContext  g = canvas.getGraphicsContext2D();

        Jogo jogo = new Jogo();
        jogo.inicializar(LARGURA,ALTURA);

        new AnimationTimer(){
            @Override
            public void handle(long now){
                jogo.atualizar();
                g.clearRect(0,0,LARGURA,ALTURA);
                jogo.desenhar(g);

            }
        }.start();
        Scene scene = new Scene(new Group(canvas));
        scene.setOnKeyPressed(jogo::teclaPressionada);
        scene.setOnKeyReleased(jogo::teclaLiberada);

        stage.setScene(scene);
        stage.show();
        stage.setMaximized(true);
        jogo.atualizarDimensoes(canvas.getWidth(),canvas.getHeight());

    }
    public static void main(String[] args) {
        launch();
    }
}
