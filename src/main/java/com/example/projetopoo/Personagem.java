
package com.example.projetopoo;

import ClassesJogo.Entidades;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public abstract class Personagem extends Entidades {

    protected Direcao direcao = Direcao.BAIXO;
    protected final AnimacaoSprite andar;

    public Personagem(
            double x, double y,
            double velx, double vely,
            double largura, double altura,
            double alturaTela, double larguraTela,
            int vida, int vidaMaxima,
            int quadros, double duracaoCiclo
    ) {
        super(
            x, y, velx, vely,
            largura, altura,
            alturaTela, larguraTela,
            vida, vidaMaxima
        );

        andar = new AnimacaoSprite(quadros, duracaoCiclo);
    }

    // Movimentação comum
    @Override
    public void mover(Direcao direcao) {
        switch (direcao) {
            case DIREITA:
                setX(getX() + getVelx());
                break;

            case ESQUERDA:
                setX(getX() - getVelx());
                break;

            case CIMA:
                setY(getY() - getVely());
                break;

            case BAIXO:
                setY(getY() + getVely());
                break;
        }
    }

    // Animação básica de movimento
    public void atualizarAnimacao(boolean andando) {
        andar.atualizar(andando);
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public void setDirecao(Direcao direcao) {
        this.direcao = direcao;
    }

    // Método auxiliar para desenhar um quadro de uma spritesheet
    protected void desenharSprite(
            GraphicsContext g,
            Image imagem,
            int quadro,
            int linha,
            int frameW,
            int frameH,
            double x,
            double y,
            double largura,
            double altura
    ) {
        if (imagem == null) return;

        double sx = quadro * frameW;
        double sy = linha * frameH;

        g.drawImage(
            imagem,
            sx, sy, frameW, frameH,
            x, y, largura, altura
        );
    }

    // Cada personagem implementa seu próprio ataque
    public abstract Ataque disparar();

    // Cada personagem desenha seus próprios sprites
    @Override
    public abstract void desenhar(GraphicsContext g);


    public void aumentarVidaMaxima(double quantidade) {
        setVidaMaxima(getVidaMaxima() + quantidade);
        setVida(getVida() + quantidade);
    }
}
