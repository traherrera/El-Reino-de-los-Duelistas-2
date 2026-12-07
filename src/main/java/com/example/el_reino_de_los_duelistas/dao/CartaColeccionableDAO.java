package com.example.el_reino_de_los_duelistas.dao;

import com.example.el_reino_de_los_duelistas.model.CartaColeccionable;
import com.example.el_reino_de_los_duelistas.model.Proveedor;
import java.util.List;

public interface CartaColeccionableDAO {

    List<CartaColeccionable> obtenerTodos() throws PersistenciaException;

    List<Proveedor> obtenerProveedores() throws PersistenciaException;

    void insertarProveedor(Proveedor proveedor) throws PersistenciaException;

    void insertar(CartaColeccionable carta) throws PersistenciaException;

    void actualizar(CartaColeccionable carta) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
