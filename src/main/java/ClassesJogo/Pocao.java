package ClassesJogo;

/*
Molde para todas as poções. Cada poção filha tem que escrever o propio efeito
 */

public abstract class Pocao {
    private String nome;
    private String descricao;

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

    public abstract void usar(Entidades alvo);
}
