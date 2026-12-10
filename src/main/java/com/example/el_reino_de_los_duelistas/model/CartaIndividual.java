package com.example.el_reino_de_los_duelistas.model;

public class CartaIndividual extends CartaColeccionable {

    public static final String TIPO = "Carta Individual";

    private String condicionFisica;
    private String acabado;

    public CartaIndividual(
            String codigoSku,
            String nombre,
            String franquicia,
            String idioma,
            double precioBase,
            String estado,
            Proveedor proveedor,
            String condicionFisica,
            String acabado
    ) {
        super(codigoSku, nombre, franquicia, idioma, precioBase, estado, proveedor);
        setCondicionFisica(condicionFisica);
        setAcabado(acabado);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double factorCondicion;
        switch (condicionFisica) {
            case "Nueva":
                factorCondicion = 1.0;
                break;
            case "Casi nueva":
                factorCondicion = 0.85;
                break;
            case "Usada":
                factorCondicion = 0.65;
                break;
            case "Dañada":
                factorCondicion = 0.35;
                break;
            default:
                factorCondicion = 1.0;
                break;
        }

        double factorAcabado;
        switch (acabado) {
            case "Full Art":
                factorAcabado = 1.25;
                break;
            case "Especial":
                factorAcabado = 1.15;
                break;
            default:
                factorAcabado = 1.0;
                break;
        }

        double tasacion = getPrecioBase() * factorCondicion * factorAcabado;
        return aplicarDescuentoSobre(tasacion);
    }

    public String getCondicionFisica() {
        return condicionFisica;
    }

    public void setCondicionFisica(String condicionFisica) {
        if (condicionFisica == null || (!"Nueva".equals(condicionFisica)
                && !"Casi nueva".equals(condicionFisica)
                && !"Usada".equals(condicionFisica)
                && !"Dañada".equals(condicionFisica))) {
            throw new IllegalArgumentException("Condición física inválida.");
        }
        this.condicionFisica = condicionFisica;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (acabado == null || (!"Normal".equals(acabado)
                && !"Especial".equals(acabado)
                && !"Full Art".equals(acabado))) {
            throw new IllegalArgumentException("Acabado inválido.");
        }
        this.acabado = acabado;
    }
}