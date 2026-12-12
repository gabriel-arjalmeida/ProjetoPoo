package com.example.projetopoo.entidades;

import ClassesJogo.Entidades;
import com.example.projetopoo.base.AnimacaoSprite;
import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.entidades.itens.Ataque;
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

    // Metodo auxiliar, desenha um quadro de um spritesheet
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


    // ---------- dano recebido ----------
    // depois de apanhar, o personagem fica um tempo sem poder apanhar de novo
    private static final long INVULNERAVEL_MS = 800;
    private long invulneravelAte = 0;

    // tira vida. Devolve true se o dano valeu (false = ja estava no tempo de protecao ou derrotado)
    public boolean receberDano(int dano) {
        long agora = System.currentTimeMillis();
        if (isDerrotado() || agora < invulneravelAte) return false;

        setVida(Math.max(getVida() - dano, 0)); // vida nao fica negativa
        invulneravelAte = agora + INVULNERAVEL_MS;
        return true;
    }

    private double bonusDano = 0; // 0.20 = +20%

    public void aumentarDano(double fracao) {
        bonusDano += fracao;
    }

    public double getBonusDano() {
        return bonusDano;
    }

    // aplica o bônus ao dano base de um ataque
    protected int comBonus(int danoBase) {
        return (int) Math.round(danoBase * (1 + bonusDano));
    }


    public boolean isDerrotado() {
        return getVida() <= 0;
    }

    public void aumentarVidaMaxima(double quantidade) {
        setVidaMaxima(getVidaMaxima() + quantidade);
        setVida(getVida() + quantidade);
    }
}