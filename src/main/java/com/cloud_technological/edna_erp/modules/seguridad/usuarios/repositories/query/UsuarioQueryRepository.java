package com.cloud_technological.edna_erp.modules.seguridad.usuarios.repositories.query;

import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioTableDto;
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
public class UsuarioQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<UsuarioTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT u.id, u.email, u.nombres, u.apellidos, u.telefono,
                       u.estado_acceso, u.activo, u.ultimo_acceso_at,
                       s.nombre AS nombre_sede,
                       r.nombre AS nombre_rol,
                       COUNT(*) OVER() AS total_rows
                FROM usuarios u
                LEFT JOIN sedes s ON s.id = u.sede_id
                LEFT JOIN usuario_roles ur ON ur.usuario_id = u.id AND ur.activo = 1 AND ur.deleted_at IS NULL
                LEFT JOIN roles r ON r.id = ur.rol_id
                WHERE u.deleted_at IS NULL AND u.empresa_id = ?
                """);
        params.add(empresaId);

        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            sql.append(" AND (u.nombres ILIKE ? OR u.apellidos ILIKE ? OR u.email ILIKE ?)");
            String s = "%" + pageable.getSearch().trim() + "%";
            params.add(s);
            params.add(s);
            params.add(s);
        }

        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "u.nombres";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageable.getRows());
        params.add((pageable.getPage() - 1) * pageable.getRows());

        List<UsuarioTableDto> items = jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(UsuarioTableDto.class), params.toArray());
        long total = items.isEmpty() ? 0L : items.get(0).getTotalRows();
        return new PageImpl<>(items,
                PageRequest.of((int) (pageable.getPage() - 1), (int) (long) pageable.getRows()), total);
    }

    public Optional<UsuarioDto> obtenerPorId(Long id, Long empresaId) {
        String sql = """
                SELECT u.id, u.empresa_id, u.sede_id, u.email, u.nombres, u.apellidos,
                       u.telefono, u.estado_acceso, u.activo, u.ultimo_acceso_at,
                       u.requiere_2fa, u.created_at, u.updated_at,
                       s.nombre AS nombre_sede,
                       e.nombre AS nombre_empresa,
                       r.id AS rol_id, r.nombre AS nombre_rol
                FROM usuarios u
                LEFT JOIN sedes s ON s.id = u.sede_id
                LEFT JOIN empresas e ON e.id = u.empresa_id
                LEFT JOIN usuario_roles ur ON ur.usuario_id = u.id AND ur.activo = 1 AND ur.deleted_at IS NULL
                LEFT JOIN roles r ON r.id = ur.rol_id
                WHERE u.id = ? AND u.empresa_id = ? AND u.deleted_at IS NULL
                """;
        List<UsuarioDto> result = jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(UsuarioDto.class), id, empresaId);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }
}
