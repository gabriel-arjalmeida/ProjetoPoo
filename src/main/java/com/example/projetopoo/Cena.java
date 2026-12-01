package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


public class Cena extends ObjetoJogo{
    private Image mapa;
    private boolean atingiuBordaEsquerda = false;
    private boolean atingiuBordaDireita = false;
    private boolean atingiuBordaCima = false;
    private boolean atingiuBordaBaixo = false;
    private double larguraTela;
    private double alturaTela;

    public Cena(double x, double y, double velx, double vely, double largura, double altura,Image mapa,double larguraTela,double alturaTela) {
        super(x, y, velx, vely, largura, altura);
        this.mapa = mapa;
        this.larguraTela = larguraTela;
        this.alturaTela = alturaTela;
        System.out.println("Recebido no construtor: " + largura);
        System.out.println("Armazenado após super: " + getLargura());
    }

    public double getLarguraTela() {
        return larguraTela;
    }

    public void setLarguraTela(double larguraTela) {
        this.larguraTela = larguraTela;
    }

    public double getAlturaTela() {
        return alturaTela;
    }

    public void setAlturaTela(double alturaTela) {
        this.alturaTela = alturaTela;
    }

    @Override
    public double getX() {
        return super.getX();
    }

    @Override
    public void setX(double x) {
        super.setX(x);
    }

    @Override
    public double getY() {
        return super.getY();
    }

    @Override
    public void setY(double y) {
        super.setY(y);
    }

    @Override
    public double getVelx() {
        return super.getVelx();
    }

    @Override
    public void setVelx(double velx) {
        super.setVelx(velx);
    }

    @Override
    public double getVely() {
        return super.getVely();
    }

    @Override
    public void setVely(double vely) {
        super.setVely(vely);
    }

    @Override
    public double getLargura() {
        return super.getLargura();
    }

    @Override
    public void setLargura(double largura) {
        super.setLargura(largura);
    }

    @Override
    public double getAltura() {
        return super.getAltura();
    }

    @Override
    public void setAltura(double altura) {
        super.setAltura(altura);
    }
    /*@Override
    public void mover(String direcao) {

        if (!atingiuBordaEsquerda && direcao.equals("esquerda"))
            setX(getX() - getVelx());

        if (!atingiuBordaDireita && direcao.equals("direita"))
            setX(getX() + getVelx());

        if (!atingiuBordaCima && direcao.equals("cima"))
            setY(getY() - getVely());

        if (!atingiuBordaBaixo && direcao.equals("baixo"))
            setY(getY() + getVely());
    }*/
    @Override
    public void mover(Direcao direcao) {

        // Cenário se movimentando para a esquerda
        if (!atingiuBordaDireita && direcao == Direcao.ESQUERDA)
            setX(getX() - getVelx());

        // Cenário se movimentando para a direita
        if (!atingiuBordaEsquerda && direcao == Direcao.DIREITA)
            setX(getX() + getVelx());

        // Cenário se movimentando para cima
        if (!atingiuBordaBaixo && direcao == Direcao.CIMA)
            setY(getY() - getVely());

        // Cenário se movimentando para baixo
        if (!atingiuBordaCima && direcao == Direcao.BAIXO)
            setY(getY() + getVely());
    }
    public void verificarBorda() {

        // Borda direita do cenário
        atingiuBordaDireita = getX() + getLargura() <= larguraTela;

        // Borda esquerda do cenário
        atingiuBordaEsquerda = getX() >= 0;

        // Borda superior do cenário
        atingiuBordaCima = getY() >= 0;

        // Borda inferior do cenário
        atingiuBordaBaixo = getY() + getAltura() <= alturaTela;

    }



    @Override
    public void desenhar(GraphicsContext g) {
        g.drawImage(mapa,getX(),getY());
    }
}
