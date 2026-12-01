package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public class Jogo {

    private int largura;
    private int altura;
    private boolean cima, baixo, esquerda, direita;



    private Klaus klaus;
    private Ilza ilza;
    private Cena cenario;
    private Image IMGmapa;
    private Image IMGKlaus;



    public void inicializar(int largura, int altura){
        //inicializar variaveis e objetos
        this.altura = altura;
        this.largura = largura;


        //ilza = new Ilza(50,50,1.2,1.2,20,20);
        try {
            IMGmapa = new Image(getClass().getResourceAsStream("/imagens/cenarioFloresta.png"));
        }catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
            try {
            IMGKlaus = new Image(getClass().getResourceAsStream("/imagens/Klaus.png"));
        }catch(IllegalArgumentException k){
            System.out.println(k.getMessage());
        }
        cenario = new Cena(0,0,2,2,IMGmapa.getWidth(),IMGmapa.getHeight(),IMGmapa,largura,altura);
        klaus = new Klaus(100,100,0.7,0.7,100,100,IMGKlaus);
    }

    public void atualizar(){
        // logica que é chamada a cada frame
        //verifica a colisao com as bordas
        //atualiza os valores bools antes da movimentação
        cenario.verificarBorda();
        if(direita){
            klaus.mover("direita");
            cenario.mover("esquerda");
        }
        if(esquerda){
            klaus.mover("esquerda");
            cenario.mover("direita");
        }
        if(cima){
            klaus.mover("cima");
            cenario.mover("baixo");
        }
        if(baixo){
            klaus.mover("baixo");
            cenario.mover("cima");
        }
        //verifica a colisao com as bordas
        //atualiza os valores bool depois da movimentação
        cenario.verificarBorda();
    }


    public void desenhar(GraphicsContext g){


        cenario.desenhar(g);
        klaus.desenhar(g);

        //ilza.desenhar(g);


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
    public void atualizarDimensoes(double largura, double altura) {
        this.largura = (int) largura;
        this.altura = (int) altura;

        cenario.setLarguraTela(largura);
        cenario.setAlturaTela(altura);
    }

}

