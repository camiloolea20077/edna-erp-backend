package com.cloud_technological.edna_erp.modules.compras.repositories.query;

import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorTableDto;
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
public class FacturaProveedorQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<FacturaProveedorTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE fp.deleted_at IS NULL AND fp.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (fp.numero_documento ILIKE ? OR fp.numero_factura_ext ILIKE ? OR t.razon_social ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "fp.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT fp.id, fp.empresa_id, fp.numero_documento, fp.numero_factura_ext, " +
                "fp.fecha_documento, fp.fecha_vencimiento, t.razon_social AS nombre_proveedor, " +
                "li.nombre AS nombre_estado, fp.total, fp.saldo_pendiente, fp.activo, COUNT(*) OVER() AS total_rows " +
                "FROM facturas_proveedor fp " +
                "LEFT JOIN terceros t ON t.id = fp.tercero_id " +
                "LEFT JOIN sedes s ON s.id = fp.sede_id " +
                "LEFT JOIN lista_items li ON li.id = fp.estado_documento_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<FacturaProveedorTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(FacturaProveedorTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<FacturaProveedorDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT fp.id, fp.empresa_id, fp.sede_id, fp.tercero_id, fp.orden_compra_id, " +
                "fp.numero_documento, fp.numero_factura_ext, fp.fecha_documento, fp.fecha_vencimiento, " +
                "fp.estado_documento_id, fp.subtotal, fp.descuento_total, fp.impuesto_total, " +
                "fp.retencion_total, fp.total, fp.saldo_pendiente, fp.observaciones, " +
                "fp.activo, fp.created_at, fp.updated_at, " +
                "t.razon_social AS nombre_proveedor, s.nombre AS nombre_sede, li.nombre AS nombre_estado " +
                "FROM facturas_proveedor fp " +
                "LEFT JOIN terceros t ON t.id = fp.tercero_id " +
                "LEFT JOIN sedes s ON s.id = fp.sede_id " +
                "LEFT JOIN lista_items li ON li.id = fp.estado_documento_id " +
                "WHERE fp.id = ? AND fp.empresa_id = ? AND fp.deleted_at IS NULL";
        List<FacturaProveedorDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(FacturaProveedorDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<FacturaProveedorDetalleDto> listarDetalle(Long facturaProveedorId) {
        String sql = "SELECT fpd.id, fpd.factura_proveedor_id, fpd.producto_id, p.nombre AS nombre_producto, " +
                "fpd.descripcion, fpd.cantidad, fpd.precio_unitario, fpd.descuento_porcentaje, " +
                "fpd.impuesto_porcentaje, fpd.subtotal, fpd.total, fpd.activo " +
                "FROM factura_proveedor_detalle fpd " +
                "LEFT JOIN productos p ON p.id = fpd.producto_id " +
                "WHERE fpd.factura_proveedor_id = ? AND fpd.deleted_at IS NULL " +
                "ORDER BY fpd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(FacturaProveedorDetalleDto.class), facturaProveedorId);
    }
}
