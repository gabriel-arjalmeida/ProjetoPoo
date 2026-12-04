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
            IMGKlaus = new Image(getClass().getResourceAsStream("/imagens/Klaus_animations/standard/walk.png"));
        }catch(IllegalArgumentException k){
            System.out.println(k.getMessage());
        }

        cenario = new Cena(0,0,0.7,0.7,IMGmapa.getWidth(),IMGmapa.getHeight(),altura,largura,IMGmapa);
        klaus = new Klaus(890,560,0.7,0.7,128,128,altura,largura,30,100,IMGKlaus);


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

        //HitBox Casa
        hitboxes.add(new HitBox(636, 156, 0.7, 0.7, 541, 235, altura, largura));
        hitboxes.add(new HitBox(636, 389, 0.7, 0.7, 214, 99, altura, largura));
        hitboxes.add(new HitBox(959, 389, 0.7, 0.7, 218, 99, altura, largura));

        // Retângulos
        hitboxes.add(new HitBox(80, 640, 0.7, 0.7, 209, 125, altura, largura));
        hitboxes.add(new HitBox(0, 375, 0.7, 0.7, 82, 306, altura, largura));
        hitboxes.add(new HitBox(337, 709, 0.7, 0.7, 307, 128, altura, largura));
        hitboxes.add(new HitBox(311, 377, 0.7, 0.7, 269, 108, altura, largura));
        hitboxes.add(new HitBox(332, 1311, 0.7, 0.7, 428, 159, altura, largura));
        hitboxes.add(new HitBox(0, 1261, 0.7, 0.7, 299, 165, altura, largura));
        hitboxes.add(new HitBox(775, 1590, 0.7, 0.7, 573, 136, altura, largura));
        hitboxes.add(new HitBox(1425, 1463, 0.7, 0.7, 315, 103, altura, largura));
        hitboxes.add(new HitBox(1970, 1448, 0.7, 0.7, 265, 108, altura, largura));
        hitboxes.add(new HitBox(2302, 1574, 0.7, 0.7, 709, 134, altura, largura));
        hitboxes.add(new HitBox(1244, 444, 0.7, 0.7, 27, 50, altura, largura));

// Elipses (retângulo que cobre a elipse inteira)
        hitboxes.add(new HitBox(375, 519, 0.7, 0.7, 182, 180, altura, largura));
        hitboxes.add(new HitBox(419, 72, 0.7, 0.7, 98, 82, altura, largura));
        hitboxes.add(new HitBox(419, 984, 0.7, 0.7, 156, 178, altura, largura));
        hitboxes.add(new HitBox(370, 1060, 0.7, 0.7, 76, 86, altura, largura));
        hitboxes.add(new HitBox(865, 1260, 0.7, 0.7, 120, 122, altura, largura));
        hitboxes.add(new HitBox(1470, 1234, 0.7, 0.7, 88, 114, altura, largura));
        hitboxes.add(new HitBox(2078, 1146, 0.7, 0.7, 126, 124, altura, largura));
        hitboxes.add(new HitBox(2044, 1567, 0.7, 0.7, 180, 158, altura, largura));
        hitboxes.add(new HitBox(1546, 245, 0.7, 0.7, 104, 108, altura, largura));
        hitboxes.add(new HitBox(1733, 411, 0.7, 0.7, 118, 100, altura, largura));
        hitboxes.add(new HitBox(1950, 765, 0.7, 0.7, 94, 90, altura, largura));
        hitboxes.add(new HitBox(2110, 836, 0.7, 0.7, 68, 56, altura, largura));
        hitboxes.add(new HitBox(1989, 609, 0.7, 0.7, 102, 80, altura, largura));
        hitboxes.add(new HitBox(1887, 627, 0.7, 0.7, 66, 64, altura, largura));
        hitboxes.add(new HitBox(2619, 536, 0.7, 0.7, 94, 112, altura, largura));
        hitboxes.add(new HitBox(2768, 588, 0.7, 0.7, 70, 60, altura, largura));
        hitboxes.add(new HitBox(2858, 425, 0.7, 0.7, 92, 112, altura, largura));
        hitboxes.add(new HitBox(1950, 563, 0.7, 0.7, 66, 64, altura, largura));
        hitboxes.add(new HitBox(1431, 759, 0.7, 0.7, 80, 64, altura, largura));
        hitboxes.add(new HitBox(1476, 1567, 0.7, 0.7, 162, 168, altura, largura));

// Polylines (retângulo que cobre a forma inteira)
        //ESTA FALTANDO AS QUE FICA PERTO DA CASA!!!!
        hitboxes.add(new HitBox(1350, 1497, 0.7, 0.7, 77, 94, altura, largura));
        hitboxes.add(new HitBox(777, 1497, 0.7, 0.7, 24, 242, altura, largura));
        hitboxes.add(new HitBox(299, 1264, 0.7, 0.7, 32, 179, altura, largura));
        hitboxes.add(new HitBox(2239, 1489, 0.7, 0.7, 67, 182, altura, largura));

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
            klaus.setDirecao(Direcao.DIREITA);
        }
        else if(esquerda){
            klaus.mover(Direcao.ESQUERDA);
            cenario.mover(Direcao.DIREITA);
            klaus.setDirecao(Direcao.ESQUERDA);
        }
        else if(cima){
            klaus.mover(Direcao.CIMA);
            cenario.mover(Direcao.BAIXO);
            klaus.setDirecao(Direcao.CIMA);
        }
        else if(baixo){
            klaus.mover(Direcao.BAIXO);
            cenario.mover(Direcao.CIMA);
            klaus.setDirecao(Direcao.BAIXO);
        }

        // só anima se o personagem ou o cenário realmente se moveram
        boolean andou = klaus.getX() != kx || klaus.getY() != ky
                || cenario.getX() != cx || cenario.getY() != cy;
        klaus.atualizarAnimacao(andou);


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
        // Hitbox só dos pés do Klaus para n bugar o sprite com as hitbox
        double pesX = klaus.getX() + klaus.getLargura() * 0.30;
        double pesY = klaus.getY() + klaus.getAltura()  * 0.78;
        double pesLargura = klaus.getLargura() * 0.40;
        double pesAltura  = klaus.getAltura()  * 0.20;

        double mundoX = pesX - cenario.getX();
        double mundoY = pesY - cenario.getY();

        for (HitBox h : hitboxes) {
            if (h.colide(mundoX, mundoY, pesLargura, pesAltura)) {
                return true;
            }
        }
        return false;
    }

}

