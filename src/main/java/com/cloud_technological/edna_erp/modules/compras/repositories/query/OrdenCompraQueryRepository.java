package com.cloud_technological.edna_erp.modules.compras.repositories.query;

import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrdenCompraQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<OrdenCompraTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE oc.deleted_at IS NULL AND oc.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (oc.numero_documento ILIKE ? OR t.razon_social ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "oc.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT oc.id, oc.empresa_id, oc.numero_documento, oc.fecha_documento, " +
                "t.razon_social AS nombre_proveedor, oc.sede_id, s.nombre AS nombre_sede, " +
                "li.nombre AS nombre_estado, oc.subtotal, oc.total, oc.activo, COUNT(*) OVER() AS total_rows " +
                "FROM ordenes_compra oc " +
                "LEFT JOIN terceros t ON t.id = oc.tercero_id " +
                "LEFT JOIN sedes s ON s.id = oc.sede_id " +
                "LEFT JOIN lista_items li ON li.id = oc.estado_documento_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<OrdenCompraTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(OrdenCompraTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<OrdenCompraDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT oc.id, oc.empresa_id, oc.sede_id, oc.tercero_id, oc.comprador_id, " +
                "oc.numero_documento, oc.fecha_documento, oc.fecha_entrega, oc.estado_documento_id, " +
                "oc.subtotal, oc.descuento_total, oc.impuesto_total, oc.total, oc.observaciones, " +
                "oc.activo, oc.created_at, oc.updated_at, " +
                "t.razon_social AS nombre_proveedor, s.nombre AS nombre_sede, li.nombre AS nombre_estado " +
                "FROM ordenes_compra oc " +
                "LEFT JOIN terceros t ON t.id = oc.tercero_id " +
                "LEFT JOIN sedes s ON s.id = oc.sede_id " +
                "LEFT JOIN lista_items li ON li.id = oc.estado_documento_id " +
                "WHERE oc.id = ? AND oc.empresa_id = ? AND oc.deleted_at IS NULL";
        List<OrdenCompraDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(OrdenCompraDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<OrdenCompraDetalleDto> listarDetalle(Long ordenCompraId) {
        String sql = "SELECT ocd.id, ocd.orden_compra_id, ocd.producto_id, p.nombre AS nombre_producto, " +
                "ocd.descripcion, ocd.cantidad, ocd.cantidad_recibida, ocd.precio_unitario, " +
                "ocd.descuento_porcentaje, ocd.impuesto_porcentaje, ocd.subtotal, ocd.total, ocd.activo " +
                "FROM orden_compra_detalle ocd " +
                "LEFT JOIN productos p ON p.id = ocd.producto_id " +
                "WHERE ocd.orden_compra_id = ? AND ocd.deleted_at IS NULL " +
                "ORDER BY ocd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(OrdenCompraDetalleDto.class), ordenCompraId);
    }
}
