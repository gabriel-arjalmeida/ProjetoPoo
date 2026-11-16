package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;

public class Jogo {

    private int largura;
    private int altura;
    private boolean cima, baixo, esquerda, direita;

    private Klaus klaus;
    private Ilza ilza;

    public void inicializar(int largura, int altura){
        //inicializar variaveis e objetos
        this.altura = altura;
        this.largura = largura;


        klaus = new Klaus(50,50,0.7,0.7,20,20);
        ilza = new Ilza(50,50,0.7,0.7,20,20);

    }

    public void atualizar(){
        // logica que é chamada a cada frame
        if(direita){
            klaus.mover("direita");
        }
        if(esquerda){
            klaus.mover("esquerda");
        }
        if(cima){
            klaus.mover("cima");
        }
        if(baixo){
            klaus.mover("baixo");
        }
    }


    public void desenhar(GraphicsContext g){
        //fundo
        g.setFill(Color.GREEN);
        g.fillRect(0,0,largura,altura);

        klaus.desenhar(g);

        ilza.desenhar(g);


    }
    public void teclaPressionada(KeyEvent e) {
        if (e.getCode() == KeyCode.W) cima = true;
        if (e.getCode() == KeyCode.S) baixo = true;
        if (e.getCode() == KeyCode.A) esquerda = true;
        if (e.getCode() == KeyCode.D) direita = true;
    }

    public void teclaLiberada(KeyEvent e) {
        if (e.getCode() == KeyCode.W) cima = false;
        if (e.getCode() == KeyCode.S) baixo = false;
        if (e.getCode() == KeyCode.A) esquerda = false;
        if (e.getCode() == KeyCode.D) direita = false;
    }

}

