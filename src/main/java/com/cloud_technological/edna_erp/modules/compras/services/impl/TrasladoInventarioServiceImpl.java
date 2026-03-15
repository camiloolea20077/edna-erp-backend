package com.cloud_technological.edna_erp.modules.compras.services.impl;

import com.cloud_technological.edna_erp.modules.compras.dto.traslado.CreateTrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.CreateTrasladoDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioDto;
import com.cloud_technological.edna_erp.modules.compras.dto.traslado.TrasladoInventarioTableDto;
import com.cloud_technological.edna_erp.modules.compras.entities.TrasladoInventarioDetalleEntity;
import com.cloud_technological.edna_erp.modules.compras.entities.TrasladoInventarioEntity;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.TrasladoInventarioDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.TrasladoInventarioJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.query.TrasladoInventarioQueryRepository;
import com.cloud_technological.edna_erp.modules.compras.services.TrasladoInventarioService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TrasladoInventarioServiceImpl implements TrasladoInventarioService {

    @Autowired private TrasladoInventarioJPARepository trasladoJPARepository;
    @Autowired private TrasladoInventarioDetalleJPARepository trasladoDetalleJPARepository;
    @Autowired private TrasladoInventarioQueryRepository trasladoQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<TrasladoInventarioTableDto> listar(PageableDto<?> pageable) {
        return trasladoQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public TrasladoInventarioDto obtenerPorId(Long id) {
        return trasladoQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Traslado no encontrado"));
    }

    @Override
    public TrasladoInventarioDto crear(CreateTrasladoInventarioDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (trasladoJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un traslado con el número de documento: " + dto.getNumeroDocumento());
        }

        TrasladoInventarioEntity entity = new TrasladoInventarioEntity();
        entity.setEmpresaId(empresaId);
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setSedeOrigenId(dto.getSedeOrigenId());
        entity.setBodegaOrigenId(dto.getBodegaOrigenId());
        entity.setSedeDestinoId(dto.getSedeDestinoId());
        entity.setBodegaDestinoId(dto.getBodegaDestinoId());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        TrasladoInventarioEntity saved = trasladoJPARepository.save(entity);

        for (CreateTrasladoDetalleDto det : dto.getDetalle()) {
            TrasladoInventarioDetalleEntity detEntity = new TrasladoInventarioDetalleEntity();
            detEntity.setTrasladoId(saved.getId());
            detEntity.setProductoId(det.getProductoId());
            detEntity.setCantidad(det.getCantidad());
            BigDecimal costoUnitario = det.getCostoUnitario() != null ? det.getCostoUnitario() : BigDecimal.ZERO;
            detEntity.setCostoUnitario(costoUnitario);
            detEntity.setCostoTotal(det.getCantidad().multiply(costoUnitario));
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            trasladoDetalleJPARepository.save(detEntity);
        }

        return obtenerPorId(saved.getId());
    }

    @Override
    public TrasladoInventarioDto aplicar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        TrasladoInventarioEntity entity = trasladoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Traslado no encontrado"));

        if (entity.getFechaAplicacion() != null) {
            throw new GlobalException(HttpStatus.CONFLICT, "El traslado ya fue aplicado");
        }

        entity.setFechaAplicacion(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);

        Long sedeOrigenId = entity.getSedeOrigenId();
        Long bodegaOrigenId = entity.getBodegaOrigenId();
        Long sedeDestinoId = entity.getSedeDestinoId();
        Long bodegaDestinoId = entity.getBodegaDestinoId();
        String numeroDoc = entity.getNumeroDocumento();

        List<TrasladoInventarioDetalleEntity> detalles =
                trasladoDetalleJPARepository.findByTrasladoIdAndDeletedAtIsNull(id);

        for (TrasladoInventarioDetalleEntity det : detalles) {
            Long productoId = det.getProductoId();
            BigDecimal cantidad = det.getCantidad();
            BigDecimal costoUnitario = det.getCostoUnitario() != null ? det.getCostoUnitario() : BigDecimal.ZERO;
            BigDecimal costoTotal = det.getCostoTotal() != null ? det.getCostoTotal() : BigDecimal.ZERO;
            LocalDateTime now = LocalDateTime.now();

            // INSERT movimiento salida (origen)
            jdbcTemplate.update(
                    "INSERT INTO movimientos_inventario (empresa_id, sede_id, bodega_id, producto_id, tipo_movimiento_id, " +
                    "fecha_movimiento, documento_origen, modulo_origen, cantidad, costo_unitario, costo_total, " +
                    "activo, created_at, created_by) VALUES (?,?,?,?,NULL,?,?,?,?,?,?,1,?,?)",
                    empresaId, sedeOrigenId, bodegaOrigenId, productoId,
                    now, numeroDoc, "TRASLADOS",
                    cantidad.negate(), costoUnitario, costoTotal.negate(),
                    now, usuarioId);

            // INSERT movimiento entrada (destino)
            jdbcTemplate.update(
                    "INSERT INTO movimientos_inventario (empresa_id, sede_id, bodega_id, producto_id, tipo_movimiento_id, " +
                    "fecha_movimiento, documento_origen, modulo_origen, cantidad, costo_unitario, costo_total, " +
                    "activo, created_at, created_by) VALUES (?,?,?,?,NULL,?,?,?,?,?,?,1,?,?)",
                    empresaId, sedeDestinoId, bodegaDestinoId, productoId,
                    now, numeroDoc, "TRASLADOS",
                    cantidad, costoUnitario, costoTotal,
                    now, usuarioId);

            // UPDATE inventario_sede origen (subtract)
            jdbcTemplate.update(
                    "UPDATE inventario_sede SET stock_actual = stock_actual + ?, " +
                    "stock_disponible = stock_actual + ? - stock_reservado, " +
                    "ultima_salida_at = ?, updated_at = ?, updated_by = ? " +
                    "WHERE empresa_id = ? AND sede_id = ? " +
                    "AND (bodega_id = ? OR (bodega_id IS NULL AND ? IS NULL)) AND producto_id = ?",
                    cantidad.negate(), cantidad.negate(),
                    now, now, usuarioId,
                    empresaId, sedeOrigenId, bodegaOrigenId, bodegaOrigenId, productoId);

            // UPSERT inventario_sede destino (add)
            jdbcTemplate.update(
                    "INSERT INTO inventario_sede (empresa_id, sede_id, bodega_id, producto_id, stock_actual, " +
                    "stock_reservado, stock_disponible, costo_promedio, activo, created_at, created_by) " +
                    "VALUES (?,?,?,?,?,0,?,0,1,?,?) " +
                    "ON CONFLICT ON CONSTRAINT uq_inventario_sede DO UPDATE SET " +
                    "stock_actual = inventario_sede.stock_actual + EXCLUDED.stock_actual, " +
                    "stock_disponible = inventario_sede.stock_actual + EXCLUDED.stock_actual - inventario_sede.stock_reservado, " +
                    "ultima_entrada_at = now(), updated_at = now(), updated_by = EXCLUDED.created_by",
                    empresaId, sedeDestinoId, bodegaDestinoId, productoId,
                    cantidad, cantidad,
                    now, usuarioId);
        }

        trasladoJPARepository.save(entity);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        TrasladoInventarioEntity entity = trasladoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Traslado no encontrado"));
        if (entity.getFechaAplicacion() != null) {
            throw new GlobalException(HttpStatus.CONFLICT, "No se puede eliminar un traslado ya aplicado");
        }
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        trasladoJPARepository.save(entity);
    }
}
