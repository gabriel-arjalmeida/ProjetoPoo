package com.example.projetopoo;

public enum TipoAtaque {

    FLECHA_COMUM(5), ESPADA_COMUM(8), FOGO(0), GELO(12);
    private final int dano;

    TipoAtaque(int dano){
        this.dano = dano;
    }

    public int getDano() {
        return dano;
    }
}