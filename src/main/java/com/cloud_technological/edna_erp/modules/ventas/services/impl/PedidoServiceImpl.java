package com.cloud_technological.edna_erp.modules.ventas.services.impl;

import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.CreatePedidoDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.CreatePedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.pedido.PedidoTableDto;
import com.cloud_technological.edna_erp.modules.ventas.entities.CotizacionDetalleEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.CotizacionEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.PedidoDetalleEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.PedidoEntity;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.CotizacionDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.CotizacionJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.PedidoDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.PedidoJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.query.PedidoQueryRepository;
import com.cloud_technological.edna_erp.modules.ventas.services.PedidoService;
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
public class PedidoServiceImpl implements PedidoService {

    @Autowired private PedidoJPARepository pedidoJPARepository;
    @Autowired private PedidoDetalleJPARepository pedidoDetalleJPARepository;
    @Autowired private PedidoQueryRepository pedidoQueryRepository;
    @Autowired private CotizacionJPARepository cotizacionJPARepository;
    @Autowired private CotizacionDetalleJPARepository cotizacionDetalleJPARepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<PedidoTableDto> listar(PageableDto<?> pageable) {
        return pedidoQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoDto obtenerPorId(Long id) {
        return pedidoQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoDetalleDto> listarDetalle(Long pedidoId) {
        return pedidoQueryRepository.listarDetalle(pedidoId);
    }

    @Override
    public PedidoDto crear(CreatePedidoDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (pedidoJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un pedido con el número de documento: " + dto.getNumeroDocumento());
        }

        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal descuentoSum = BigDecimal.ZERO;
        BigDecimal impuestoSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreatePedidoDetalleDto det : dto.getDetalle()) {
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

        PedidoEntity entity = new PedidoEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setCotizacionId(dto.getCotizacionId());
        entity.setVendedorId(dto.getVendedorId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaEntrega(dto.getFechaEntrega());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setObservaciones(dto.getObservaciones());
        entity.setSubtotal(subtotalSum);
        entity.setDescuentoTotal(descuentoSum);
        entity.setImpuestoTotal(impuestoSum);
        entity.setTotal(totalSum);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        PedidoEntity saved = pedidoJPARepository.save(entity);
        Long savedId = saved.getId();

        for (CreatePedidoDetalleDto det : dto.getDetalle()) {
            BigDecimal descPct = det.getDescuentoPorcentaje() != null ? det.getDescuentoPorcentaje() : BigDecimal.ZERO;
            BigDecimal impPct = det.getImpuestoPorcentaje() != null ? det.getImpuestoPorcentaje() : BigDecimal.ZERO;
            BigDecimal base = det.getCantidad().multiply(det.getPrecioUnitario());
            BigDecimal descuentoMonto = base.multiply(descPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal subtotal = base.subtract(descuentoMonto);
            BigDecimal impuestoMonto = subtotal.multiply(impPct)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(impuestoMonto);

            PedidoDetalleEntity detEntity = new PedidoDetalleEntity();
            detEntity.setPedidoId(savedId);
            detEntity.setProductoId(det.getProductoId());
            detEntity.setDescripcion(det.getDescripcion());
            detEntity.setCantidad(det.getCantidad());
            detEntity.setCantidadDespachada(BigDecimal.ZERO);
            detEntity.setPrecioUnitario(det.getPrecioUnitario());
            detEntity.setDescuentoPorcentaje(descPct);
            detEntity.setImpuestoId(det.getImpuestoId());
            detEntity.setImpuestoPorcentaje(impPct);
            detEntity.setSubtotal(subtotal);
            detEntity.setTotal(total);
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            pedidoDetalleJPARepository.save(detEntity);
        }

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        PedidoEntity entity = pedidoJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        pedidoJPARepository.save(entity);
    }

    @Override
    public PedidoDto convertirDesdeCotizacion(Long cotizacionId) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        CotizacionEntity cotizacion = cotizacionJPARepository
                .findByIdAndEmpresaIdAndDeletedAtIsNull(cotizacionId, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Cotización no encontrada"));

        List<CotizacionDetalleEntity> detalles =
                cotizacionDetalleJPARepository.findByCotizacionIdAndDeletedAtIsNull(cotizacionId);

        PedidoEntity pedido = new PedidoEntity();
        pedido.setEmpresaId(empresaId);
        pedido.setSedeId(cotizacion.getSedeId());
        pedido.setTerceroId(cotizacion.getTerceroId());
        pedido.setCotizacionId(cotizacionId);
        pedido.setVendedorId(cotizacion.getVendedorId());
        pedido.setNumeroDocumento("PED-" + cotizacion.getNumeroDocumento());
        pedido.setFechaDocumento(cotizacion.getFechaDocumento());
        pedido.setFechaEntrega(cotizacion.getFechaVencimiento());
        pedido.setEstadoDocumentoId(cotizacion.getEstadoDocumentoId());
        pedido.setObservaciones(cotizacion.getObservaciones());
        pedido.setSubtotal(cotizacion.getSubtotal());
        pedido.setDescuentoTotal(cotizacion.getDescuentoTotal());
        pedido.setImpuestoTotal(cotizacion.getImpuestoTotal());
        pedido.setTotal(cotizacion.getTotal());
        pedido.setActivo((short) 1);
        pedido.setCreatedAt(LocalDateTime.now());
        pedido.setCreatedBy(usuarioId);

        PedidoEntity savedPedido = pedidoJPARepository.save(pedido);
        Long savedId = savedPedido.getId();

        for (CotizacionDetalleEntity det : detalles) {
            PedidoDetalleEntity detEntity = new PedidoDetalleEntity();
            detEntity.setPedidoId(savedId);
            detEntity.setProductoId(det.getProductoId());
            detEntity.setDescripcion(det.getDescripcion());
            detEntity.setCantidad(det.getCantidad());
            detEntity.setCantidadDespachada(BigDecimal.ZERO);
            detEntity.setPrecioUnitario(det.getPrecioUnitario());
            detEntity.setDescuentoPorcentaje(det.getDescuentoPorcentaje());
            detEntity.setImpuestoId(det.getImpuestoId());
            detEntity.setImpuestoPorcentaje(det.getImpuestoPorcentaje());
            detEntity.setSubtotal(det.getSubtotal());
            detEntity.setTotal(det.getTotal());
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            pedidoDetalleJPARepository.save(detEntity);
        }

        // Mark cotizacion as converted
        cotizacion.setUpdatedAt(LocalDateTime.now());
        cotizacion.setUpdatedBy(usuarioId);
        cotizacionJPARepository.save(cotizacion);

        return obtenerPorId(savedId);
    }
}
