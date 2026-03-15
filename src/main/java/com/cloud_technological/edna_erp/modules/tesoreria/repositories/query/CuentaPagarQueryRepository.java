package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.cuentapagar.CuentaPagarTableDto;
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
public class CuentaPagarQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<CuentaPagarTableDto> listar(PageableDto<?> pageable, Long empresaId, Long terceroId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE cp.deleted_at IS NULL AND cp.empresa_id = ?");
        if (terceroId != null) {
            where.append(" AND cp.tercero_id = ?");
            params.add(terceroId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (cp.numero_documento ILIKE ?)");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "cp.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT cp.id, cp.empresa_id, cp.sede_id, cp.tercero_id, t.nombre AS nombre_tercero, " +
                "cp.factura_proveedor_id, cp.fecha_documento, cp.fecha_vencimiento, cp.numero_documento, " +
                "cp.valor_original, cp.saldo_actual, cp.activo, COUNT(*) OVER() AS total_rows " +
                "FROM cuentas_pagar cp " +
                "LEFT JOIN terceros t ON t.id = cp.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<CuentaPagarTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CuentaPagarTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<CuentaPagarDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT cp.id, cp.empresa_id, cp.sede_id, cp.tercero_id, t.nombre AS nombre_tercero, " +
                "cp.factura_proveedor_id, cp.fecha_documento, cp.fecha_vencimiento, cp.numero_documento, " +
                "cp.valor_original, cp.saldo_actual, cp.activo, cp.created_at " +
                "FROM cuentas_pagar cp " +
                "LEFT JOIN terceros t ON t.id = cp.tercero_id " +
                "WHERE cp.id = ? AND cp.empresa_id = ? AND cp.deleted_at IS NULL";
        List<CuentaPagarDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(CuentaPagarDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
