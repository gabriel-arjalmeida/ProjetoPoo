package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import ClassesJogo.Pocao;
import ClassesJogo.PocaoVida;
import java.util.ArrayList;
import java.util.List;


public class Jogo {

    private int largura;
    private int altura;
    private boolean cima, baixo, esquerda, direita;



    private Klaus klaus;
    private Ilza ilza;
    private Cena cenario;
    private Image IMGmapa;
    private Image IMGKlaus;

    private ArrayList<ObjetoJogo> objetos = new ArrayList<>();
    private ArrayList<Pocao> inventario = new ArrayList<>();
    private final List<HitBox> hitboxes = new ArrayList<>();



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

        cenario = new Cena(0,0,0.7,0.7,IMGmapa.getWidth(),IMGmapa.getHeight(),altura,largura,IMGmapa);
        klaus = new Klaus(890,560,0.7,0.7,100,100,altura,largura,30,100,IMGKlaus);


        /*
         Adiciona klaus e cenario em objetos.
        */
        objetos.add(cenario);
        objetos.add(klaus);
        //objetos.add(ilza);


        /*
        Adiciona itens ao inventario
         */

        inventario.add(new PocaoVida());

        hitboxes.add(new HitBox(639, 91, 0.7, 0.7, 540, 397, altura, largura));

    }

    public void atualizar(){

        //logica que é chamada a cada frame
        //verifica a colisao com as bordas
        //atualiza os valores bools antes da movimentação



        // guarda as posições antes de mover
        double kx = klaus.getX(),    ky = klaus.getY();
        double cx = cenario.getX(),  cy = cenario.getY();

        cenario.verificarBorda();
        if(direita){
            klaus.mover(Direcao.DIREITA);
            cenario.mover(Direcao.ESQUERDA);
        }
        else if(esquerda){
            klaus.mover(Direcao.ESQUERDA);
            cenario.mover(Direcao.DIREITA);
        }
        else if(cima){
            klaus.mover(Direcao.CIMA);
            cenario.mover(Direcao.BAIXO);
        }
        else if(baixo){
            klaus.mover(Direcao.BAIXO);
            cenario.mover(Direcao.CIMA);
        }

        // se encostou em alguma hitbox, volta tudo para onde estava
        if (colide()) {
            klaus.setX(kx);    klaus.setY(ky);
            cenario.setX(cx);  cenario.setY(cy);
        }

        //verifica a colisao com as bordas
        //atualiza os valores bool depois da movimentação
        cenario.verificarBorda();


    }

    public void desenhar(GraphicsContext g){

        /*
        Desenha a lista objetos(Klaus e cenario)
         */
        for (ObjetoJogo o : objetos){
            o.desenhar(g);
        }

    }

    private void usarPocao(int posicao){

        Pocao p = inventario.get(posicao);

        System.out.println(p.getNome());
        p.usar(klaus);
        mostrarStatus();
    }

    private void mostrarStatus(){
        // Serve somente para verificar a vida
        System.out.println("Vida: " + klaus.getVida());
    }

    public void teclaPressionada(KeyEvent e) {
        if (e.getCode() == KeyCode.W) cima = true;
        if (e.getCode() == KeyCode.S) baixo = true;
        if (e.getCode() == KeyCode.A) esquerda = true;
        if (e.getCode() == KeyCode.D) direita = true;


        //Teste da Poção de vida I printa no terminal e 1 cura a vida
        if (e.getCode() == KeyCode.DIGIT1) usarPocao(0);
        if (e.getCode() == KeyCode.I) mostrarStatus();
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
    private boolean colide() {
        double mundoX = klaus.getX() - cenario.getX();
        double mundoY = klaus.getY() - cenario.getY();

        for (HitBox h : hitboxes) {
            if (h.colide(mundoX, mundoY, klaus.getLargura(), klaus.getAltura())) {
                return true;
            }
        }
        return false;
    }

}

