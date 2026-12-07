package com.example.el_reino_de_los_duelistas.dao;

import com.example.el_reino_de_los_duelistas.conexion.ConexionBD;
import com.example.el_reino_de_los_duelistas.model.CartaColeccionable;
import com.example.el_reino_de_los_duelistas.model.CartaGradeada;
import com.example.el_reino_de_los_duelistas.model.CartaIndividual;
import com.example.el_reino_de_los_duelistas.model.ProductoSellado;
import com.example.el_reino_de_los_duelistas.model.Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CartaColeccionableDAOImpl implements CartaColeccionableDAO {
    private static final int TIPO_CARTA_INDIVIDUAL = 1;
    private static final int TIPO_PRODUCTO_SELLADO = 2;
    private static final int TIPO_CARTA_GRADEADA = 3;

    @Override
    public List<CartaColeccionable> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT c.id, c.id_tipo, c.codigo_sku, c.nombre, c.franquicia,
                c.idioma, c.precio_base, c.estado, c.porcentaje_descuento, 
                c.condicion_fisica, c.acabado, 
                c.formato, c.cantidad_cartas, 
                c.empresa_certificadora, c.calificacion, 
                p.id AS prov_id, p.rut, p.nombre_completo, p.correo, p.telefono 
                FROM carta_coleccionable c 
                INNER JOIN proveedor p ON c.id_proveedor = p.id 
                ORDER BY c.id
                """;

        List<CartaColeccionable> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String sku = rs.getString("codigo_sku");
                String nombre = rs.getString("nombre");
                String franquicia = rs.getString("franquicia");
                String idioma = rs.getString("idioma");
                double precioBase = rs.getDouble("precio_base");
                String estado = rs.getString("estado");
                double descuento = rs.getDouble("porcentaje_descuento");

                Proveedor proveedor = new Proveedor(
                        rs.getInt("prov_id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                );

                CartaColeccionable carta;
                if (idTipo == TIPO_CARTA_INDIVIDUAL) {
                    carta = new CartaIndividual(
                            sku, nombre, franquicia, idioma, precioBase, estado, proveedor,
                            rs.getString("condicion_fisica"),
                            rs.getString("acabado")
                    );
                } else if (idTipo == TIPO_PRODUCTO_SELLADO) {
                    carta = new ProductoSellado(
                            sku, nombre, franquicia, idioma, precioBase, estado, proveedor,
                            rs.getString("formato"),
                            rs.getInt("cantidad_cartas")
                    );
                } else {
                    carta = new CartaGradeada(
                            sku, nombre, franquicia, idioma, precioBase, estado, proveedor,
                            rs.getString("empresa_certificadora"),
                            rs.getInt("calificacion")
                    );
                }
                carta.setId(id);
                carta.aplicarDescuentoPromocional(descuento);
                lista.add(carta);
            }
            return lista;

        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible obtener el catálogo desde la base de datos.", e);
        }
    }

    @Override
    public List<Proveedor> obtenerProveedores() throws PersistenciaException {
        String sql = """
                SELECT id, rut, nombre_completo,
                       correo, telefono 
                FROM proveedor 
                ORDER BY nombre_completo
                """;
        List<Proveedor> proveedores = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                proveedores.add(new Proveedor(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                ));
            }
            return proveedores;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible cargar la lista de proveedores.", e);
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
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    proveedor.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible registrar el proveedor.", e);
        }
    }

    @Override
    public void insertar(CartaColeccionable carta) throws PersistenciaException {
        String sql = """
                INSERT INTO carta_coleccionable (
                id_tipo, codigo_sku, nombre, franquicia, idioma, precio_base, estado,
                porcentaje_descuento, id_proveedor,
                condicion_fisica, acabado, formato, cantidad_cartas, 
                empresa_certificadora, calificacion
                ) 
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            mapearParametros(ps, carta);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    carta.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado de la carta.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible registrar la carta en el catálogo.", e);
        }
    }

    @Override
    public void actualizar(CartaColeccionable carta) throws PersistenciaException {
        String sql = """
                UPDATE carta_coleccionable 
                SET id_tipo = ?, codigo_sku = ?, nombre = ?, franquicia = ?, idioma = ?,
                precio_base = ?, estado = ?, porcentaje_descuento = ?, id_proveedor = ?,
                condicion_fisica = ?, acabado = ?, formato = ?, cantidad_cartas = ?,
                empresa_certificadora = ?, calificacion = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            mapearParametros(ps, carta);
            ps.setInt(16, carta.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la carta a actualizar en el catálogo.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible actualizar los datos de la carta.", e);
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
                throw new PersistenciaException("No se encontró la carta a eliminar en el catálogo.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("No fue posible eliminar la carta del catálogo.", e);
        }
    }

    private void mapearParametros(PreparedStatement ps, CartaColeccionable carta) throws SQLException {
        ps.setString(2, carta.getCodigoSku());
        ps.setString(3, carta.getNombre());
        ps.setString(4, carta.getFranquicia());
        ps.setString(5, carta.getIdioma());
        ps.setDouble(6, carta.getPrecioBase());
        ps.setString(7, carta.getEstado());
        ps.setDouble(8, carta.getPorcentajeDescuento());
        ps.setInt(9, carta.getProveedor().getId());

        if (carta instanceof CartaIndividual) {
            CartaIndividual ind = (CartaIndividual) carta;
            ps.setInt(1, TIPO_CARTA_INDIVIDUAL);
            ps.setString(10, ind.getCondicionFisica());
            ps.setString(11, ind.getAcabado());
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.VARCHAR);
            ps.setNull(15, Types.INTEGER);
        } else if (carta instanceof ProductoSellado) {
            ProductoSellado sellado = (ProductoSellado) carta;
            ps.setInt(1, TIPO_PRODUCTO_SELLADO);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setString(12, sellado.getFormato());
            ps.setInt(13, sellado.getCantidadCartas());
            ps.setNull(14, Types.VARCHAR);
            ps.setNull(15, Types.INTEGER);
        } else if (carta instanceof CartaGradeada) {
            CartaGradeada gradeada = (CartaGradeada) carta;
            ps.setInt(1, TIPO_CARTA_GRADEADA);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);
            ps.setString(14, gradeada.getEmpresaCertificadora());
            ps.setInt(15, gradeada.getCalificacion());
        } else {
            throw new SQLException("Tipo de carta coleccionable no soportado.");
        }
    }
}