package com.cloud_technological.edna_erp.modules.core.auditoria.repositories.query;

import com.cloud_technological.edna_erp.modules.core.auditoria.dto.AuditoriaLogTableDto;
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
public class AuditoriaLogQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<AuditoriaLogTableDto> listar(PageableDto<?> pageable, Long empresaId, String tabla) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE al.empresa_id = ?");
        if (tabla != null && !tabla.isBlank()) {
            where.append(" AND al.tabla = ?");
            params.add(tabla);
        }
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT al.id, al.empresa_id, al.usuario_id, al.tabla, al.accion, al.registro_id, " +
                "al.valores_anteriores, al.valores_nuevos, al.ip, al.user_agent, al.created_at, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM auditoria_log al " +
                where + " ORDER BY al.created_at DESC LIMIT ? OFFSET ?";

        List<AuditoriaLogTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(AuditoriaLogTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }
}
