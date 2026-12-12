package com.example.projetopoo.entidades.itens;

import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.entidades.Personagem;
import com.example.projetopoo.entidades.golems.Golem;
import com.example.projetopoo.mundo.HitBox;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

public class Ataque extends HitBox {
    //private final TipoAtaque ataque;
    private Image imagem;

    private final int dano;
    private final boolean fogo;
    private final boolean flecha;
    private Personagem dono;

    public Ataque(double x, double y, double velx, double vely, double largura, double altura,
                  double alturaTela, double larguraTela, int dano, boolean fogo) {
        this(x, y, velx, vely, largura, altura, alturaTela, larguraTela, dano, fogo, false);
    }

    public Ataque(double x, double y, double velx, double vely, double largura, double altura,
                  double alturaTela, double larguraTela, int dano, boolean fogo, boolean flecha) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
        this.dano = dano;
        this.fogo = fogo;
        this.flecha = flecha;
    }

    public int getDano() {
        return dano;
    }

    public boolean isFogo() {
        return fogo;
    }

    public Personagem getDono() {
        return dono;
    }

    public void setDono(Personagem dono) {
        this.dono = dono;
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
        double cx = getX() + getLargura() / 2;
        double cy = getY() + getAltura() / 2;
        double norma = Math.hypot(getVelx(), getVely());
        double dx = norma == 0 ? 1 : getVelx() / norma;
        double dy = norma == 0 ? 0 : getVely() / norma;

        g.save();
        if (flecha) {
            desenharFlecha(g, cx, cy, dx, dy);
        } else if (fogo) {
            desenharFogo(g, cx, cy, dx, dy);
        } else {
            desenharBola(g, cx, cy);
        }
        g.restore();
    }

    private void desenharFlecha(GraphicsContext g, double cx, double cy, double dx, double dy) {
        double comprimento = getLargura() * 3;
        g.setStroke(Color.WHITE);
        g.setLineWidth(3);
        g.strokeLine(cx - dx * comprimento / 2, cy - dy * comprimento / 2,
                cx + dx * comprimento / 2, cy + dy * comprimento / 2);
    }

    private void desenharBola(GraphicsContext g, double cx, double cy) {
        double raio = getLargura() * 0.7;
        g.setFill(Color.WHITE);
        g.fillOval(cx - raio, cy - raio, raio * 2, raio * 2);
    }

    private void desenharFogo(GraphicsContext g, double cx, double cy, double dx, double dy) {
        double raio = getLargura() * 0.9;
        Color externa = Color.rgb(255, 90, 0);
        Color meio = Color.rgb(255, 170, 30);
        Color nucleo = Color.rgb(255, 245, 160);

        for (int i = 5; i >= 1; i--) {
            double recuo = i * raio * 0.55;
            double r = raio * (1 - i * 0.14);
            g.setFill(Color.color(externa.getRed(), externa.getGreen(), externa.getBlue(), 0.40 - i * 0.06));
            g.fillOval(cx - dx * recuo - r, cy - dy * recuo - r, r * 2, r * 2);
        }

        g.setFill(new RadialGradient(0, 0, cx, cy, raio * 1.5, false, CycleMethod.NO_CYCLE,
                new Stop(0, nucleo), new Stop(0.35, meio), new Stop(0.7, externa),
                new Stop(1, Color.color(externa.getRed(), externa.getGreen(), externa.getBlue(), 0))));
        g.fillOval(cx - raio * 1.5, cy - raio * 1.5, raio * 3, raio * 3);
    }
}