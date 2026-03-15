package com.cloud_technological.edna_erp.modules.terceros.repositories.query;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroDto;
import com.cloud_technological.edna_erp.modules.terceros.dto.tercero.TerceroTableDto;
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
public class TerceroQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public PageImpl<TerceroTableDto> listar(PageableDto<?> pageable, Long empresaId, Long tipoTerceroId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE t.deleted_at IS NULL AND t.empresa_id = ?");
        if (tipoTerceroId != null) {
            where.append(" AND t.tipo_tercero_id = ?");
            params.add(tipoTerceroId);
        }
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (t.numero_documento ILIKE ? OR t.nombre ILIKE ? OR t.apellido ILIKE ? OR t.razon_social ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q); params.add(q); params.add(q); params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "t.id";
        String order = "DESC".equalsIgnoreCase(pageable.getOrder()) ? "DESC" : "ASC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT t.id, t.empresa_id, t.numero_documento, t.digito_verificacion, " +
                "t.nombre, t.apellido, t.razon_social, t.telefono, t.celular, t.email, " +
                "li_tipo.nombre AS nombre_tipo_tercero, li_doc.nombre AS nombre_tipo_documento, " +
                "c.nombre AS nombre_ciudad, t.activo, COUNT(*) OVER() AS total_rows " +
                "FROM terceros t " +
                "LEFT JOIN lista_items li_tipo ON li_tipo.id = t.tipo_tercero_id " +
                "LEFT JOIN lista_items li_doc ON li_doc.id = t.tipo_documento_id " +
                "LEFT JOIN ciudades c ON c.id = t.ciudad_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<TerceroTableDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(TerceroTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<TerceroDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT t.id, t.empresa_id, t.tipo_tercero_id, li_tipo.nombre AS nombre_tipo_tercero, " +
                "t.tipo_documento_id, li_doc.nombre AS nombre_tipo_documento, " +
                "t.numero_documento, t.digito_verificacion, t.nombre, t.apellido, t.razon_social, " +
                "t.telefono, t.celular, t.email, t.direccion, t.pais_id, p.nombre AS nombre_pais, " +
                "t.departamento_id, d.nombre AS nombre_departamento, t.ciudad_id, c.nombre AS nombre_ciudad, " +
                "t.fecha_nacimiento, t.contacto_principal, t.observaciones, t.activo, t.created_at, t.updated_at " +
                "FROM terceros t " +
                "LEFT JOIN lista_items li_tipo ON li_tipo.id = t.tipo_tercero_id " +
                "LEFT JOIN lista_items li_doc ON li_doc.id = t.tipo_documento_id " +
                "LEFT JOIN paises p ON p.id = t.pais_id " +
                "LEFT JOIN departamentos d ON d.id = t.departamento_id " +
                "LEFT JOIN ciudades c ON c.id = t.ciudad_id " +
                "WHERE t.id = ? AND t.empresa_id = ? AND t.deleted_at IS NULL";
        List<TerceroDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(TerceroDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
