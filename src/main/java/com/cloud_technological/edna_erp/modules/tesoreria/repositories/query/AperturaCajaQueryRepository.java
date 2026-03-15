package com.cloud_technological.edna_erp.modules.tesoreria.repositories.query;

import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaDto;
import com.cloud_technological.edna_erp.modules.tesoreria.dto.aperturacaja.AperturaCajaTableDto;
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
public class AperturaCajaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<AperturaCajaTableDto> listar(PageableDto<?> pageable, Long empresaId, Long cajaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE a.deleted_at IS NULL AND ca.empresa_id = ?");
        if (cajaId != null) {
            where.append(" AND a.caja_id = ?");
            params.add(cajaId);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "a.fecha_apertura";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT a.id, a.caja_id, ca.nombre AS nombre_caja, a.usuario_id, " +
                "a.fecha_apertura, a.fecha_cierre, a.saldo_inicial, a.saldo_final, a.estado, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM aperturas_caja a " +
                "JOIN cajas ca ON ca.id = a.caja_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<AperturaCajaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(AperturaCajaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<AperturaCajaDto> obtenerPorId(Long id) {
        String sql = "SELECT a.id, a.caja_id, ca.nombre AS nombre_caja, a.usuario_id, " +
                "a.fecha_apertura, a.fecha_cierre, a.saldo_inicial, a.saldo_final, a.estado, " +
                "a.observaciones, a.created_at " +
                "FROM aperturas_caja a " +
                "JOIN cajas ca ON ca.id = a.caja_id " +
                "WHERE a.id = ? AND a.deleted_at IS NULL";
        List<AperturaCajaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(AperturaCajaDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
