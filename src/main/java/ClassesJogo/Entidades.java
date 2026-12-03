package ClassesJogo;

import com.example.projetopoo.ObjetoJogo;
import javafx.scene.canvas.GraphicsContext;

public abstract class Entidades extends ObjetoJogo {

    private int vida = 30;
    private int vidaMaxima = 100;



    public Entidades(double x, double y, double velx, double vely,
                     double largura, double altura) {
        super(x, y, velx, vely, largura, altura);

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
}
