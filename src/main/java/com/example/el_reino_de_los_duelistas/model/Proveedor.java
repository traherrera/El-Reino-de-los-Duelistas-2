package com.example.el_reino_de_los_duelistas.model;

public class Proveedor {
    private int id;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private String telefono;

    public Proveedor(String rut, String nombreCompleto, String correo, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public Proveedor(int id, String rut, String nombreCompleto, String correo, String telefono) {
        this(rut, nombreCompleto, correo, telefono);
        setId(id);
    }


    public int getId() {
        return id;
    }
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del proveedor no puede ser negativo.");
        }
        this.id = id;
    }
    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del proveedor no puede estar vacío.");
        }
        this.rut = rut.trim();
    }
    public String getNombreCompleto() {

        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del proveedor no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty() || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo electrónico del proveedor no es válido.");
        }
        this.correo = correo.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono del proveedor debe contener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

}
