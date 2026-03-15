package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentabancaria.CuentaBancariaTableDto;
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
public class CuentaBancariaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<CuentaBancariaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE cb.deleted_at IS NULL AND cb.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (cb.numero_cuenta ILIKE ? OR cb.nombre_titular ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "cb.nombre_titular";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT cb.id, cb.empresa_id, cb.banco_id, b.nombre AS nombre_banco, " +
                "cb.numero_cuenta, cb.tipo_cuenta, cb.nombre_titular, cb.saldo_actual, cb.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM cuentas_bancarias cb " +
                "LEFT JOIN bancos b ON b.id = cb.banco_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<CuentaBancariaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CuentaBancariaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<CuentaBancariaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT cb.id, cb.empresa_id, cb.banco_id, b.nombre AS nombre_banco, " +
                "cb.numero_cuenta, cb.tipo_cuenta, cb.nombre_titular, cb.saldo_actual, cb.activo, " +
                "cb.created_at, cb.updated_at " +
                "FROM cuentas_bancarias cb " +
                "LEFT JOIN bancos b ON b.id = cb.banco_id " +
                "WHERE cb.id = ? AND cb.empresa_id = ? AND cb.deleted_at IS NULL";
        List<CuentaBancariaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CuentaBancariaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
