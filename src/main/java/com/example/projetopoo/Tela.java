package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;

public interface Tela {
    void desenhar(GraphicsContext g, double largura, double altura, long agora);
    void teclaPressionada(KeyEvent e);
    void teclaLiberada(KeyEvent e);
    void mouseMovido(double x, double y, double largura, double altura);
    void mouseClicado(double x, double y, double largura, double altura);
}
