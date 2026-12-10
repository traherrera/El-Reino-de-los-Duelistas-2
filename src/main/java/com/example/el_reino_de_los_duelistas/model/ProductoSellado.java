package com.example.el_reino_de_los_duelistas.model;

public class ProductoSellado extends CartaColeccionable {

    public static final String TIPO = "Producto Sellado";

    private String formato;
    private int cantidadCartas;

    public ProductoSellado(
            String codigoSku,
            String nombre,
            String franquicia,
            String idioma,
            double precioBase,
            String estado,
            Proveedor proveedor,
            String formato,
            int cantidadCartas
    ) {
        super(codigoSku, nombre, franquicia, idioma, precioBase, estado, proveedor);
        setFormato(formato);
        setCantidadCartas(cantidadCartas);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double recargoFormato = "Caja de sobres".equals(formato) ? 1.05 : 1.0;
        double tasacion = getPrecioBase() * recargoFormato;
        return aplicarDescuentoSobre(tasacion);
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (formato == null || (!"Sobre individual".equals(formato)
                && !"Mazo preconstruido".equals(formato)
                && !"Caja de sobres".equals(formato))) {
            throw new IllegalArgumentException("Formato inválido.");
        }
        this.formato = formato;
    }

    public int getCantidadCartas() {
        return cantidadCartas;
    }

    public void setCantidadCartas(int cantidadCartas) {
        if (cantidadCartas < 5 || cantidadCartas > 360) {
            throw new IllegalArgumentException("La cantidad de cartas debe estar entre 5 y 360.");
        }
        this.cantidadCartas = cantidadCartas;
    }
}