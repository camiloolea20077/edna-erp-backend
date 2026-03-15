package com.cloud_technological.edna_erp.modules.compras.repositories.query;

import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioTableDto;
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
public class TrasladoInventarioQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<TrasladoInventarioTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE t.deleted_at IS NULL AND t.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND t.numero_documento ILIKE ?");
            params.add("%" + pageable.getSearch() + "%");
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "t.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT t.id, t.empresa_id, t.numero_documento, t.fecha_documento, " +
                "s_orig.nombre AS nombre_sede_origen, s_dest.nombre AS nombre_sede_destino, " +
                "li.nombre AS nombre_estado, t.activo, COUNT(*) OVER() AS total_rows " +
                "FROM traslado_inventario t " +
                "LEFT JOIN sedes s_orig ON s_orig.id = t.sede_origen_id " +
                "LEFT JOIN sedes s_dest ON s_dest.id = t.sede_destino_id " +
                "LEFT JOIN lista_items li ON li.id = t.estado_documento_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<TrasladoInventarioTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(TrasladoInventarioTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<TrasladoInventarioDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT t.id, t.empresa_id, t.numero_documento, t.fecha_documento, t.fecha_aplicacion, " +
                "t.sede_origen_id, t.bodega_origen_id, t.sede_destino_id, t.bodega_destino_id, " +
                "t.estado_documento_id, t.observaciones, t.activo, t.created_at, t.updated_at, " +
                "s_orig.nombre AS nombre_sede_origen, s_dest.nombre AS nombre_sede_destino, " +
                "li.nombre AS nombre_estado " +
                "FROM traslado_inventario t " +
                "LEFT JOIN sedes s_orig ON s_orig.id = t.sede_origen_id " +
                "LEFT JOIN sedes s_dest ON s_dest.id = t.sede_destino_id " +
                "LEFT JOIN lista_items li ON li.id = t.estado_documento_id " +
                "WHERE t.id = ? AND t.empresa_id = ? AND t.deleted_at IS NULL";
        List<TrasladoInventarioDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(TrasladoInventarioDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
