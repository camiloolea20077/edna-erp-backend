package com.cloud_technological.edna_erp.modules.ventas.repositories.query;

import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.recibocaja.ReciboCajaTableDto;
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
public class ReciboCajaQueryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public PageImpl<ReciboCajaTableDto> listar(PageableDto<?> pageable, Long empresaId) {
        List<Object> params = new ArrayList<>();
        params.add(empresaId);
        StringBuilder where = new StringBuilder("WHERE rc.deleted_at IS NULL AND rc.empresa_id = ?");
        if (pageable.getSearch() != null && !pageable.getSearch().isBlank()) {
            where.append(" AND (rc.numero_documento ILIKE ? OR t.nombre ILIKE ?)");
            String q = "%" + pageable.getSearch() + "%";
            params.add(q);
            params.add(q);
        }
        String orderBy = (pageable.getOrder_by() != null && !pageable.getOrder_by().isBlank())
                ? pageable.getOrder_by() : "rc.fecha_documento";
        String order = "ASC".equalsIgnoreCase(pageable.getOrder()) ? "ASC" : "DESC";
        long page = pageable.getPage() != null ? pageable.getPage() : 0;
        long rows = pageable.getRows() != null ? pageable.getRows() : 10;
        long offset = page * rows;
        params.add(rows);
        params.add(offset);

        String sql = "SELECT rc.id, rc.empresa_id, rc.sede_id, rc.tercero_id, t.nombre AS nombre_tercero, " +
                "rc.numero_documento, rc.fecha_documento, rc.total, rc.activo, " +
                "COUNT(*) OVER() AS total_rows " +
                "FROM recibos_caja rc " +
                "LEFT JOIN terceros t ON t.id = rc.tercero_id " +
                where + " ORDER BY " + orderBy + " " + order + " LIMIT ? OFFSET ?";

        List<ReciboCajaTableDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ReciboCajaTableDto.class), params.toArray());
        long total = list.isEmpty() ? 0 : list.get(0).getTotalRows();
        return new PageImpl<>(list, PageRequest.of((int) page, (int) rows), total);
    }

    public Optional<ReciboCajaDto> obtenerPorId(Long id, Long empresaId) {
        String sql = "SELECT rc.id, rc.empresa_id, rc.sede_id, rc.tercero_id, t.nombre AS nombre_tercero, " +
                "rc.numero_documento, rc.fecha_documento, rc.total, rc.observaciones, " +
                "rc.activo, rc.created_at, rc.updated_at " +
                "FROM recibos_caja rc " +
                "LEFT JOIN terceros t ON t.id = rc.tercero_id " +
                "WHERE rc.id = ? AND rc.empresa_id = ? AND rc.deleted_at IS NULL";
        List<ReciboCajaDto> list = jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ReciboCajaDto.class), id, empresaId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<ReciboCajaDetalleDto> listarDetalle(Long reciboId) {
        String sql = "SELECT rd.id, rd.recibo_id, rd.cuenta_cobrar_id, cc.numero_documento AS numero_documento_cuenta_cobrar, " +
                "rd.valor_aplicado, rd.activo " +
                "FROM recibo_detalle rd " +
                "LEFT JOIN cuentas_cobrar cc ON cc.id = rd.cuenta_cobrar_id " +
                "WHERE rd.recibo_id = ? " +
                "ORDER BY rd.id ASC";
        return jdbcTemplate.query(sql,
                BeanPropertyRowMapper.newInstance(ReciboCajaDetalleDto.class), reciboId);
    }
}
