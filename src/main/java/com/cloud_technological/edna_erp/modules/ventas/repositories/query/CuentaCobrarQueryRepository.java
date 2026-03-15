package com.cloud_technological.edna_erp.modules.ventas.repositories.query;

import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cuentacobrar.CuentaCobrarTableDto;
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
public class CuentaCobrarQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<CuentaCobrarTableDto> listar(PageableDto<?> pageable, Long empresaId, Long terceroId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE cc.empresa_id = ?");
        if (terceroId != null) {
            where.append(" AND cc.tercero_id = ?");
            params.add(terceroId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (cc.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "cc.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT cc.id, cc.empresa_id, cc.sede_id, cc.tercero_id, t.nombre AS nombre_tercero, " +
                "cc.factura_id, cc.fecha_documento, cc.fecha_vencimiento, cc.numero_documento, " +
                "cc.valor_original, cc.saldo_actual, cc.activo, COUNT(*) OVER() AS total_rows " +
                "FROM cuentas_cobrar cc " +
                "LEFT JOIN terceros t ON t.id = cc.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<CuentaCobrarTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CuentaCobrarTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<CuentaCobrarDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT cc.id, cc.empresa_id, cc.sede_id, cc.tercero_id, t.nombre AS nombre_tercero, " +
                "cc.factura_id, cc.fecha_documento, cc.fecha_vencimiento, cc.numero_documento, " +
                "cc.valor_original, cc.saldo_actual, cc.activo, cc.created_at " +
                "FROM cuentas_cobrar cc " +
                "LEFT JOIN terceros t ON t.id = cc.tercero_id " +
                "WHERE cc.id = ? AND cc.empresa_id = ?";
        List<CuentaCobrarDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CuentaCobrarDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
