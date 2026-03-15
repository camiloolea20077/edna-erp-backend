package com.cloud_technological.edna_erp.modules.ventas.repositories.query;

import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaTableDto;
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
public class DevolucionVentaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<DevolucionVentaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE dv.deleted_at IS NULL AND dv.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (dv.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "dv.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT dv.id, dv.empresa_id, dv.sede_id, dv.factura_id, dv.tercero_id, " +
                "t.nombre AS nombre_tercero, dv.numero_documento, dv.fecha_documento, " +
                "dv.estado_documento_id, dv.subtotal, dv.impuesto_total, dv.total, dv.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM devoluciones_venta dv " +
                "LEFT JOIN terceros t ON t.id = dv.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<DevolucionVentaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(DevolucionVentaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<DevolucionVentaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT dv.id, dv.empresa_id, dv.sede_id, dv.factura_id, dv.tercero_id, " +
                "t.nombre AS nombre_tercero, dv.numero_documento, dv.fecha_documento, dv.motivo, " +
                "dv.estado_documento_id, dv.subtotal, dv.impuesto_total, dv.total, " +
                "dv.activo, dv.created_at, dv.updated_at " +
                "FROM devoluciones_venta dv " +
                "LEFT JOIN terceros t ON t.id = dv.tercero_id " +
                "WHERE dv.id = ? AND dv.empresa_id = ? AND dv.deleted_at IS NULL";
        List<DevolucionVentaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(DevolucionVentaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<DevolucionVentaDetalleDto> listarDetalle(Long devolucionId) {
        String sql = "SELECT dvd.id, dvd.devolucion_id, dvd.factura_detalle_id, dvd.producto_id, " +
                "p.nombre AS nombre_producto, dvd.cantidad, dvd.precio_unitario, dvd.subtotal, dvd.total, dvd.activo " +
                "FROM devolucion_venta_detalle dvd " +
                "LEFT JOIN productos p ON p.id = dvd.producto_id " +
                "WHERE dvd.devolucion_id = ? AND dvd.deleted_at IS NULL " +
                "ORDER BY dvd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(DevolucionVentaDetalleDto.class), devolucionId);
    }
}
