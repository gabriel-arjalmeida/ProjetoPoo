package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;

import javafx.scene.paint.Color;

public class GolemDeFogo extends Golem{

    private static final double TAMANHO = 320;
    //private static final Color COR = Color.black;

    public GolemDeFogo(double mundoX, double mundoY, double alturaTela, double larguraTela) {
        super(mundoX, mundoY, 0, 0, TAMANHO, TAMANHO, alturaTela, larguraTela, 100, 100);
    }


    private static final double[][] RACHADURAS = {
            {0.40, 0.28, 0.20, 0.22},   // peito e n me pergunte os numeros
    };



    @Override
    public void mover(Direcao direcao) {
    }

    @Override
    public void receberAtaque(TipoAtaque ataque) {

        if (isDerrotado()) return;

        if (ataque == TipoAtaque.FOGO){
            System.out.println("O golem engoliu o fogo! ");
        }

        setVida(Math.max(getVida() - ataque.getDano(), 0));// pra vida n ficar negativa
        System.out.println("Golem vida: " + getVida() + "/" + getVidaMaxima());

        if (getVida() == 0){
            derrotar();
            System.out.println("O morreu pae! ");
        }
    }


    public void desenhar(GraphicsContext g) {
        if (isDerrotado()) return;   // quando cai, simplesmente some

        g.setFill(Color.CYAN);
        g.fillRect(getX(), getY(), getLargura(), getAltura());
    }

}
