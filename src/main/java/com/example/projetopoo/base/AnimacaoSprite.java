package com.example.projetopoo.base;

public class AnimacaoSprite {
    private final int quadros; // É o numero de quadros que a animação tem

    private final long duracaoQuadros; // tempo de cada quadro, em nanossegundo sa merda

    private int quadroAtual = 0;
    private long ultimaTroca = 0;
    private boolean rodando = false;

    public AnimacaoSprite(int quadros, double duracaoCicloSeg) {
        this.quadros = quadros;
        this.duracaoQuadros = (long) (duracaoCicloSeg * 1_000_000_000L / quadros);
    }

    public void atualizar(boolean andando){
        long agora = System.nanoTime();

        if (!andando){
            // QUANDO ESTA PARADO VOLTA PRO PRIMEIRO QUADRO E ZERA O RELOGIO
            quadroAtual = 0;
            rodando = false;
            return;
        }

        if (!rodando){
            rodando = true;
            ultimaTroca = agora;
            return;
        }

        // avança quantos quadros o tempo pedir
        while (agora - ultimaTroca >= duracaoQuadros){
            quadroAtual = (quadroAtual + 1) % quadros;
            ultimaTroca += duracaoQuadros;
        }
    }

    public int getQuadro() {
        return quadroAtual;
    }
}
