package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDetalleDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.egreso.EgresoTableDto;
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
public class EgresoQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<EgresoTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE e.deleted_at IS NULL AND e.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (e.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "e.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT e.id, e.empresa_id, e.sede_id, e.tercero_id, t.nombre AS nombre_tercero, " +
                "e.numero_documento, e.fecha_documento, e.total, e.activo, COUNT(*) OVER() AS total_rows " +
                "FROM egresos e " +
                "LEFT JOIN terceros t ON t.id = e.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<EgresoTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(EgresoTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<EgresoDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT e.id, e.empresa_id, e.sede_id, e.tercero_id, t.nombre AS nombre_tercero, " +
                "e.numero_documento, e.fecha_documento, e.total, e.observaciones, e.activo, " +
                "e.created_at, e.updated_at " +
                "FROM egresos e " +
                "LEFT JOIN terceros t ON t.id = e.tercero_id " +
                "WHERE e.id = ? AND e.empresa_id = ? AND e.deleted_at IS NULL";
        List<EgresoDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(EgresoDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<EgresoDetalleDto> listarDetalle(Long egresoId) {
        String sql = "SELECT ed.id, ed.egreso_id, ed.cuenta_pagar_id, " +
                "cp.numero_documento AS numero_documento_cuenta_pagar, " +
                "ed.valor_aplicado, ed.activo " +
                "FROM egreso_detalle ed " +
                "LEFT JOIN cuentas_pagar cp ON cp.id = ed.cuenta_pagar_id " +
                "WHERE ed.egreso_id = ?";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(EgresoDetalleDto.class), egresoId);
    }
}
