package com.example.el_reino_de_los_duelistas.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CartaIndividual extends CartaColeccionable {

    public static final String TIPO = "Carta Individual";
    public static final List<String> CONDICIONES_VALIDAS =
            Collections.unmodifiableList(Arrays.asList("Nueva", "Casi nueva", "Usada", "Dañada"));
    public static final List<String> ACABADOS_VALIDOS =
            Collections.unmodifiableList(Arrays.asList("Normal", "Especial", "Full Art"));

    private static final double RECARGO_ESPECIAL = 3000.0;
    private static final double RECARGO_FULL_ART = 7000.0;
    private static final double DESCUENTO_DESGASTE = 0.30;

    private String condicionFisica;
    private String acabado;

    public CartaIndividual(String codigoSku, String nombre, String franquicia, String idioma,
                           double precioBase, String estado, Proveedor proveedor,
                           String condicionFisica, String acabado) {
        super(codigoSku, nombre, franquicia, idioma, precioBase, estado, proveedor);
        setCondicionFisica(condicionFisica);
        setAcabado(acabado);
    }

    public String getCondicionFisica() {
        return condicionFisica;
    }

    public void setCondicionFisica(String condicionFisica) {
        if (condicionFisica == null || !CONDICIONES_VALIDAS.contains(condicionFisica.trim())) {
            throw new IllegalArgumentException("La condición física debe ser Nueva, Casi nueva, Usada o Dañada.");
        }
        this.condicionFisica = condicionFisica.trim();
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (acabado == null || !ACABADOS_VALIDOS.contains(acabado.trim())) {
            throw new IllegalArgumentException("El acabado debe ser Normal, Especial o Full Art.");
        }
        this.acabado = acabado.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double base = getPrecioBase();
        double precio = base;

        if ("Especial".equals(acabado)) {
            precio += RECARGO_ESPECIAL;
        } else if ("Full Art".equals(acabado)) {
            precio += RECARGO_FULL_ART;
        }

        if ("Usada".equals(condicionFisica) || "Dañada".equals(condicionFisica)) {
            precio -= base * DESCUENTO_DESGASTE;
        }

        return aplicarFactorPromocional(Math.max(precio, 0));
    }
}