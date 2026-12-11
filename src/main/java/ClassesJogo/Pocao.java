package ClassesJogo;

/*
Molde para todas as poções. Cada poção filha tem que escrever o propio efeito
 */

import com.example.projetopoo.Personagem;

public class Pocao {
    private String nome;
    private String descricao;
    private static final int CURA = 50;
    private static final double AUMENTO = 0.20;

    public Pocao(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void usar(Personagem klaus, Personagem ilza) {
        klaus.aumentarVidaMaxima(klaus.getVidaMaxima() * 0.20);
        ilza.aumentarVidaMaxima(ilza.getVidaMaxima() * 0.20);

        // Aumento de dano dos dois.
    }


}
