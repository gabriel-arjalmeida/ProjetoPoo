package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Ataque extends HitBox {
    //private final TipoAtaque ataque;
    private Image imagem;

    private final int dano;
    private final boolean fogo;

    public Ataque(double x, double y, double velx, double vely, double largura, double altura,
                  double alturaTela, double larguraTela, int dano, boolean fogo) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
        this.dano = dano;
        this.fogo = fogo;
    }

    public int getDano() {
        return dano;
    }

    public boolean isFogo() {
        return fogo;
    }

    // entrega o dano ao golem; cada golem decide como reage (ex.: o de Fogo absorve o fogo)
    public void aplicarEm(Golem golem) {
        if (fogo) {
            golem.receberDanoDeFogo(dano);
        } else {
            golem.receberDano(dano);
        }
    }

    // Anda um passo na direção da velocidade. Chamar uma vez por quadro.
    public void atualizar() {
        setX(getX() + getVelx());
        setY(getY() + getVely());
    }

    @Override
    public void mover(Direcao direcao) {
        // A direção do tiro já está na velocidade (velx/vely), então o parâmetro não é usado
        atualizar();
    }

    // true quando o tiro saiu completamente da tela -> pode ser removido da lista
    public boolean saiuDaTela() {
        return getX() + getLargura() < 0 || getX() > getLarguraTela()
                || getY() + getAltura() < 0 || getY() > getAlturaTela();
    }

    @Override
    public void desenhar(GraphicsContext g) {
        g.setFill(Color.RED);
        g.fillOval(getX(), getY(), getLargura(), getAltura());
    }
}