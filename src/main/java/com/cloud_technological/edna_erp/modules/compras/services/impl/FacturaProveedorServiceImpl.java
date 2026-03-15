package com.cloud_technological.edna_erp.modules.compras.services.impl;

import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.CreateFacturaProveedorDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.CreateFacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorDto;
import com.cloud_technological.edna_erp.modules.compras.dto.facturaproveedor.FacturaProveedorTableDto;
import com.cloud_technological.edna_erp.modules.compras.entities.FacturaProveedorDetalleEntity;
import com.cloud_technological.edna_erp.modules.compras.entities.FacturaProveedorEntity;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.FacturaProveedorDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.FacturaProveedorJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.query.FacturaProveedorQueryRepository;
import com.cloud_technological.edna_erp.modules.compras.services.FacturaProveedorService;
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
public class FacturaProveedorServiceImpl implements FacturaProveedorService {

    @Autowired private FacturaProveedorJPARepository facturaJPARepository;
    @Autowired private FacturaProveedorDetalleJPARepository facturaDetalleJPARepository;
    @Autowired private FacturaProveedorQueryRepository facturaQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<FacturaProveedorTableDto> listar(PageableDto<?> pageable) {
        return facturaQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public FacturaProveedorDto obtenerPorId(Long id) {
        return facturaQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Factura de proveedor no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacturaProveedorDetalleDto> listarDetalle(Long facturaId) {
        return facturaQueryRepository.listarDetalle(facturaId);
    }

    @Override
    public FacturaProveedorDto crear(CreateFacturaProveedorDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (facturaJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una factura con el número de documento: " + dto.getNumeroDocumento());
        }

        // Calculate line totals
        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal descuentoSum = BigDecimal.ZERO;
        BigDecimal impuestoSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreateFacturaProveedorDetalleDto det : dto.getDetalle()) {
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

        // Save header
        FacturaProveedorEntity entity = new FacturaProveedorEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setOrdenCompraId(dto.getOrdenCompraId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setNumeroFacturaExt(dto.getNumeroFacturaExt());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaVencimiento(dto.getFechaVencimiento());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setSubtotal(subtotalSum);
        entity.setDescuentoTotal(descuentoSum);
        entity.setImpuestoTotal(impuestoSum);
        entity.setRetencionTotal(BigDecimal.ZERO);
        entity.setTotal(totalSum);
        entity.setSaldoPendiente(totalSum);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        FacturaProveedorEntity saved = facturaJPARepository.save(entity);
        Long savedId = saved.getId();
        Long sedeId = dto.getSedeId();

        // Save detalle lines and update inventory
        for (CreateFacturaProveedorDetalleDto det : dto.getDetalle()) {
            BigDecimal descPct = det.getDescuentoPorcentaje() != null ? det.getDescuentoPorcentaje() : BigDecimal.ZERO;
            BigDecimal impPct = det.getImpuestoPorcentaje() != null ? det.getImpuestoPorcentaje() : BigDecimal.ZERO;
            BigDecimal base = det.getCantidad().multiply(det.getPrecioUnitario());
            BigDecimal descuentoMonto = base.multiply(descPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal subtotal = base.subtract(descuentoMonto);
            BigDecimal impuestoMonto = subtotal.multiply(impPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(impuestoMonto);

            FacturaProveedorDetalleEntity detEntity = new FacturaProveedorDetalleEntity();
            detEntity.setFacturaProveedorId(savedId);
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

            // Update inventory for products
            if (det.getProductoId() != null) {
                LocalDateTime now = LocalDateTime.now();

                // INSERT movimiento entrada
                jdbcTemplate.update(
                        "INSERT INTO movimientos_inventario (empresa_id, sede_id, bodega_id, producto_id, tipo_movimiento_id, " +
                        "fecha_movimiento, documento_origen, modulo_origen, cantidad, costo_unitario, costo_total, " +
                        "activo, created_at, created_by) VALUES (?,?,NULL,?,NULL,?,?,?,?,?,?,1,?,?)",
                        empresaId, sedeId, det.getProductoId(),
                        now, dto.getNumeroDocumento(), "COMPRAS",
                        det.getCantidad(), det.getPrecioUnitario(),
                        det.getCantidad().multiply(det.getPrecioUnitario()),
                        now, usuarioId);

                // UPSERT inventario_sede
                jdbcTemplate.update(
                        "INSERT INTO inventario_sede (empresa_id, sede_id, bodega_id, producto_id, stock_actual, " +
                        "stock_reservado, stock_disponible, costo_promedio, activo, created_at, created_by) " +
                        "VALUES (?,?,NULL,?,?,0,?,?,1,?,?) " +
                        "ON CONFLICT ON CONSTRAINT uq_inventario_sede DO UPDATE SET " +
                        "stock_actual = inventario_sede.stock_actual + EXCLUDED.stock_actual, " +
                        "stock_disponible = inventario_sede.stock_actual + EXCLUDED.stock_actual - inventario_sede.stock_reservado, " +
                        "costo_promedio = EXCLUDED.costo_promedio, " +
                        "ultima_entrada_at = now(), updated_at = now(), updated_by = EXCLUDED.created_by",
                        empresaId, sedeId, det.getProductoId(),
                        det.getCantidad(), det.getCantidad(), det.getPrecioUnitario(),
                        now, usuarioId);
            }
        }

        // AUTO-CREATE cuentas_pagar
        jdbcTemplate.update(
                "INSERT INTO cuentas_pagar (empresa_id, sede_id, tercero_id, factura_proveedor_id, " +
                "fecha_documento, fecha_vencimiento, numero_documento, valor_original, saldo_actual, " +
                "activo, created_at, created_by) VALUES (?,?,?,?,?,?,?,?,?,1,?,?)",
                empresaId, sedeId, dto.getTerceroId(), savedId,
                dto.getFechaDocumento(), dto.getFechaVencimiento(),
                "CP-" + dto.getNumeroDocumento(),
                totalSum, totalSum,
                LocalDateTime.now(), usuarioId);

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        FacturaProveedorEntity entity = facturaJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Factura de proveedor no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        facturaJPARepository.save(entity);
    }
}
