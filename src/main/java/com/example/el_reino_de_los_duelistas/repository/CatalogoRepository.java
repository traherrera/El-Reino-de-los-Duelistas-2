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
        if (dao == null) {
            throw new IllegalArgumentException("La implementación DAO no puede ser nula.");
        }
        this.dao = dao;
    }

    public List<CartaColeccionable> listarTodo() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public List<CartaColeccionable> buscar(String criterio) throws PersistenciaException {
        List<CartaColeccionable> todos = dao.obtenerTodos();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todos;
        }
        String filtro = criterio.trim().toLowerCase(Locale.ROOT);
        List<CartaColeccionable> filtrados = new ArrayList<>();
        for (CartaColeccionable carta : todos) {
            String sku = carta.getCodigoSku() != null ? carta.getCodigoSku().toLowerCase(Locale.ROOT) : "";
            String provNombre = (carta.getProveedor() != null && carta.getProveedor().getNombreCompleto() != null)
                    ? carta.getProveedor().getNombreCompleto().toLowerCase(Locale.ROOT) : "";
            String provRut = (carta.getProveedor() != null && carta.getProveedor().getRut() != null)
                    ? carta.getProveedor().getRut().toLowerCase(Locale.ROOT) : "";

            if (sku.contains(filtro) || provNombre.contains(filtro) || provRut.contains(filtro)) {
                filtrados.add(carta);
            }
        }
        return filtrados;
    }

    public List<Proveedor> listarProveedores() throws PersistenciaException {
        return dao.obtenerProveedores();
    }

    public void registrarProveedor(Proveedor proveedor) throws PersistenciaException {
        dao.insertarProveedor(proveedor);
    }

    public void registrarCarta(CartaColeccionable carta) throws PersistenciaException {
        dao.insertar(carta);
    }

    public void actualizarCarta(CartaColeccionable carta) throws PersistenciaException {
        dao.actualizar(carta);
    }

    public void eliminarCarta(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}