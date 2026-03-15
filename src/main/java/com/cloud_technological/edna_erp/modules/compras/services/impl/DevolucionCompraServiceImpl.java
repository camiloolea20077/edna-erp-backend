package com.cloud_technological.edna_erp.modules.compras.services.impl;

import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.CreateDevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.devolucioncompra.DevolucionCompraTableDto;
import com.cloud_technological.edna_erp.modules.compras.entities.DevolucionCompraDetalleEntity;
import com.cloud_technological.edna_erp.modules.compras.entities.DevolucionCompraEntity;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.DevolucionCompraDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.DevolucionCompraJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.query.DevolucionCompraQueryRepository;
import com.cloud_technological.edna_erp.modules.compras.services.DevolucionCompraService;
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
public class DevolucionCompraServiceImpl implements DevolucionCompraService {

    @Autowired private DevolucionCompraJPARepository devolucionJPARepository;
    @Autowired private DevolucionCompraDetalleJPARepository devolucionDetalleJPARepository;
    @Autowired private DevolucionCompraQueryRepository devolucionQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<DevolucionCompraTableDto> listar(PageableDto<?> pageable) {
        return devolucionQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public DevolucionCompraDto obtenerPorId(Long id) {
        return devolucionQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Devolución de compra no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DevolucionCompraDetalleDto> listarDetalle(Long devolucionId) {
        return devolucionQueryRepository.listarDetalle(devolucionId);
    }

    @Override
    public DevolucionCompraDto crear(CreateDevolucionCompraDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (devolucionJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una devolución con el número de documento: " + dto.getNumeroDocumento());
        }

        // Calculate totals
        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreateDevolucionCompraDto.DetalleDto det : dto.getDetalle()) {
            BigDecimal subtotal = det.getCantidad().multiply(det.getPrecioUnitario());
            subtotalSum = subtotalSum.add(subtotal);
            totalSum = totalSum.add(subtotal);
        }

        // Save header
        DevolucionCompraEntity entity = new DevolucionCompraEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setFacturaProveedorId(dto.getFacturaProveedorId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setMotivo(dto.getMotivo());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setSubtotal(subtotalSum);
        entity.setImpuestoTotal(BigDecimal.ZERO);
        entity.setTotal(totalSum);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        DevolucionCompraEntity saved = devolucionJPARepository.save(entity);
        Long savedId = saved.getId();
        Long sedeId = dto.getSedeId();

        // Save detalle and insert exit movements
        for (CreateDevolucionCompraDto.DetalleDto det : dto.getDetalle()) {
            BigDecimal subtotal = det.getCantidad().multiply(det.getPrecioUnitario());

            DevolucionCompraDetalleEntity detEntity = new DevolucionCompraDetalleEntity();
            detEntity.setDevolucionId(savedId);
            detEntity.setFacturaProveedorDetalleId(det.getFacturaProveedorDetalleId());
            detEntity.setProductoId(det.getProductoId());
            detEntity.setCantidad(det.getCantidad());
            detEntity.setPrecioUnitario(det.getPrecioUnitario());
            detEntity.setSubtotal(subtotal);
            detEntity.setTotal(subtotal);
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            devolucionDetalleJPARepository.save(detEntity);

            // INSERT movimiento salida (EXIT) for returned products
            if (det.getProductoId() != null) {
                LocalDateTime now = LocalDateTime.now();
                jdbcTemplate.update(
                        "INSERT INTO movimientos_inventario (empresa_id, sede_id, bodega_id, producto_id, tipo_movimiento_id, " +
                        "fecha_movimiento, documento_origen, modulo_origen, cantidad, costo_unitario, costo_total, " +
                        "activo, created_at, created_by) VALUES (?,?,NULL,?,NULL,?,?,?,?,?,?,1,?,?)",
                        empresaId, sedeId, det.getProductoId(),
                        now, dto.getNumeroDocumento(), "DEVOLUCIONES_COMPRA",
                        det.getCantidad().negate(), det.getPrecioUnitario(),
                        subtotal.negate(),
                        now, usuarioId);

                // Update inventario_sede: subtract stock
                jdbcTemplate.update(
                        "UPDATE inventario_sede SET stock_actual = stock_actual + ?, " +
                        "stock_disponible = stock_actual + ? - stock_reservado, " +
                        "ultima_salida_at = ?, updated_at = ?, updated_by = ? " +
                        "WHERE empresa_id = ? AND sede_id = ? AND bodega_id IS NULL AND producto_id = ?",
                        det.getCantidad().negate(), det.getCantidad().negate(),
                        now, now, usuarioId,
                        empresaId, sedeId, det.getProductoId());
            }
        }

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        DevolucionCompraEntity entity = devolucionJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Devolución de compra no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        devolucionJPARepository.save(entity);
    }
}
