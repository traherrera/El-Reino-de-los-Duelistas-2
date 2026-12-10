package com.example.el_reino_de_los_duelistas.model;

public abstract class CartaColeccionable implements Promocionable {

    private int id;
    private String codigoSku;
    private String nombre;
    private String franquicia;
    private String idioma;
    private double precioBase;
    private String estado;
    private double porcentajeDescuento;
    private Proveedor proveedor;

    protected CartaColeccionable(
            String codigoSku,
            String nombre,
            String franquicia,
            String idioma,
            double precioBase,
            String estado,
            Proveedor proveedor
    ) {
        setCodigoSku(codigoSku);
        setNombre(nombre);
        setFranquicia(franquicia);
        setIdioma(idioma);
        setPrecioBase(precioBase);
        setEstado(estado);
        setProveedor(proveedor);
        this.porcentajeDescuento = 0.0;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();

    @Override
    public void aplicarDescuentoPromocional(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 90) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 90.");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public void aplicarDescuentoPromocional(double porcentajeAdicional, boolean acumular) {
        double nuevoValor = acumular
                ? this.porcentajeDescuento + porcentajeAdicional
                : porcentajeAdicional;
        aplicarDescuentoPromocional(nuevoValor);
    }

    @Override
    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    protected double aplicarDescuentoSobre(double monto) {
        return monto * (1.0 - (porcentajeDescuento / 100.0));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID de la carta no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoSku() {
        return codigoSku;
    }

    public void setCodigoSku(String codigoSku) {
        if (codigoSku == null || !codigoSku.trim().matches("[A-Z]{3}-\\d{4}")) {
            throw new IllegalArgumentException("El código SKU debe tener el formato AAA-0000 (ej: YGO-0001).");
        }
        this.codigoSku = codigoSku.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la carta o producto no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getFranquicia() {
        return franquicia;
    }

    public void setFranquicia(String franquicia) {
        if (franquicia == null || (!"Magic".equals(franquicia)
                && !"Pokémon".equals(franquicia)
                && !"Yu-Gi-Oh!".equals(franquicia))) {
            throw new IllegalArgumentException("Franquicia inválida.");
        }
        this.franquicia = franquicia;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        if (idioma == null || (!"Español".equals(idioma)
                && !"Inglés".equals(idioma)
                && !"Japonés".equals(idioma))) {
            throw new IllegalArgumentException("Idioma inválido.");
        }
        this.idioma = idioma;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!"En revisión".equals(estado)
                && !"Disponible".equals(estado)
                && !"Reservada".equals(estado)
                && !"Vendida".equals(estado))) {
            throw new IllegalArgumentException("Estado inválido.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debes asociar un proveedor válido.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public String toString() {
        return "[" + codigoSku + "] " + nombre + " (" + getTipo() + ")";
    }
}