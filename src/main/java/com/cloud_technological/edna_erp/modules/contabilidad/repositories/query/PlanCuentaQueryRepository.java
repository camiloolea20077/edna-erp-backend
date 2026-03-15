package com.cloud_technological.edna_erp.modules.contabilidad.repositories.query;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.plancuenta.PlanCuentaTableDto;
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
public class PlanCuentaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<PlanCuentaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE pc.deleted_at IS NULL AND pc.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (pc.codigo ILIKE ? OR pc.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT pc.id, pc.empresa_id, pc.cuenta_padre_id, " +
                "padre.codigo AS codigo_cuenta_padre, padre.nombre AS nombre_cuenta_padre, " +
                "pc.codigo, pc.nombre, pc.naturaleza, pc.tipo, pc.nivel, pc.permite_movimientos, pc.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM plan_cuentas pc " +
                "LEFT JOIN plan_cuentas padre ON padre.id = pc.cuenta_padre_id " +
                where + " ORDER BY pc.codigo ASC LIMIT ? OFFSET ?";

        List<PlanCuentaTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PlanCuentaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<PlanCuentaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT pc.id, pc.empresa_id, pc.cuenta_padre_id, " +
                "padre.codigo AS codigo_cuenta_padre, padre.nombre AS nombre_cuenta_padre, " +
                "pc.codigo, pc.nombre, pc.naturaleza, pc.tipo, pc.nivel, pc.permite_movimientos, pc.activo, " +
                "pc.created_at, pc.updated_at " +
                "FROM plan_cuentas pc " +
                "LEFT JOIN plan_cuentas padre ON padre.id = pc.cuenta_padre_id " +
                "WHERE pc.id = ? AND pc.empresa_id = ? AND pc.deleted_at IS NULL";
        List<PlanCuentaDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PlanCuentaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<PlanCuentaTableDto> listarPorPadre(Long empresaId, Long cuentaPadreId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        String padreCondition;
        if (cuentaPadreId == null) {
            padreCondition = "AND pc.cuenta_padre_id IS NULL";
        } else {
            padreCondition = "AND pc.cuenta_padre_id = ?";
            params.add(cuentaPadreId);
        }
        String sql = "SELECT pc.id, pc.empresa_id, pc.cuenta_padre_id, " +
                "padre.codigo AS codigo_cuenta_padre, padre.nombre AS nombre_cuenta_padre, " +
                "pc.codigo, pc.nombre, pc.naturaleza, pc.tipo, pc.nivel, pc.permite_movimientos, pc.activo, " +
                "0 AS total_rows " +
                "FROM plan_cuentas pc " +
                "LEFT JOIN plan_cuentas padre ON padre.id = pc.cuenta_padre_id " +
                "WHERE pc.deleted_at IS NULL AND pc.empresa_id = ? " +
                padreCondition + " ORDER BY pc.codigo ASC";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(PlanCuentaTableDto.class), params.toArray());
    }
}
