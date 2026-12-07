package com.example.el_reino_de_los_duelistas.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ProductoSellado extends CartaColeccionable {

    public static final String TIPO = "Producto Sellado";
    public static final List<String> FORMATOS_VALIDOS = Collections.unmodifiableList(
            Arrays.asList("Sobre individual", "Mazo preconstruido", "Caja de sobres")
    );
    public static final int MIN_CARTAS = 5;
    public static final int MAX_CARTAS = 360;

    private static final double CARGO_IMPORTACION = 2500.0;
    private static final double RECARGO_CAJA_SOBRES = 500.0;

    private String formato;
    private int cantidadCartas;

    public ProductoSellado(String codigoSku, String nombre, String franquicia, String idioma,
                           double precioBase, String estado, Proveedor proveedor,
                           String formato, int cantidadCartas) {
        super(codigoSku, nombre, franquicia, idioma, precioBase, estado, proveedor);
        setFormato(formato);
        setCantidadCartas(cantidadCartas);
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (formato == null || !FORMATOS_VALIDOS.contains(formato.trim())) {
            throw new IllegalArgumentException("El formato debe ser Sobre individual, Mazo preconstruido o Caja de sobres.");
        }
        this.formato = formato.trim();
    }

    public int getCantidadCartas() {
        return cantidadCartas;
    }

    public void setCantidadCartas(int cantidadCartas) {
        if (cantidadCartas < MIN_CARTAS || cantidadCartas > MAX_CARTAS) {
            throw new IllegalArgumentException("La cantidad de cartas incluidas debe estar entre 5 y 360.");
        }
        this.cantidadCartas = cantidadCartas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() + CARGO_IMPORTACION;
        if ("Caja de sobres".equals(formato)) {
            precio += RECARGO_CAJA_SOBRES;
        }
        return aplicarFactorPromocional(precio);
    }
}