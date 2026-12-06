package ClassesJogo;

import com.example.projetopoo.Direcao;
import com.example.projetopoo.Movivel;
import com.example.projetopoo.ObjetoJogo;
import javafx.scene.canvas.GraphicsContext;

public abstract class Entidades extends Movivel {

    private int vida = 30;
    private int vidaMaxima = 100;


    public Entidades(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela, int vida, int vidaMaxima) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
        this.vida = vida;
        this.vidaMaxima = vidaMaxima;
    }



    public void curar(int quantidade){
        vida = Math.min(vida + quantidade, vidaMaxima);

        // Math.min garante que a vida n passe de 100 quando for curada

    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public void setVidaMaxima(int vidaMaxima) {
        this.vidaMaxima = vidaMaxima;
    }

    @Override
    public void mover(Direcao direcao) {
        super.mover(direcao);
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }
}
