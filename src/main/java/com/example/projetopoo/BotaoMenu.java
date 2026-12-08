package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;

public class BotaoMenu {
    private double x, y, altura, largura;
    private Runnable acao;
    private boolean selecionado;


    public BotaoMenu(double x, double y, double altura, double largura, Runnable acao) {
        this.x = x;
        this.y = y;
        this.altura = altura;
        this.largura = largura;
        this.acao = acao;
    }

    public boolean dentroBotao(double cliqueX, double cliqueY) {
        return cliqueX >= x && cliqueX <= x + largura
                && cliqueY >= y && cliqueY <= y + altura;
    }

    /*public void desenharBorda(GraphicsContext g,)
}*/
}
