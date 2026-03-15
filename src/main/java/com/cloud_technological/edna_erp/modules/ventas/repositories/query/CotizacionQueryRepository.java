package com.cloud_technological.edna_erp.modules.ventas.repositories.query;

import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionTableDto;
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
public class CotizacionQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<CotizacionTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE c.deleted_at IS NULL AND c.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (c.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "c.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT c.id, c.empresa_id, c.sede_id, c.tercero_id, t.nombre AS nombre_tercero, " +
                "c.vendedor_id, c.numero_documento, c.fecha_documento, c.fecha_vencimiento, " +
                "c.estado_documento_id, c.subtotal, c.descuento_total, c.impuesto_total, c.total, c.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM cotizaciones c " +
                "LEFT JOIN terceros t ON t.id = c.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<CotizacionTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CotizacionTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<CotizacionDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT c.id, c.empresa_id, c.sede_id, c.tercero_id, t.nombre AS nombre_tercero, " +
                "c.vendedor_id, c.numero_documento, c.fecha_documento, c.fecha_vencimiento, " +
                "c.estado_documento_id, c.subtotal, c.descuento_total, c.impuesto_total, c.total, " +
                "c.observaciones, c.activo, c.created_at, c.updated_at " +
                "FROM cotizaciones c " +
                "LEFT JOIN terceros t ON t.id = c.tercero_id " +
                "WHERE c.id = ? AND c.empresa_id = ? AND c.deleted_at IS NULL";
        List<CotizacionDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CotizacionDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<CotizacionDetalleDto> listarDetalle(Long cotizacionId) {
        String sql = "SELECT cd.id, cd.cotizacion_id, cd.producto_id, p.nombre AS nombre_producto, " +
                "cd.descripcion, cd.cantidad, cd.precio_unitario, cd.descuento_porcentaje, " +
                "cd.impuesto_id, cd.subtotal, cd.total, cd.activo " +
                "FROM cotizacion_detalle cd " +
                "LEFT JOIN productos p ON p.id = cd.producto_id " +
                "WHERE cd.cotizacion_id = ? AND cd.deleted_at IS NULL " +
                "ORDER BY cd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CotizacionDetalleDto.class), cotizacionId);
    }
}
