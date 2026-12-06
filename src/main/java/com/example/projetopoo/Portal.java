package com.example.projetopoo;

public class Portal extends HitBox {
    private final int destino;
    private final double spawnX, spawnY;   // onde o Klaus aparece no mundo de destino

    public Portal(double x, double y, double largura, double altura,
                  int destino, double spawnX, double spawnY) {
        super(x, y, 0, 0, largura, altura, 0, 0);
        this.destino = destino;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    public int getDestino() { return destino; }
    public double getSpawnX() { return spawnX; }
    public double getSpawnY() { return spawnY; }

    @Override
    public boolean colide(double outroX, double outroY, double outraLargura, double outraAltura) {
        return super.colide(outroX, outroY, outraLargura, outraAltura);
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }
}