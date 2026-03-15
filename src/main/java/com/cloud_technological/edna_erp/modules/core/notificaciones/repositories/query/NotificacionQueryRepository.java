package com.cloud_technological.edna_erp.modules.core.notificaciones.repositories.query;

import com.cloud_technological.edna_erp.modules.core.notificaciones.dto.NotificacionTableDto;
import com.cloud_technological.edna_erp.utils.PageableDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NotificacionQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<NotificacionTableDto> listar(PageableDto<?> pageable, Long empresaId, Long usuarioId) {
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;

        String sql = "SELECT id, empresa_id, usuario_id, titulo, mensaje, tipo, leida, activo, created_at, updated_at, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM notificaciones " +
                "WHERE empresa_id = ? AND usuario_id = ? AND activo = 1 " +
                "ORDER BY created_at DESC LIMIT ? OFFSET ?";

        List<NotificacionTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(NotificacionTableDto.class),
                empresaId, usuarioId, rows, offset);
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }
}
