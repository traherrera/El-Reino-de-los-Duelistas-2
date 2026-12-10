package com.example.el_reino_de_los_duelistas.dao;

import com.example.el_reino_de_los_duelistas.conexion.ConexionBD;
import com.example.el_reino_de_los_duelistas.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartaColeccionableDAOImpl implements CartaColeccionableDAO {

    @Override
    public List<CartaColeccionable> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT c.*, p.rut, p.nombre_completo, p.correo, p.telefono 
                FROM carta_coleccionable c INNER JOIN proveedor p ON c.id_proveedor = p.id ORDER BY c.id
                """;
        List<CartaColeccionable> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Proveedor prov = new Proveedor(
                        rs.getInt("id_proveedor"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                );
                int tipo = rs.getInt("id_tipo");
                CartaColeccionable item;
                if (tipo == 1) {
                    item = new CartaIndividual(
                            rs.getString("codigo_sku"), rs.getString("nombre"), rs.getString("franquicia"),
                            rs.getString("idioma"), rs.getDouble("precio_base"), rs.getString("estado"), prov,
                            rs.getString("condicion_fisica"), rs.getString("acabado"));
                } else if (tipo == 2) {
                    item = new ProductoSellado(
                            rs.getString("codigo_sku"), rs.getString("nombre"), rs.getString("franquicia"),
                            rs.getString("idioma"), rs.getDouble("precio_base"), rs.getString("estado"), prov,
                            rs.getString("formato"), rs.getInt("cantidad_cartas"));
                } else if (tipo == 3) {
                    item = new CartaGradeada(
                            rs.getString("codigo_sku"), rs.getString("nombre"), rs.getString("franquicia"),
                            rs.getString("idioma"), rs.getDouble("precio_base"), rs.getString("estado"), prov,
                            rs.getString("empresa_certificadora"), rs.getInt("calificacion"));
                } else {
                    throw new PersistenciaException("Tipo de ítem desconocido en base de datos: " + tipo);
                }
                item.setId(rs.getInt("id"));
                item.aplicarDescuentoPromocional(rs.getDouble("porcentaje_descuento"));
                lista.add(item);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener el catálogo.", e);
        }
    }

    @Override
    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        String sql = """
                SELECT * FROM proveedor 
                ORDER BY nombre_completo
                """;
        List<Proveedor> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Proveedor(
                        rs.getInt("id"), rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("correo"), rs.getString("telefono")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar proveedores.", e);
        }
    }

    @Override
    public void insertarProveedor(Proveedor proveedor) throws PersistenciaException {
        String sql = """
                INSERT INTO proveedor (rut, nombre_completo, correo, telefono) 
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getNombreCompleto());
            ps.setString(3, proveedor.getCorreo());
            ps.setString(4, proveedor.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó ningún proveedor.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) proveedor.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar proveedor.", e);
        }
    }

    @Override
    public void insertar(CartaColeccionable carta) throws PersistenciaException {
        String sql = """
                INSERT INTO carta_coleccionable (id_tipo, codigo_sku, nombre, franquicia, idioma, 
                precio_base, estado, porcentaje_descuento, id_proveedor, condicion_fisica, acabado, 
                formato, cantidad_cartas, empresa_certificadora, calificacion) 
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParametros(ps, carta);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó ningún ítem.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) carta.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar ítem.", e);
        }
    }

    @Override
    public void actualizar(CartaColeccionable carta) throws PersistenciaException {
        String sql = """
                        UPDATE carta_coleccionable 
                        SET id_tipo=?, codigo_sku=?, nombre=?, franquicia=?, idioma=?,
                            precio_base=?, estado=?, porcentaje_descuento=?, id_proveedor=?, condicion_fisica=?, acabado=?, 
                            formato=?, cantidad_cartas=?, empresa_certificadora=?, calificacion=? 
                        WHERE id=?
                    """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParametros(ps, carta);
            ps.setInt(16, carta.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el ítem para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar ítem.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = """
               DELETE FROM carta_coleccionable 
               WHERE id = ?
               """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el ítem para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar ítem.", e);
        }
    }

    private void setParametros(PreparedStatement ps, CartaColeccionable carta) throws SQLException {
        ps.setString(2, carta.getCodigoSku());
        ps.setString(3, carta.getNombre());
        ps.setString(4, carta.getFranquicia());
        ps.setString(5, carta.getIdioma());
        ps.setDouble(6, carta.getPrecioBase());
        ps.setString(7, carta.getEstado());
        ps.setDouble(8, carta.getPorcentajeDescuento());
        ps.setInt(9, carta.getProveedor().getId());

        if (carta instanceof CartaIndividual ind) {
            ps.setInt(1, 1);
            ps.setString(10, ind.getCondicionFisica());
            ps.setString(11, ind.getAcabado());
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.VARCHAR);
            ps.setNull(15, Types.INTEGER);
        } else if (carta instanceof ProductoSellado sell) {
            ps.setInt(1, 2);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setString(12, sell.getFormato());
            ps.setInt(13, sell.getCantidadCartas());
            ps.setNull(14, Types.VARCHAR);
            ps.setNull(15, Types.INTEGER);
        } else if (carta instanceof CartaGradeada grad) {
            ps.setInt(1, 3);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);
            ps.setString(14, grad.getEmpresaCertificadora());
            ps.setInt(15, grad.getCalificacion());
        }
    }
}
