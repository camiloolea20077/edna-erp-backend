package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.conciliacion.ConciliacionBancariaTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ConciliacionBancariaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<ConciliacionBancariaTableDto> listar(PageableDto<?> pageable, Long empresaId, Long cuentaBancariaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder(
                "WHERE cb2.deleted_at IS NULL AND cb2.empresa_id = ?");
        if (cuentaBancariaId != null) {
            where.append(" AND cb.cuenta_bancaria_id = ?");
            params.add(cuentaBancariaId);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "cb.fecha_conciliacion";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT cb.id, cb.cuenta_bancaria_id, cb.fecha_conciliacion, cb.saldo_extracto, " +
                "cb.saldo_sistema, cb.diferencia, cb.activo, COUNT(*) OVER() AS total_rows " +
                "FROM conciliaciones_bancarias cb " +
                "JOIN cuentas_bancarias cb2 ON cb2.id = cb.cuenta_bancaria_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<ConciliacionBancariaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ConciliacionBancariaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }
}
