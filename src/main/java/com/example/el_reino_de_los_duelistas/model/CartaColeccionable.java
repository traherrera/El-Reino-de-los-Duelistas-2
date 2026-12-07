package com.example.el_reino_de_los_duelistas.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class CartaColeccionable implements Promocionable {
    public static final List<String> FRANQUICIAS_VALIDAS =
            Collections.unmodifiableList(Arrays.asList("Magic", "Pokémon", "Yu-Gi-Oh!"));
    public static final List<String> IDIOMAS_VALIDOS =
            Collections.unmodifiableList(Arrays.asList("Español", "Inglés", "Japonés"));
    public static final List<String> ESTADOS_VALIDOS =
            Collections.unmodifiableList(Arrays.asList("En revisión", "Disponible", "Reservada", "Vendida"));

    private static final String REGEX_SKU = "^[A-Z]{3}-\\d{4}$";

    private int id;
    private String codigoSku;
    private String nombre;
    private String franquicia;
    private String idioma;
    private double precioBase;
    private String estado;
    private Proveedor proveedor;
    private double porcentajeDescuento;

    protected CartaColeccionable(String codigoSku, String nombre, String franquicia,
                                 String idioma, double precioBase, String estado, Proveedor proveedor) {
        setCodigoSku(codigoSku);
        setNombre(nombre);
        setFranquicia(franquicia);
        setIdioma(idioma);
        setPrecioBase(precioBase);
        setEstado(estado == null || estado.trim().isEmpty() ? ESTADOS_VALIDOS.get(0) : estado);
        setProveedor(proveedor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoSku() {
        return codigoSku;
    }

    public void setCodigoSku(String codigoSku) {
        if (codigoSku == null || !codigoSku.trim().matches(REGEX_SKU)) {
            throw new IllegalArgumentException("El código SKU debe tener formato AAA-0000 (ej. MAG-0001).");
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
        if (franquicia == null || !FRANQUICIAS_VALIDAS.contains(franquicia.trim())) {
            throw new IllegalArgumentException("La franquicia debe ser Magic, Pokémon o Yu-Gi-Oh!.");
        }
        this.franquicia = franquicia.trim();
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        if (idioma == null || !IDIOMAS_VALIDOS.contains(idioma.trim())) {
            throw new IllegalArgumentException("El idioma debe ser Español, Inglés o Japonés.");
        }
        this.idioma = idioma.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base de mercado debe ser mayor a $0.");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim())) {
            throw new IllegalArgumentException("Estado inválido. Debe ser: En revisión, Disponible, Reservada o Vendida.");
        }
        this.estado = estado.trim();
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe asociar un proveedor o consignador válido.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public void aplicarDescuentoPromocional(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 90) {
            throw new IllegalArgumentException("El descuento promocional debe estar entre 0% y 90%.");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    @Override
    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    protected double aplicarFactorPromocional(double subtotal) {
        if (porcentajeDescuento > 0) {
            return subtotal * (1.0 - (porcentajeDescuento / 100.0));
        }
        return subtotal;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();
}