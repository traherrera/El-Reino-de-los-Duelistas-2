package com.example.el_reino_de_los_duelistas.model;

public class CartaGradeada extends CartaColeccionable {

    public static final String TIPO = "Carta Gradeada";

    private String empresaCertificadora;
    private int calificacion;

    public CartaGradeada(
            String codigoSku,
            String nombre,
            String franquicia,
            String idioma,
            double precioBase,
            String estado,
            Proveedor proveedor,
            String empresaCertificadora,
            int calificacion
    ) {
        super(codigoSku, nombre, franquicia, idioma, precioBase, estado, proveedor);
        setEmpresaCertificadora(empresaCertificadora);
        setCalificacion(calificacion);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double multiplicadorGrado;
        if (calificacion == 10) {
            multiplicadorGrado = 1.5;
        } else if (calificacion == 9) {
            multiplicadorGrado = 1.25;
        } else if (calificacion >= 7) {
            multiplicadorGrado = 1.05;
        } else {
            multiplicadorGrado = 0.85;
        }

        double tasacion = getPrecioBase() * multiplicadorGrado;
        return aplicarDescuentoSobre(tasacion);
    }

    public String getEmpresaCertificadora() {
        return empresaCertificadora;
    }

    public void setEmpresaCertificadora(String empresaCertificadora) {
        if (empresaCertificadora == null || (!"PSA".equals(empresaCertificadora)
                && !"Beckett".equals(empresaCertificadora)
                && !"CGC".equals(empresaCertificadora))) {
            throw new IllegalArgumentException("Empresa certificadora inválida.");
        }
        this.empresaCertificadora = empresaCertificadora;
    }

    public int getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(int calificacion) {
        if (calificacion < 1 || calificacion > 10) {
            throw new IllegalArgumentException("La calificación debe estar entre 1 y 10.");
        }
        this.calificacion = calificacion;
    }
}