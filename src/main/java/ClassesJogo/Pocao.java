package ClassesJogo;

/*
Molde para todas as poções. Cada poção filha tem que escrever o propio efeito
 */

import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.base.ObjetoJogo;
import com.example.projetopoo.entidades.Personagem;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.io.InputStream;

public class Pocao extends ObjetoJogo {
    private static final double TAMANHO = 48; // a imagem é 16x16, então fica ampliada 3x
    private static final String IMAGEM_PADRAO = "/imagens/animations/Adam_animations/itens/bigPoçãoVermelha.png";

    private String nome;
    private String descricao;
    private final Image imagem;
    private static final double AUMENTO_VIDA = 0.20; // +20% de vida máxima
    private static final double AUMENTO_DANO = 0.20; // +20% de dano

    public Pocao(String nome, String descricao) {
        this(nome, descricao, IMAGEM_PADRAO);
    }


    public Pocao(String nome, String descricao, String caminhoImagem) {
        super(0, 0, 0, 0, TAMANHO, TAMANHO);
        this.nome = nome;
        this.descricao = descricao;
        this.imagem = carregarImagem(caminhoImagem);
    }

    private static Image carregarImagem(String caminho) {
        InputStream entrada = Pocao.class.getResourceAsStream(caminho);
        if (entrada == null) {
            System.out.println("Imagem da poção não encontrada: " + caminho);
            return null;
        }
        // smooth = false: a ampliação mantém os pixels nítidos (pixel art), sem borrar
        return new Image(entrada, TAMANHO, TAMANHO, false, false);
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void usar(Personagem klaus, Personagem ilza) {
        klaus.aumentarVidaMaxima(klaus.getVidaMaxima() * AUMENTO_VIDA);
        ilza.aumentarVidaMaxima(ilza.getVidaMaxima() * AUMENTO_VIDA);
        klaus.setVida(klaus.getVidaMaxima());
        ilza.setVida(ilza.getVidaMaxima());

        // Aumento de dano dos dois.
        klaus.aumentarDano(AUMENTO_DANO);
        ilza.aumentarDano(AUMENTO_DANO);
    }

    // a poção não anda, mas o ObjetoJogo exige esse método
    @Override
    public void mover(Direcao direcao) {
    }

    // desenha a poção na posição (x, y) que estiver nela, que é a posição NA TELA
    @Override
    public void desenhar(GraphicsContext g) {
        if (imagem == null) return;
        g.drawImage(imagem, getX(), getY(), getLargura(), getAltura());
    }

}