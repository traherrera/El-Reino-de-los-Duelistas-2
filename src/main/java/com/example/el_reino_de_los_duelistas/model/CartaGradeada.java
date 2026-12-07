package com.example.el_reino_de_los_duelistas.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CartaGradeada extends CartaColeccionable {

    public static final String TIPO = "Carta Gradeada";
    public static final List<String> CERTIFICADORAS_VALIDAS =
            Collections.unmodifiableList(Arrays.asList("PSA", "Beckett", "CGC"));
    public static final int CALIFICACION_MIN = 1;
    public static final int CALIFICACION_MAX = 10;

    private static final double MULTIPLICADOR_GRADING = 1.5;
    private static final double BONO_ALTA_CALIFICACION = 15000.0;

    private String empresaCertificadora;
    private int calificacion;

    public CartaGradeada(String codigoSku, String nombre, String franquicia, String idioma,
                         double precioBase, String estado, Proveedor proveedor,
                         String empresaCertificadora, int calificacion) {
        super(codigoSku, nombre, franquicia, idioma, precioBase, estado, proveedor);
        setEmpresaCertificadora(empresaCertificadora);
        setCalificacion(calificacion);
    }

    public String getEmpresaCertificadora() {
        return empresaCertificadora;
    }

    public void setEmpresaCertificadora(String empresaCertificadora) {
        if (empresaCertificadora == null || !CERTIFICADORAS_VALIDAS.contains(empresaCertificadora.trim())) {
            throw new IllegalArgumentException("La empresa certificadora debe ser PSA, Beckett o CGC.");
        }
        this.empresaCertificadora = empresaCertificadora.trim();
    }

    public int getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(int calificacion) {
        if (calificacion < CALIFICACION_MIN || calificacion > CALIFICACION_MAX) {
            throw new IllegalArgumentException("La calificación numérica debe estar entre 1 y 10.");
        }
        this.calificacion = calificacion;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() * MULTIPLICADOR_GRADING;
        if (calificacion >= 9) {
            precio += BONO_ALTA_CALIFICACION;
        }
        return aplicarFactorPromocional(precio);
    }
}