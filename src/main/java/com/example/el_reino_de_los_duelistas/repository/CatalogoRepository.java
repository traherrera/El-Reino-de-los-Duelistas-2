package com.example.el_reino_de_los_duelistas.repository;

import com.example.el_reino_de_los_duelistas.dao.CartaColeccionableDAO;
import com.example.el_reino_de_los_duelistas.dao.PersistenciaException;
import com.example.el_reino_de_los_duelistas.model.CartaColeccionable;
import com.example.el_reino_de_los_duelistas.model.Proveedor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CatalogoRepository {
    private final CartaColeccionableDAO dao;

    public CatalogoRepository(CartaColeccionableDAO dao) {
        this.dao = dao;
    }

    public List<CartaColeccionable> buscar(String criterio) throws PersistenciaException {
        List<CartaColeccionable> todos = dao.obtenerTodos();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todos;
        }
        String f = criterio.trim().toLowerCase(Locale.ROOT);
        List<CartaColeccionable> res = new ArrayList<>();
        for (CartaColeccionable c : todos) {
            String sku = c.getCodigoSku() != null ? c.getCodigoSku().toLowerCase(Locale.ROOT) : "";
            String prov = (c.getProveedor() != null && c.getProveedor().getNombreCompleto() != null)
                    ? c.getProveedor().getNombreCompleto().toLowerCase(Locale.ROOT)
                    : "";
            if (sku.contains(f) || prov.contains(f)) {
                res.add(c);
            }
        }
        return res;
    }

    public List<Proveedor> listarProveedores() throws PersistenciaException {
        return dao.obtenerProveedores();
    }

    public void registrarProveedor(Proveedor p) throws PersistenciaException {
        dao.insertarProveedor(p);
    }

    public void registrarCarta(CartaColeccionable c) throws PersistenciaException {
        dao.insertar(c);
    }

    public void actualizarCarta(CartaColeccionable c) throws PersistenciaException {
        dao.actualizar(c);
    }

    public void eliminarCarta(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}