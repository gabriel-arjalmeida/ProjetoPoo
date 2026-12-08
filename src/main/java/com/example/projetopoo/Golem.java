package com.example.projetopoo;

import ClassesJogo.Entidades;

public abstract class Golem extends Entidades {

    private final double mundoX;
    private final double mundoY;

    private boolean derrotado = false;

    public Golem(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela, int vida, int vidaMaxima) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela, vida, vidaMaxima);
        this.mundoX = x;
        this.mundoY = y;
    }

    // cada golem reage do seu jeito.
    public abstract void receberAtaque(TipoAtaque ataque);


    // Por enquanto o golem inteiro é atingível
    public boolean foiAtingido(double x, double y, double largura, double altura) {
        return mundoX < x + largura && mundoX + getLargura() > x
                && mundoY < y + altura  && mundoY + getAltura()  > y;
    }


    //calcula onde o golem aparece NA TELA a partir da posição da câmera
    public void acompanharCena(Cena cena){
        setX(mundoX + cena.getX());
        setY(mundoY + cena.getY());
        //tela = mapa + deslocamento
    }

    protected void derrotar(){
        derrotado = true;
    }

    public boolean isDerrotado(){
        return derrotado;
    }

}
