/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vistas;

/**
 *
 * @author anago
 */
import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class FondoPanel extends JPanel {

    private Image imagen; // Creo la variable de tipo imagen

    public FondoPanel() {
        imagen = new ImageIcon(getClass().getResource("/imagenes/fondo.jpg")).getImage(); //le doy el valor a la variable cogiendo la ruta
    }

    
    // Sobreescribo para personalizar el dibujo del panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
    }
}