package com.cloud_technological.edna_erp.modules.compras.repositories.query;

import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraTableDto;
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
public class DevolucionCompraQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<DevolucionCompraTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE dc.deleted_at IS NULL AND dc.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (dc.numero_documento ILIKE ? OR t.razon_social ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "dc.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT dc.id, dc.empresa_id, dc.numero_documento, dc.fecha_documento, " +
                "t.razon_social AS nombre_proveedor, li.nombre AS nombre_estado, " +
                "dc.total, dc.activo, COUNT(*) OVER() AS total_rows " +
                "FROM devoluciones_compra dc " +
                "LEFT JOIN terceros t ON t.id = dc.tercero_id " +
                "LEFT JOIN lista_items li ON li.id = dc.estado_documento_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<DevolucionCompraTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(DevolucionCompraTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<DevolucionCompraDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT dc.id, dc.empresa_id, dc.sede_id, dc.factura_proveedor_id, dc.tercero_id, " +
                "dc.numero_documento, dc.fecha_documento, dc.motivo, dc.estado_documento_id, " +
                "dc.subtotal, dc.impuesto_total, dc.total, dc.activo, dc.created_at, dc.updated_at, " +
                "t.razon_social AS nombre_proveedor, s.nombre AS nombre_sede, li.nombre AS nombre_estado " +
                "FROM devoluciones_compra dc " +
                "LEFT JOIN terceros t ON t.id = dc.tercero_id " +
                "LEFT JOIN sedes s ON s.id = dc.sede_id " +
                "LEFT JOIN lista_items li ON li.id = dc.estado_documento_id " +
                "WHERE dc.id = ? AND dc.empresa_id = ? AND dc.deleted_at IS NULL";
        List<DevolucionCompraDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(DevolucionCompraDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<DevolucionCompraDetalleDto> listarDetalle(Long devolucionId) {
        String sql = "SELECT dcd.id, dcd.devolucion_id, dcd.producto_id, p.nombre AS nombre_producto, " +
                "dcd.cantidad, dcd.precio_unitario, dcd.subtotal, dcd.total, dcd.activo " +
                "FROM devolucion_compra_detalle dcd " +
                "LEFT JOIN productos p ON p.id = dcd.producto_id " +
                "WHERE dcd.devolucion_id = ? AND dcd.deleted_at IS NULL " +
                "ORDER BY dcd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(DevolucionCompraDetalleDto.class), devolucionId);
    }
}
