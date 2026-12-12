package com.example.projetopoo.mundo;

import com.example.projetopoo.base.Direcao;

public class Portal extends HitBox {
    private final int destino;
    private final double spawnX, spawnY;   // onde o Klaus aparece no mundo de destino
    private final Direcao direcaodoSpawn; //o diabo do boneco toda hora ficava torto quando saía da porta

    public Portal(double x, double y, double largura, double altura,
                  int destino, double spawnX, double spawnY, Direcao direcaodoSpawn) {
        super(x, y, 0, 0, largura, altura, 0, 0);
        this.destino = destino;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.direcaodoSpawn = direcaodoSpawn;
    }

    public int getDestino() { return destino; }
    public double getSpawnX() { return spawnX; }
    public double getSpawnY() { return spawnY; }
    public Direcao getDirecaodoSpawn() {return direcaodoSpawn; }

    @Override
    public boolean colide(double outroX, double outroY, double outraLargura, double outraAltura) {
        return super.colide(outroX, outroY, outraLargura, outraAltura);
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }
}