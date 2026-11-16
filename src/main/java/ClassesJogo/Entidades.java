package ClassesJogo;

import com.example.projetopoo.ObjetoJogo;
import javafx.scene.canvas.GraphicsContext;

public abstract class Entidades extends ObjetoJogo {
    public Entidades(double x, double y, double velx, double vely,
                     double largura, double altura) {
        super(x, y, velx, vely, largura, altura);

    }


}
