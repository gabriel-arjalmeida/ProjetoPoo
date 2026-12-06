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
    private Adam adam;
    private Dialogo dialogoAdam;
    private Image IMGmapa;
    private Image IMGKlaus;
    private Image klausDialogo;
    private Image ilzaDialogo;
    private Image adamDialogo;

    private boolean conversando = false;
    private boolean ePressionado = false;

    private ArrayList<ObjetoJogo> objetos = new ArrayList<>();
    private ArrayList<Movivel> movemComCenario = new ArrayList<>();
    private ArrayList<Pocao> inventario = new ArrayList<>();
    private final List<HitBox> hitboxes = new ArrayList<>();



    public void inicializar(int largura, int altura){
        //inicializar variaveis e objetos
        this.altura = altura;
        this.largura = largura;
        try{
            klausDialogo = new Image(getClass().getResourceAsStream("/imagens/KlausDialogo.png"));
            adamDialogo = new Image(getClass().getResourceAsStream("/imagens/AdamDialogo.png"));
            ilzaDialogo = new Image(getClass().getResourceAsStream("/imagens/ilzaDialogo.png"));

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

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

        cenario = new Cena(0,0,1.4,1.4,IMGmapa.getWidth(),IMGmapa.getHeight(),altura,largura,IMGmapa);
        klaus = new Klaus(890,560,0.7,0.7,128,128,altura,largura,30,100,IMGKlaus);
        adam = new Adam(1500,871,1.4,1.4,50,50,altura,largura);

        dialogoAdam = Dialogo.carregar("/imagens/FalasCena2.json")
                .comCaixas(adamDialogo, klausDialogo, ilzaDialogo);



        /*
         Adiciona klaus e cenario em objetos.
        */
        objetos.add(cenario);
        objetos.add(klaus);
        objetos.add(adam);

        //Adiciona objetos que movem juntamente com a cena a lista
        movemComCenario.add(cenario);
        movemComCenario.add(adam);

        //objetos.add(ilza);


        /*
        Adiciona itens ao inventario
         */

        inventario.add(new PocaoVida());

        //HitBox Casa
        hitboxes.add(new HitBox(636, 156, 1.4,1.4, 541, 235, altura, largura));
        hitboxes.add(new HitBox(636, 389, 1.4, 1.4, 214, 99, altura, largura));
        hitboxes.add(new HitBox(959, 389, 1.4, 1.4, 218, 99, altura, largura));

        // Retângulos
        hitboxes.add(new HitBox(80, 640, 1.4, 1.4, 209, 125, altura, largura));
        hitboxes.add(new HitBox(0, 375, 1.4, 1.4, 82, 306, altura, largura));
        hitboxes.add(new HitBox(337, 709, 1.4, 1.4, 307, 128, altura, largura));
        hitboxes.add(new HitBox(311, 377, 1.4, 1.4, 269, 108, altura, largura));
        hitboxes.add(new HitBox(332, 1311, 1.4, 1.4, 428, 159, altura, largura));
        hitboxes.add(new HitBox(0, 1261, 1.4, 1.4, 299, 165, altura, largura));
        hitboxes.add(new HitBox(775, 1590, 1.4, 1.4, 573, 136, altura, largura));
        hitboxes.add(new HitBox(1425, 1463, 1.4, 1.4, 315, 103, altura, largura));
        hitboxes.add(new HitBox(1970, 1448, 1.4, 1.4, 265, 108, altura, largura));
        hitboxes.add(new HitBox(2302, 1574, 1.4, 1.4, 709, 134, altura, largura));
        hitboxes.add(new HitBox(1244, 444, 1.4, 1.4, 27, 50, altura, largura));

// Elipses (retângulo que cobre a elipse inteira)
        hitboxes.add(new HitBox(375, 519, 1.4, 1.4, 182, 180, altura, largura));
        hitboxes.add(new HitBox(419, 72, 1.4, 1.4, 98, 82, altura, largura));
        hitboxes.add(new HitBox(419, 984, 1.4, 1.4, 156, 178, altura, largura));
        hitboxes.add(new HitBox(370, 1060, 1.4, 1.4, 76, 86, altura, largura));
        hitboxes.add(new HitBox(865, 1260, 1.4, 1.4, 120, 122, altura, largura));
        hitboxes.add(new HitBox(1470, 1234, 1.4, 1.4, 88, 114, altura, largura));
        hitboxes.add(new HitBox(2078, 1146, 1.4, 1.4, 126, 124, altura, largura));
        hitboxes.add(new HitBox(2044, 1567, 1.4, 1.4, 180, 158, altura, largura));
        hitboxes.add(new HitBox(1546, 245, 1.4, 1.4, 104, 108, altura, largura));
        hitboxes.add(new HitBox(1733, 411, 1.4, 1.4, 118, 100, altura, largura));
        hitboxes.add(new HitBox(1950, 765, 1.4, 1.4, 94, 90, altura, largura));
        hitboxes.add(new HitBox(2110, 836, 1.4, 1.4, 68, 56, altura, largura));
        hitboxes.add(new HitBox(1989, 609, 1.4, 1.4, 102, 80, altura, largura));
        hitboxes.add(new HitBox(1887, 627, 1.4, 1.4, 66, 64, altura, largura));
        hitboxes.add(new HitBox(2619, 536, 1.4, 1.4, 94, 112, altura, largura));
        hitboxes.add(new HitBox(2768, 588, 1.4, 1.4, 70, 60, altura, largura));
        hitboxes.add(new HitBox(2858, 425, 1.4, 1.4, 92, 112, altura, largura));
        hitboxes.add(new HitBox(1950, 563, 1.4, 1.4, 66, 64, altura, largura));
        hitboxes.add(new HitBox(1431, 759, 1.4, 1.4, 80, 64, altura, largura));
        hitboxes.add(new HitBox(1476, 1567, 1.4, 1.4, 162, 168, altura, largura));

// Polylines (retângulo que cobre a forma inteira)
        //ESTA FALTANDO AS QUE FICA PERTO DA CASA!!!!
        hitboxes.add(new HitBox(1350, 1497, 1.4, 1.4, 77, 94, altura, largura));
        hitboxes.add(new HitBox(777, 1497, 1.4, 1.4, 24, 242, altura, largura));
        hitboxes.add(new HitBox(299, 1264, 1.4, 1.4, 32, 179, altura, largura));
        hitboxes.add(new HitBox(2239, 1489, 1.4, 1.4, 67, 182, altura, largura));


        //Retangulos do portal de pedra
        hitboxes.add(new HitBox(1893, 359, 1.4, 1.4, 120, 239, altura, largura));
        hitboxes.add(new HitBox(2016, 242, 1.4, 1.4, 88, 324, altura, largura));
        hitboxes.add(new HitBox(2107, 119, 1.4, 1.4, 110, 375, altura, largura));
        hitboxes.add(new HitBox(2218, 191, 1.4, 1.4, 265, 165, altura, largura));
        hitboxes.add(new HitBox(2218, 359, 1.4, 1.4, 70, 179, altura, largura));
        hitboxes.add(new HitBox(2134, 498, 1.4, 1.4, 88, 148, altura, largura));
        //portal para mudar mundo
        hitboxes.add(new HitBox(2288, 356, 1.4, 1.4, 147, 134, altura, largura));
        //
        hitboxes.add(new HitBox(2438, 362, 1.4, 1.4, 156, 165, altura, largura));
        hitboxes.add(new HitBox(2493, 518, 1.4, 1.4, 82, 125, altura, largura));
        hitboxes.add(new HitBox(2590, 191, 1.4, 1.4, 82, 375, altura, largura));
        hitboxes.add(new HitBox(2483, 74, 1.4, 1.4, 102, 284, altura, largura));
        hitboxes.add(new HitBox(2672, 237, 1.4, 1.4, 54, 128, altura, largura));
        hitboxes.add(new HitBox(2727, 347, 1.4, 1.4, 70, 148, altura, largura));
        hitboxes.add(new HitBox(2672, 347, 1.4, 1.4, 70, 148, altura, largura));
        //borda direita
        hitboxes.add(new HitBox(2531, 1121, 1.4, 1.4, 351, 125, altura, largura));
        hitboxes.add(new HitBox(2707, 942, 1.4, 1.4, 351, 74, altura, largura));
        hitboxes.add(new HitBox(2846, 670, 1.4, 1.4, 162, 125, altura, largura));
        hitboxes.add(new HitBox(2865, 1410, 1.4, 1.4, 105, 99, altura, largura));

        //portalzin la embaixo
        hitboxes.add(new HitBox(1740, 1455, 1.4, 1.4, 265, 108, altura, largura));





    }

    public void atualizar(){

        //logica que é chamada a cada frame
        //verifica a colisao com as bordas
        //atualiza os valores bools antes da movimentação



        // guarda as posições antes de mover
        double kx = klaus.getX(),    ky = klaus.getY();
        double cx = cenario.getX(),  cy = cenario.getY();

        for(Movivel m : movemComCenario) {
            m.verificarBorda();
        }
        if(direita){
            klaus.mover(Direcao.DIREITA);
            for(Movivel m : movemComCenario) {
                m.mover(Direcao.ESQUERDA);
            }
            klaus.setDirecao(Direcao.DIREITA);
        }
        else if(esquerda){
            klaus.mover(Direcao.ESQUERDA);
            for(Movivel m : movemComCenario) {
                m.mover(Direcao.DIREITA);
            }
            klaus.setDirecao(Direcao.ESQUERDA);
        }
        else if(cima){
            klaus.mover(Direcao.CIMA);
            for(Movivel m : movemComCenario) {
                m.mover(Direcao.BAIXO);
            }
            klaus.setDirecao(Direcao.CIMA);
        }
        else if(baixo){
            klaus.mover(Direcao.BAIXO);
            for(Movivel m : movemComCenario) {
                m.mover(Direcao.CIMA);
            }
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
        for(Movivel m : movemComCenario) {
            m.verificarBorda();
        }

    }

    public void desenhar(GraphicsContext g){

        /*
        Desenha a lista objetos(Klaus e cenario)
         */
        for (ObjetoJogo o : objetos){
            o.desenhar(g);
        }
        if (conversando) {
            dialogoAdam.desenhar(g, largura, altura);
        } else if (pertoDoAdam()) {
            adam.desenharAviso(g);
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

        // durante a conversa, só o E funciona: passa para a próxima fala
        if (conversando) {
            if (e.getCode() == KeyCode.E && !ePressionado) {
                ePressionado = true;
                dialogoAdam.avancar();
                if (dialogoAdam.terminou()) {
                    conversando = false;   // acabou as falas, volta pro jogo
                }
            }
            return;
        }

        if (e.getCode() == KeyCode.W) cima = true;
        if (e.getCode() == KeyCode.S) baixo = true;
        if (e.getCode() == KeyCode.A) esquerda = true;
        if (e.getCode() == KeyCode.D) direita = true;

        if (e.getCode() == KeyCode.DIGIT1) usarPocao(0);
        if (e.getCode() == KeyCode.I) mostrarStatus();

        if (e.getCode() == KeyCode.E && pertoDoAdam()) {
            ePressionado = true;
            iniciarConversa();
            return;
        }
    }

    public void teclaLiberada(KeyEvent e) {
        if (e.getCode() == KeyCode.W) cima = false;
        if (e.getCode() == KeyCode.S) baixo = false;
        if (e.getCode() == KeyCode.A) esquerda = false;
        if (e.getCode() == KeyCode.D) direita = false;

        if (e.getCode() == KeyCode.E) ePressionado = false;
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
    private boolean pertoDoAdam() {
        double kx = klaus.getX() + klaus.getLargura() / 2;
        double ky = klaus.getY() + klaus.getAltura() / 2;
        double ax = adam.getX() + adam.getLargura() / 2;
        double ay = adam.getY() + adam.getAltura() / 2;
        return Math.hypot(kx - ax, ky - ay) <= 150;
    }
    private void iniciarConversa() {
        cima = baixo = esquerda = direita = false;
        dialogoAdam.reiniciar();
        conversando = true;
    }

}

