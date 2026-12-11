package com.example.projetopoo;

import ClassesJogo.Entidades;

public abstract class Golem extends Entidades {

    private  double mundoX;
    private  double mundoY;

    private boolean derrotado = false;

    // quão perto do alinhamento no X conta como "alinhado"
    private static final double TOLERANCIA_ALINHAMENTO = 8;



    private Direcao direcao = Direcao.BAIXO;

    public Golem(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela, int vida, int vidaMaxima) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela, vida, vidaMaxima);
        this.mundoX = x;
        this.mundoY = y;
    }


    //cada golem decide como receber
    public abstract void receberDano(int dano);

    public void receberDanoDeFogo(int dano) {
        receberDano(dano);          // por padrão, fogo é dano comum
    }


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

    //distância do centro do golem até um ponto do mundo
    public double distanciaAte(double alvoX, double alvoY){
        return Math.hypot(alvoX - getCentroMundoX(), alvoY - getCentroMundoY());
    }


    //Anda um passo em direção ao alvo se andou devolve um true
    public boolean perseguir(double alvoX, double alvoY) {
        if (isDerrotado()) return false;

        double dx = alvoX - getCentroMundoX();
        double dy = alvoY - getCentroMundoY();
        double dist = distanciaAte(alvoX, alvoY);   // Pitágoras

        // fora do alcance de visão ou perto ele fica parado
        if (dist > getRaioDetecao() || dist <= getDistaciaParada()) return false;

        andar(escolherDirecao(dx, dy));
        return true;
    }

    //alinha primero o X e depois anda no Y
    private Direcao escolherDirecao(double dx, double dy) {
        if (Math.abs(dx) > TOLERANCIA_ALINHAMENTO) {
            return dx > 0 ? Direcao.DIREITA : Direcao.ESQUERDA;
        }
        return dy > 0 ? Direcao.BAIXO : Direcao.CIMA;
    }

    //mover do klaus
    private void andar(Direcao d) {
        direcao = d;
        switch (d) {
            case DIREITA:
                mundoX += getVelx();
                break;
            case ESQUERDA:
                mundoX -= getVelx();
                break;
            case CIMA:
                mundoY -= getVely();
                break;
            case BAIXO:
                mundoY += getVely();
                break;
        }
    }


    protected void derrotar(){
        derrotado = true;
    }

    public boolean isDerrotado(){
        return derrotado;
    }

    private double getCentroMundoX() { return mundoX + getLargura() / 2; }
    private double getCentroMundoY() { return mundoY + getAltura() / 2; }

    // cada golem pode sobrescrever
    public double getRaioDetecao(){return 900;}
    public double getDistaciaParada(){return 180;} //o golem tem que para a essa distancia do centrod okalus

    public double getMundoX() {return mundoX;}

    public double getMundoY() {return mundoY;}

    public Direcao getDirecao() {return direcao;}

    public void atualizarAnimacao(boolean andou) {
    }
}
