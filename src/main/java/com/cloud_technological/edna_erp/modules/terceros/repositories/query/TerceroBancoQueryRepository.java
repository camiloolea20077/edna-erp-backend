package com.cloud_technological.edna_erp.modules.terceros.repositories.query;

import com.cloud_technological.edna_erp.modules.terceros.dto.tercerobancos.TerceroBancoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TerceroBancoQueryRepository {

    @Autowired private JdbcTemplate jdbcTemplate;

    public List<TerceroBancoDto> listarPorTercero(Long terceroId) {
        String sql = "SELECT tb.id, tb.tercero_id, tb.banco_id, b.nombre AS nombre_banco, " +
                "tb.tipo_cuenta_id, li.nombre AS nombre_tipo_cuenta, tb.numero_cuenta, " +
                "tb.titular, tb.es_principal, tb.activo, tb.created_at, tb.updated_at " +
                "FROM terceros_bancos tb " +
                "JOIN bancos b ON b.id = tb.banco_id " +
                "LEFT JOIN lista_items li ON li.id = tb.tipo_cuenta_id " +
                "WHERE tb.tercero_id = ? AND tb.deleted_at IS NULL ORDER BY tb.es_principal DESC";
        return jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(TerceroBancoDto.class), terceroId);
    }

    public Optional<TerceroBancoDto> obtenerPorId(Long id) {
        String sql = "SELECT tb.id, tb.tercero_id, tb.banco_id, b.nombre AS nombre_banco, " +
                "tb.tipo_cuenta_id, li.nombre AS nombre_tipo_cuenta, tb.numero_cuenta, " +
                "tb.titular, tb.es_principal, tb.activo, tb.created_at, tb.updated_at " +
                "FROM terceros_bancos tb " +
                "JOIN bancos b ON b.id = tb.banco_id " +
                "LEFT JOIN lista_items li ON li.id = tb.tipo_cuenta_id " +
                "WHERE tb.id = ? AND tb.deleted_at IS NULL";
        List<TerceroBancoDto> list = jdbcTemplate.query(sql, BeanPropertyRowMapper.newInstance(TerceroBancoDto.class), id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
