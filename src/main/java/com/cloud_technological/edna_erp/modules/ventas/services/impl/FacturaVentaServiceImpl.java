package com.cloud_technological.edna_erp.modules.ventas.services.impl;

import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.CreateFacturaVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.CreateFacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.facturaventa.FacturaVentaTableDto;
import com.cloud_technological.edna_erp.modules.ventas.entities.FacturaVentaDetalleEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.FacturaVentaEntity;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.FacturaVentaDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.FacturaVentaJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.query.FacturaVentaQueryRepository;
import com.cloud_technological.edna_erp.modules.ventas.services.FacturaVentaService;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class FacturaVentaServiceImpl implements FacturaVentaService {

    @Autowired private FacturaVentaJPARepository facturaJPARepository;
    @Autowired private FacturaVentaDetalleJPARepository facturaDetalleJPARepository;
    @Autowired private FacturaVentaQueryRepository facturaQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<FacturaVentaTableDto> listar(PageableDto<?> pageable) {
        return facturaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public FacturaVentaDto obtenerPorId(Long id) {
        return facturaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Factura de venta no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacturaVentaDetalleDto> listarDetalle(Long facturaId) {
        return facturaQueryRepository.listarDetalle(facturaId);
    }

    @Override
    public FacturaVentaDto crear(CreateFacturaVentaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (facturaJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una factura con el número de documento: " + dto.getNumeroDocumento());
        }

        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal descuentoSum = BigDecimal.ZERO;
        BigDecimal impuestoSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreateFacturaVentaDetalleDto det : dto.getDetalle()) {
            BigDecimal descPct = det.getDescuentoPorcentaje() != null ? det.getDescuentoPorcentaje() : BigDecimal.ZERO;
            BigDecimal impPct = det.getImpuestoPorcentaje() != null ? det.getImpuestoPorcentaje() : BigDecimal.ZERO;
            BigDecimal base = det.getCantidad().multiply(det.getPrecioUnitario());
            BigDecimal descuentoMonto = base.multiply(descPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal subtotal = base.subtract(descuentoMonto);
            BigDecimal impuestoMonto = subtotal.multiply(impPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(impuestoMonto);

            subtotalSum = subtotalSum.add(subtotal);
            descuentoSum = descuentoSum.add(descuentoMonto);
            impuestoSum = impuestoSum.add(impuestoMonto);
            totalSum = totalSum.add(total);
        }

        FacturaVentaEntity entity = new FacturaVentaEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setPedidoId(dto.getPedidoId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaVencimiento(dto.getFechaVencimiento());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setSubtotal(subtotalSum);
        entity.setDescuentoTotal(descuentoSum);
        entity.setImpuestoTotal(impuestoSum);
        entity.setTotal(totalSum);
        entity.setSaldoPendiente(totalSum);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        FacturaVentaEntity saved = facturaJPARepository.save(entity);
        Long savedId = saved.getId();
        Long sedeId = dto.getSedeId();

        for (CreateFacturaVentaDetalleDto det : dto.getDetalle()) {
            BigDecimal descPct = det.getDescuentoPorcentaje() != null ? det.getDescuentoPorcentaje() : BigDecimal.ZERO;
            BigDecimal impPct = det.getImpuestoPorcentaje() != null ? det.getImpuestoPorcentaje() : BigDecimal.ZERO;
            BigDecimal base = det.getCantidad().multiply(det.getPrecioUnitario());
            BigDecimal descuentoMonto = base.multiply(descPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal subtotal = base.subtract(descuentoMonto);
            BigDecimal impuestoMonto = subtotal.multiply(impPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(impuestoMonto);

            FacturaVentaDetalleEntity detEntity = new FacturaVentaDetalleEntity();
            detEntity.setFacturaId(savedId);
            detEntity.setProductoId(det.getProductoId());
            detEntity.setDescripcion(det.getDescripcion());
            detEntity.setCantidad(det.getCantidad());
            detEntity.setPrecioUnitario(det.getPrecioUnitario());
            detEntity.setDescuentoPorcentaje(descPct);
            detEntity.setImpuestoId(det.getImpuestoId());
            detEntity.setImpuestoPorcentaje(impPct);
            detEntity.setSubtotal(subtotal);
            detEntity.setTotal(total);
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            facturaDetalleJPARepository.save(detEntity);

            if (det.getProductoId() != null) {
                LocalDateTime now = LocalDateTime.now();

                // INSERT movimiento salida
                jdbcTemplate.update(
                        "INSERT INTO movimientos_inventario (empresa_id, sede_id, bodega_id, producto_id, tipo_movimiento_id, " +
                        "fecha_movimiento, documento_origen, modulo_origen, cantidad, costo_unitario, costo_total, " +
                        "activo, created_at, created_by) VALUES (?,?,NULL,?,NULL,?,?,?,?,?,?,1,?,?)",
                        empresaId, sedeId, det.getProductoId(),
                        now, dto.getNumeroDocumento(), "VENTAS",
                        det.getCantidad(), det.getPrecioUnitario(),
                        det.getCantidad().multiply(det.getPrecioUnitario()),
                        now, usuarioId);

                // DECREASE inventario_sede
                jdbcTemplate.update(
                        "UPDATE inventario_sede SET stock_actual = stock_actual - ?, " +
                        "stock_disponible = GREATEST(0, stock_disponible - ?), " +
                        "ultima_salida_at = now(), updated_at = now(), updated_by = ? " +
                        "WHERE empresa_id = ? AND sede_id = ? AND producto_id = ? AND bodega_id IS NULL AND deleted_at IS NULL",
                        det.getCantidad(), det.getCantidad(), usuarioId, empresaId, sedeId, det.getProductoId());
            }
        }

        // AUTO-CREATE cuentas_cobrar
        jdbcTemplate.update(
                "INSERT INTO cuentas_cobrar (empresa_id, sede_id, tercero_id, factura_id, " +
                "fecha_documento, fecha_vencimiento, numero_documento, valor_original, saldo_actual, " +
                "activo, created_at, created_by) VALUES (?,?,?,?,?,?,?,?,?,1,?,?)",
                empresaId, sedeId, dto.getTerceroId(), savedId,
                dto.getFechaDocumento(), dto.getFechaVencimiento(),
                "CC-" + dto.getNumeroDocumento(),
                totalSum, totalSum,
                LocalDateTime.now(), usuarioId);

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        FacturaVentaEntity entity = facturaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Factura de venta no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        facturaJPARepository.save(entity);
    }
}
