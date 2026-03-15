package com.cloud_technological.edna_erp.modules.compras.services.impl;

import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.CreateOrdenCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.CreateOrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDetalleDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraDto;
import com.cloud_technological.edna_erp.modules.compras.dto.ordencompra.OrdenCompraTableDto;
import com.cloud_technological.edna_erp.modules.compras.entities.OrdenCompraDetalleEntity;
import com.cloud_technological.edna_erp.modules.compras.entities.OrdenCompraEntity;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.OrdenCompraDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.jpa.OrdenCompraJPARepository;
import com.cloud_technological.edna_erp.modules.compras.repositories.query.OrdenCompraQueryRepository;
import com.cloud_technological.edna_erp.modules.compras.services.OrdenCompraService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrdenCompraServiceImpl implements OrdenCompraService {

    @Autowired private OrdenCompraJPARepository ordenCompraJPARepository;
    @Autowired private OrdenCompraDetalleJPARepository ordenCompraDetalleJPARepository;
    @Autowired private OrdenCompraQueryRepository ordenCompraQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<OrdenCompraTableDto> listar(PageableDto<?> pageable) {
        return ordenCompraQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public OrdenCompraDto obtenerPorId(Long id) {
        return ordenCompraQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Orden de compra no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenCompraDetalleDto> listarDetalle(Long ordenId) {
        return ordenCompraQueryRepository.listarDetalle(ordenId);
    }

    @Override
    public OrdenCompraDto crear(CreateOrdenCompraDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (ordenCompraJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una orden de compra con el número de documento: " + dto.getNumeroDocumento());
        }

        OrdenCompraEntity entity = buildHeader(dto, empresaId, usuarioId, null);
        OrdenCompraEntity saved = ordenCompraJPARepository.save(entity);
        saveDetalle(dto.getDetalle(), saved.getId(), usuarioId);
        return obtenerPorId(saved.getId());
    }

    @Override
    public OrdenCompraDto actualizar(Long id, CreateOrdenCompraDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        OrdenCompraEntity entity = ordenCompraJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Orden de compra no encontrada"));

        // Soft-delete existing detalle
        List<OrdenCompraDetalleEntity> existingDetalle =
                ordenCompraDetalleJPARepository.findByOrdenCompraIdAndDeletedAtIsNull(id);
        for (OrdenCompraDetalleEntity det : existingDetalle) {
            det.setDeletedAt(LocalDateTime.now());
            det.setActivo((short) 0);
            det.setUpdatedBy(usuarioId);
            ordenCompraDetalleJPARepository.save(det);
        }

        // Recalculate and update header
        BigDecimal[] totals = calcularTotales(dto.getDetalle());
        entity.setTerceroId(dto.getTerceroId());
        entity.setSedeId(dto.getSedeId());
        entity.setCompradorId(dto.getCompradorId());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaEntrega(dto.getFechaEntrega());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setSubtotal(totals[0]);
        entity.setDescuentoTotal(totals[1]);
        entity.setImpuestoTotal(totals[2]);
        entity.setTotal(totals[3]);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        ordenCompraJPARepository.save(entity);

        saveDetalle(dto.getDetalle(), id, usuarioId);
        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        OrdenCompraEntity entity = ordenCompraJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Orden de compra no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        ordenCompraJPARepository.save(entity);
    }

    private OrdenCompraEntity buildHeader(CreateOrdenCompraDto dto, Long empresaId, Long usuarioId, Long existingId) {
        BigDecimal[] totals = calcularTotales(dto.getDetalle());
        OrdenCompraEntity entity = new OrdenCompraEntity();
        entity.setEmpresaId(empresaId);
        entity.setTerceroId(dto.getTerceroId());
        entity.setSedeId(dto.getSedeId());
        entity.setCompradorId(dto.getCompradorId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaEntrega(dto.getFechaEntrega());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setSubtotal(totals[0]);
        entity.setDescuentoTotal(totals[1]);
        entity.setImpuestoTotal(totals[2]);
        entity.setTotal(totals[3]);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);
        return entity;
    }

    private BigDecimal[] calcularTotales(List<CreateOrdenCompraDetalleDto> detalle) {
        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal descuentoSum = BigDecimal.ZERO;
        BigDecimal impuestoSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreateOrdenCompraDetalleDto det : detalle) {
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
        return new BigDecimal[]{subtotalSum, descuentoSum, impuestoSum, totalSum};
    }

    private void saveDetalle(List<CreateOrdenCompraDetalleDto> detalle, Long ordenId, Long usuarioId) {
        for (CreateOrdenCompraDetalleDto det : detalle) {
            BigDecimal descPct = det.getDescuentoPorcentaje() != null ? det.getDescuentoPorcentaje() : BigDecimal.ZERO;
            BigDecimal impPct = det.getImpuestoPorcentaje() != null ? det.getImpuestoPorcentaje() : BigDecimal.ZERO;
            BigDecimal base = det.getCantidad().multiply(det.getPrecioUnitario());
            BigDecimal descuentoMonto = base.multiply(descPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal subtotal = base.subtract(descuentoMonto);
            BigDecimal impuestoMonto = subtotal.multiply(impPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(impuestoMonto);

            OrdenCompraDetalleEntity detEntity = new OrdenCompraDetalleEntity();
            detEntity.setOrdenCompraId(ordenId);
            detEntity.setProductoId(det.getProductoId());
            detEntity.setDescripcion(det.getDescripcion());
            detEntity.setCantidad(det.getCantidad());
            detEntity.setCantidadRecibida(BigDecimal.ZERO);
            detEntity.setPrecioUnitario(det.getPrecioUnitario());
            detEntity.setDescuentoPorcentaje(descPct);
            detEntity.setImpuestoId(det.getImpuestoId());
            detEntity.setImpuestoPorcentaje(impPct);
            detEntity.setSubtotal(subtotal);
            detEntity.setTotal(total);
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            ordenCompraDetalleJPARepository.save(detEntity);
        }
    }
}
