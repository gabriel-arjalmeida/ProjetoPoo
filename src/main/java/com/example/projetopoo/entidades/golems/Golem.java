package com.example.projetopoo.entidades.golems;

import ClassesJogo.Entidades;
import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.mundo.Cena;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import com.example.projetopoo.entidades.Personagem;

public abstract class Golem extends Entidades {

    private  double mundoX;
    private  double mundoY;

    private boolean derrotado = false;
    private long instanteDerrota = 0;

    // quão perto do alinhamento no X conta como "alinhado"
    private static final double TOLERANCIA_ALINHAMENTO = 8;

    private static final long COOLDOWN_ATAQUE_NS = 1_500_000_000L;
    private long ultimoAtaque = 0;
    private static final long PREPARO_ATAQUE_NS = 600_000_000L;
    private static final long FIM_ATAQUE_NS = 300_000_000L;
    private long inicioAtaque = 0;
    private boolean atacando = false;
    private boolean impactoFeito = false;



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
        if (isDerrotado() || atacando) return false;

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


    public void derrotar(){
        derrotado = true;
        instanteDerrota = System.nanoTime();
    }

    public boolean isDerrotado(){
        return derrotado;
    }

    public boolean derrotadoHa(long ns) {
        return derrotado && System.nanoTime() - instanteDerrota >= ns;
    }

    private double getCentroMundoX() { return mundoX + getLargura() / 2; }
    private double getCentroMundoY() { return mundoY + getAltura() / 2; }

    // cada golem pode sobrescrever
    public double getRaioDetecao(){return 900;}
    public double getDistaciaParada(){return 180;} //o golem tem que para a essa distancia do centrod okalus

    public double getAlcanceAtaque() { return 220; }
    public int getDanoAtaque() { return 10; }

    public boolean noAlcance(double alvoX, double alvoY) {
        return distanciaAte(alvoX, alvoY) <= getAlcanceAtaque();
    }

    public boolean podeIniciarAtaque() {
        return !isDerrotado() && !atacando
                && System.nanoTime() - ultimoAtaque >= COOLDOWN_ATAQUE_NS;
    }

    public void iniciarAtaque() {
        atacando = true;
        impactoFeito = false;
        inicioAtaque = System.nanoTime();
        ultimoAtaque = inicioAtaque;
    }

    public boolean isAtacando() { return atacando; }

    public boolean impactou() {
        if (!atacando) return false;
        if (isDerrotado()) {
            atacando = false;
            return false;
        }
        long t = System.nanoTime() - inicioAtaque;
        if (t >= PREPARO_ATAQUE_NS && !impactoFeito) {
            impactoFeito = true;
            return true;
        }
        if (t >= PREPARO_ATAQUE_NS + FIM_ATAQUE_NS) {
            atacando = false;
        }
        return false;
    }

    public void atacar(Entidades alvo) {
        if (alvo instanceof Personagem personagem) {
            personagem.receberDano(getDanoAtaque());
            return;
        }

        alvo.setVida(Math.max(alvo.getVida() - getDanoAtaque(), 0));
    }

    public void desenharAreaAtaque(GraphicsContext g) {
        if (!atacando || isDerrotado()) return;

        long t = System.nanoTime() - inicioAtaque;
        double progresso = Math.min(1.0, (double) t / PREPARO_ATAQUE_NS);
        double fade = t <= PREPARO_ATAQUE_NS ? 1.0
                : Math.max(0.0, 1.0 - (double) (t - PREPARO_ATAQUE_NS) / FIM_ATAQUE_NS);
        double cx = getX() + getLargura() / 2;
        double cy = getY() + getAltura() / 2;
        double raio = getAlcanceAtaque();

        g.save();
        g.setFill(Color.rgb(128, 128, 128, 0.30 * fade));
        g.fillOval(cx - raio * progresso, cy - raio * progresso, raio * 2 * progresso, raio * 2 * progresso);
        g.setStroke(Color.rgb(170, 170, 170, 0.9 * fade));
        g.setLineWidth(4);
        g.strokeOval(cx - raio, cy - raio, raio * 2, raio * 2);
        g.restore();
    }

    public double getMundoX() {return mundoX;}

    public double getMundoY() {return mundoY;}

    public Direcao getDirecao() {return direcao;}

    public void atualizarAnimacao(boolean andou) {
    }
}