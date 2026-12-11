package com.example.projetopoo;

public enum TipoAtaque {

    FLECHA_COMUM(5), FLECHA_RACHADURA(15), ESPADA_RACHADURA(10), FOGO(0), GELO(12);
    private final int dano;

    TipoAtaque(int dano){
        this.dano = dano;
    }

    public int getDano() {
        return dano;
    }
}
