package ClassesJogo;

public class PocaoVida extends Pocao {

    private static final int CURA = 50;

    public PocaoVida() {
        super("Poção de vida", "Recupera 50 de HP.");
    }

    public void usar(Entidades alvo) {
        alvo.curar(CURA);
    }
}
