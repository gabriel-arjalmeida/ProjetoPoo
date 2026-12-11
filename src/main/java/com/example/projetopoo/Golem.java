package com.example.projetopoo;

import ClassesJogo.Entidades;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Golem extends Entidades {

    private  double mundoX;
    private  double mundoY;

    private boolean derrotado = false;

    // quão perto do alinhamento no X conta como "alinhado"
    private static final double TOLERANCIA_ALINHAMENTO = 8;



    private Direcao direcao = Direcao.BAIXO;

    // ---------- ataque em area ----------
    // o golem para, avisa no chao (anel) e so depois da o golpe. Quem sair do anel a tempo nao apanha.
    private static final double ACHATAMENTO_ANEL = 0.75; // o anel e uma elipse (visao de cima do mapa)
    private static final long DURACAO_FLASH_MS = 250;

    // folha de ataque (16 quadros): 0-5 preparo (aviso), 6-15 golpe, onda e recuperacao
    private static final int QUADROS_PREPARO = 6;
    private static final int QUADROS_POS_ATAQUE = 10;
    private static final long DURACAO_POS_ATAQUE_MS = 1000; // tem que ser menor que o intervalo entre ataques

    private boolean preparando = false;
    private long inicioPreparo = 0;
    private long fimUltimoAtaque = 0;
    private long inicioImpacto = -DURACAO_FLASH_MS;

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
        if (isDerrotado() || isAtacando()) return false; // atacando (preparo ou recuperacao): fica parado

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


    // ---------- ataque: cada golem define os seus numeros ----------
    public abstract int getDanoAtaque();
    public abstract double getRaioAtaque();                 // raio horizontal do anel, em pixels
    protected abstract Color getCorAtaque();
    protected long getTempoPreparoMs()    { return 900; }   // tempo entre o aviso e o golpe
    protected long getIntervaloAtaqueMs() { return 2200; }  // descanso depois do golpe

    // chamado pelo Jogo a cada quadro. Os alvos estao em coordenadas de TELA, por isso recebe a cena.
    public void atualizarAtaque(Cena cena, Personagem... alvos) {
        if (isDerrotado()) {
            preparando = false;
            return;
        }
        long agora = System.currentTimeMillis();

        if (!preparando) {
            if (agora - fimUltimoAtaque < getIntervaloAtaqueMs()) return;   // ainda descansando
            for (Personagem p : alvos) {
                if (!p.isDerrotado() && estaNoAnel(p, cena)) {
                    preparando = true;
                    inicioPreparo = agora;
                    return;
                }
            }
            return;
        }

        if (agora - inicioPreparo >= getTempoPreparoMs()) {
            for (Personagem p : alvos) {
                if (estaNoAnel(p, cena) && p.receberDano(getDanoAtaque())) {
                    System.out.println(getClass().getSimpleName() + " acertou! Vida: " + p.getVida());
                }
            }
            preparando = false;
            fimUltimoAtaque = agora;
            inicioImpacto = agora;
        }
    }

    // quadro da folha de ataque que deve aparecer agora, ou -1 se o golem nao esta atacando.
    // Preparo: os quadros 0-5 passam durante o tempo de aviso. Depois do golpe: 6-15 em 1 segundo.
    protected int getQuadroAtaque() {
        if (isDerrotado()) return -1;
        long agora = System.currentTimeMillis();

        if (preparando) {
            double t = Math.min(0.999, (agora - inicioPreparo) / (double) getTempoPreparoMs());
            return (int) (t * QUADROS_PREPARO);
        }

        long decorrido = agora - inicioImpacto;
        if (decorrido >= 0 && decorrido < DURACAO_POS_ATAQUE_MS) {
            return QUADROS_PREPARO + (int) (decorrido * QUADROS_POS_ATAQUE / DURACAO_POS_ATAQUE_MS);
        }
        return -1;
    }

    protected boolean isAtacando() {
        return preparando || getQuadroAtaque() >= 0;
    }

    // o centro do personagem (tela -> mundo) esta dentro da elipse do golpe?
    private boolean estaNoAnel(Personagem p, Cena cena) {
        double px = p.getX() + p.getLargura() / 2 - cena.getX();
        double py = p.getY() + p.getAltura() / 2 - cena.getY();
        double dx = px - getCentroMundoX();
        double dy = py - getCentroMundoY();
        double rx = getRaioAtaque();
        double ry = rx * ACHATAMENTO_ANEL;
        return (dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) <= 1;
    }

    // anel no chao: cresce de dentro pra fora enquanto prepara e da um clarao quando acerta.
    // Chamar ANTES de desenhar o sprite (fica por baixo do golem).
    protected void desenharAtaque(GraphicsContext g) {
        if (isDerrotado()) return;
        long agora = System.currentTimeMillis();
        double cx = getX() + getLargura() / 2;
        double cy = getY() + getAltura() / 2;
        double rx = getRaioAtaque();
        double ry = rx * ACHATAMENTO_ANEL;
        Color cor = getCorAtaque();

        g.save();
        if (preparando) {
            double t = Math.min(1.0, (agora - inicioPreparo) / (double) getTempoPreparoMs());

            g.setFill(cor.deriveColor(0, 1, 1, 0.12 + 0.18 * t));
            g.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);

            g.setFill(cor.deriveColor(0, 1, 1, 0.35));
            g.fillOval(cx - rx * t, cy - ry * t, rx * t * 2, ry * t * 2);

            g.setStroke(cor.deriveColor(0, 1, 1, 0.9));
            g.setLineWidth(4);
            g.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);
        } else if (agora - inicioImpacto < DURACAO_FLASH_MS) {
            double f = 1.0 - (agora - inicioImpacto) / (double) DURACAO_FLASH_MS;
            g.setFill(cor.deriveColor(0, 1, 1.3, 0.55 * f));
            g.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);
        }
        g.restore();
    }

    // barra de vida em cima da cabeca. Chamar DEPOIS de desenhar o sprite.
    protected void desenharBarraDeVida(GraphicsContext g) {
        if (isDerrotado()) return;
        double larg = 200, alt = 10;
        double x = getX() + getLargura() / 2 - larg / 2;
        double y = getY() - 14;
        double pct = Math.max(0, Math.min(1, getVida() / getVidaMaxima()));

        g.save();
        g.setFill(Color.rgb(0, 0, 0, 0.65));
        g.fillRect(x - 2, y - 2, larg + 4, alt + 4);
        g.setFill(Color.CRIMSON);
        g.fillRect(x, y, larg * pct, alt);
        g.restore();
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