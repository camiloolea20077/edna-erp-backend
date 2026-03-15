package com.cloud_technological.edna_erp.modules.terceros.repositories.query;

import com.cloud_technological.edna_erp.modules.terceros.dto.contacto.TerceroContactoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TerceroContactoQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public List<TerceroContactoDto> listarPorTercero(Long terceroId) {
        String sql = "SELECT id, tercero_id, nombre, cargo, telefono, celular, email, es_principal, activo, " +
                "created_at, updated_at FROM terceros_contactos " +
                "WHERE tercero_id = ? AND deleted_at IS NULL ORDER BY es_principal DESC, nombre ASC";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(TerceroContactoDto.class), terceroId);
    }

    public Optional<TerceroContactoDto> obtenerPorId(Long id) {
        String sql = "SELECT id, tercero_id, nombre, cargo, telefono, celular, email, es_principal, activo, " +
                "created_at, updated_at FROM terceros_contactos WHERE id = ? AND deleted_at IS NULL";
        List<TerceroContactoDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(TerceroContactoDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
