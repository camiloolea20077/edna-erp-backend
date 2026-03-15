package com.cloud_technological.edna_erp.modules.contabilidad.repositories.query;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDetalleDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteTableDto;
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
public class ComprobanteQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<ComprobanteTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE c.deleted_at IS NULL AND c.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (c.numero_documento ILIKE ? OR c.descripcion ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT c.id, c.empresa_id, c.sede_id, c.periodo_id, p.nombre AS nombre_periodo, " +
                "c.tipo_comprobante_id, c.numero_documento, c.fecha_documento, c.fecha_contable, " +
                "c.descripcion, c.total_debito, c.total_credito, c.modulo_origen, c.documento_origen, " +
                "c.estado, c.activo, COUNT(*) OVER() AS total_rows " +
                "FROM comprobantes c " +
                "LEFT JOIN periodos_contables p ON p.id = c.periodo_id " +
                where + " ORDER BY c.fecha_contable DESC LIMIT ? OFFSET ?";

        List<ComprobanteTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ComprobanteTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<ComprobanteDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT c.id, c.empresa_id, c.sede_id, c.periodo_id, p.nombre AS nombre_periodo, " +
                "c.tipo_comprobante_id, c.numero_documento, c.fecha_documento, c.fecha_contable, " +
                "c.descripcion, c.total_debito, c.total_credito, c.modulo_origen, c.documento_origen, " +
                "c.estado, c.activo, c.created_at, c.updated_at " +
                "FROM comprobantes c " +
                "LEFT JOIN periodos_contables p ON p.id = c.periodo_id " +
                "WHERE c.id = ? AND c.empresa_id = ? AND c.deleted_at IS NULL";
        List<ComprobanteDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ComprobanteDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<ComprobanteDetalleDto> listarDetalle(Long comprobanteId) {
        String sql = "SELECT cd.id, cd.comprobante_id, cd.cuenta_id, pc.codigo AS codigo_cuenta, pc.nombre AS nombre_cuenta, " +
                "cd.centro_costo_id, cc.nombre AS nombre_centro_costo, " +
                "cd.descripcion, cd.debito, cd.credito, cd.tercero_id, t.nombre AS nombre_tercero, cd.activo " +
                "FROM comprobante_detalle cd " +
                "LEFT JOIN plan_cuentas pc ON pc.id = cd.cuenta_id " +
                "LEFT JOIN centros_costo cc ON cc.id = cd.centro_costo_id " +
                "LEFT JOIN terceros t ON t.id = cd.tercero_id " +
                "WHERE cd.comprobante_id = ?";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(ComprobanteDetalleDto.class), comprobanteId);
    }
}
