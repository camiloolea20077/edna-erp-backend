package com.cloud_technological.edna_erp.modules.ventas.repositories.query;

import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaTableDto;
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
public class FacturaVentaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<FacturaVentaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE f.deleted_at IS NULL AND f.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (f.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "f.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT f.id, f.empresa_id, f.sede_id, f.tercero_id, t.nombre AS nombre_tercero, " +
                "f.pedido_id, f.numero_documento, f.fecha_documento, f.fecha_vencimiento, " +
                "f.estado_documento_id, f.subtotal, f.descuento_total, f.impuesto_total, f.total, " +
                "f.saldo_pendiente, f.activo, COUNT(*) OVER() AS total_rows " +
                "FROM facturas f " +
                "LEFT JOIN terceros t ON t.id = f.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<FacturaVentaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(FacturaVentaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<FacturaVentaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT f.id, f.empresa_id, f.sede_id, f.tercero_id, t.nombre AS nombre_tercero, " +
                "f.pedido_id, f.numero_documento, f.fecha_documento, f.fecha_vencimiento, " +
                "f.estado_documento_id, f.subtotal, f.descuento_total, f.impuesto_total, f.total, " +
                "f.saldo_pendiente, f.observaciones, f.activo, f.created_at, f.updated_at " +
                "FROM facturas f " +
                "LEFT JOIN terceros t ON t.id = f.tercero_id " +
                "WHERE f.id = ? AND f.empresa_id = ? AND f.deleted_at IS NULL";
        List<FacturaVentaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(FacturaVentaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<FacturaVentaDetalleDto> listarDetalle(Long facturaId) {
        String sql = "SELECT fd.id, fd.factura_id, fd.producto_id, p.nombre AS nombre_producto, " +
                "fd.descripcion, fd.cantidad, fd.precio_unitario, fd.descuento_porcentaje, " +
                "fd.impuesto_id, fd.subtotal, fd.total, fd.activo " +
                "FROM factura_detalle fd " +
                "LEFT JOIN productos p ON p.id = fd.producto_id " +
                "WHERE fd.factura_id = ? AND fd.deleted_at IS NULL " +
                "ORDER BY fd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(FacturaVentaDetalleDto.class), facturaId);
    }
}
