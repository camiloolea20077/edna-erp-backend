package com.cloud_technological.edna_erp.modules.ventas.repositories.query;

import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoTableDto;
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
public class PedidoQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<PedidoTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE p.deleted_at IS NULL AND p.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (p.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "p.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT p.id, p.empresa_id, p.sede_id, p.tercero_id, t.nombre AS nombre_tercero, " +
                "p.cotizacion_id, p.vendedor_id, p.numero_documento, p.fecha_documento, p.fecha_entrega, " +
                "p.estado_documento_id, p.subtotal, p.descuento_total, p.impuesto_total, p.total, p.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM pedidos p " +
                "LEFT JOIN terceros t ON t.id = p.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<PedidoTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(PedidoTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<PedidoDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT p.id, p.empresa_id, p.sede_id, p.tercero_id, t.nombre AS nombre_tercero, " +
                "p.cotizacion_id, p.vendedor_id, p.numero_documento, p.fecha_documento, p.fecha_entrega, " +
                "p.estado_documento_id, p.subtotal, p.descuento_total, p.impuesto_total, p.total, " +
                "p.observaciones, p.activo, p.created_at, p.updated_at " +
                "FROM pedidos p " +
                "LEFT JOIN terceros t ON t.id = p.tercero_id " +
                "WHERE p.id = ? AND p.empresa_id = ? AND p.deleted_at IS NULL";
        List<PedidoDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(PedidoDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<PedidoDetalleDto> listarDetalle(Long pedidoId) {
        String sql = "SELECT pd.id, pd.pedido_id, pd.producto_id, p.nombre AS nombre_producto, " +
                "pd.descripcion, pd.cantidad, pd.cantidad_despachada, pd.precio_unitario, pd.descuento_porcentaje, " +
                "pd.impuesto_id, pd.subtotal, pd.total, pd.activo " +
                "FROM pedido_detalle pd " +
                "LEFT JOIN productos p ON p.id = pd.producto_id " +
                "WHERE pd.pedido_id = ? AND pd.deleted_at IS NULL " +
                "ORDER BY pd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(PedidoDetalleDto.class), pedidoId);
    }
}
