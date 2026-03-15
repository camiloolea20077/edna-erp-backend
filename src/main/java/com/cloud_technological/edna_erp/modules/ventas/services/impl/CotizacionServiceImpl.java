package com.cloud_technological.edna_erp.modules.ventas.services.impl;

import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CotizacionTableDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CreateCotizacionDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.cotizacion.CreateCotizacionDto;
import com.cloud_technological.edna_erp.modules.ventas.entities.CotizacionDetalleEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.CotizacionEntity;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.CotizacionDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.CotizacionJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.query.CotizacionQueryRepository;
import com.cloud_technological.edna_erp.modules.ventas.services.CotizacionService;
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
public class CotizacionServiceImpl implements CotizacionService {

    @Autowired private CotizacionJPARepository cotizacionJPARepository;
    @Autowired private CotizacionDetalleJPARepository cotizacionDetalleJPARepository;
    @Autowired private CotizacionQueryRepository cotizacionQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<CotizacionTableDto> listar(PageableDto<?> pageable) {
        return cotizacionQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public CotizacionDto obtenerPorId(Long id) {
        return cotizacionQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cotización no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CotizacionDetalleDto> listarDetalle(Long cotizacionId) {
        return cotizacionQueryRepository.listarDetalle(cotizacionId);
    }

    @Override
    public CotizacionDto crear(CreateCotizacionDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (cotizacionJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una cotización con el número de documento: " + dto.getNumeroDocumento());
        }

        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal descuentoSum = BigDecimal.ZERO;
        BigDecimal impuestoSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreateCotizacionDetalleDto det : dto.getDetalle()) {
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

        CotizacionEntity entity = new CotizacionEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setVendedorId(dto.getVendedorId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaVencimiento(dto.getFechaVencimiento());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setSubtotal(subtotalSum);
        entity.setDescuentoTotal(descuentoSum);
        entity.setImpuestoTotal(impuestoSum);
        entity.setTotal(totalSum);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        CotizacionEntity saved = cotizacionJPARepository.save(entity);
        Long savedId = saved.getId();

        for (CreateCotizacionDetalleDto det : dto.getDetalle()) {
            BigDecimal descPct = det.getDescuentoPorcentaje() != null ? det.getDescuentoPorcentaje() : BigDecimal.ZERO;
            BigDecimal impPct = det.getImpuestoPorcentaje() != null ? det.getImpuestoPorcentaje() : BigDecimal.ZERO;
            BigDecimal base = det.getCantidad().multiply(det.getPrecioUnitario());
            BigDecimal descuentoMonto = base.multiply(descPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal subtotal = base.subtract(descuentoMonto);
            BigDecimal impuestoMonto = subtotal.multiply(impPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(impuestoMonto);

            CotizacionDetalleEntity detEntity = new CotizacionDetalleEntity();
            detEntity.setCotizacionId(savedId);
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
            cotizacionDetalleJPARepository.save(detEntity);
        }

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        CotizacionEntity entity = cotizacionJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cotización no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        cotizacionJPARepository.save(entity);
    }
}
