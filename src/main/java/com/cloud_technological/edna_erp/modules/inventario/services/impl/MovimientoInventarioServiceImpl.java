package com.cloud_technological.edna_erp.modules.inventario.services.impl;

import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.CreateMovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioDto;
import com.cloud_technological.edna_erp.modules.inventario.dto.movimiento.MovimientoInventarioTableDto;
import com.cloud_technological.edna_erp.modules.inventario.entities.InventarioSedeEntity;
import com.cloud_technological.edna_erp.modules.inventario.entities.MovimientoInventarioEntity;
import com.cloud_technological.edna_erp.modules.inventario.repositories.jpa.InventarioSedeJPARepository;
import com.cloud_technological.edna_erp.modules.inventario.repositories.jpa.MovimientoInventarioJPARepository;
import com.cloud_technological.edna_erp.modules.inventario.repositories.query.MovimientoInventarioQueryRepository;
import com.cloud_technological.edna_erp.modules.inventario.services.MovimientoInventarioService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class MovimientoInventarioServiceImpl implements MovimientoInventarioService {

    @Autowired private MovimientoInventarioJPARepository movimientoJPARepository;
    @Autowired private MovimientoInventarioQueryRepository movimientoQueryRepository;
    @Autowired private InventarioSedeJPARepository inventarioSedeJPARepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<MovimientoInventarioTableDto> listar(PageableDto<?> pageable, Long productoId) {
        return movimientoQueryRepository.listar(pageable, getEmpresaId(), productoId);
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoInventarioDto obtenerPorId(Long id) {
        return movimientoQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Movimiento no encontrado"));
    }

    @Override
    public MovimientoInventarioDto registrar(CreateMovimientoInventarioDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        BigDecimal costoUnitario = dto.getCostoUnitario() != null ? dto.getCostoUnitario() : BigDecimal.ZERO;
        BigDecimal costoTotal = costoUnitario.multiply(dto.getCantidad());
        LocalDateTime ahora = LocalDateTime.now();

        // Registrar movimiento
        MovimientoInventarioEntity movimiento = new MovimientoInventarioEntity();
        movimiento.setEmpresaId(empresaId);
        movimiento.setSedeId(dto.getSedeId());
        movimiento.setBodegaId(dto.getBodegaId());
        movimiento.setProductoId(dto.getProductoId());
        movimiento.setTerceroId(dto.getTerceroId());
        movimiento.setTipoMovimientoId(dto.getTipoMovimientoId());
        movimiento.setFechaMovimiento(dto.getFechaMovimiento() != null ? dto.getFechaMovimiento() : ahora);
        movimiento.setDocumentoOrigen(dto.getDocumentoOrigen());
        movimiento.setModuloOrigen(dto.getModuloOrigen());
        movimiento.setReferencia(dto.getReferencia());
        movimiento.setCantidad(dto.getCantidad());
        movimiento.setCostoUnitario(costoUnitario);
        movimiento.setCostoTotal(costoTotal);
        movimiento.setObservaciones(dto.getObservaciones());
        movimiento.setActivo((short) 1);
        movimiento.setCreatedAt(ahora);
        movimiento.setCreatedBy(usuarioId);
        MovimientoInventarioEntity saved = movimientoJPARepository.save(movimiento);

        // Actualizar inventario_sede
        if (dto.getSedeId() != null) {
            InventarioSedeEntity stock = inventarioSedeJPARepository
                    .findByEmpresaIdAndSedeIdAndBodegaIdAndProductoIdAndDeletedAtIsNull(
                            empresaId, dto.getSedeId(), dto.getBodegaId(), dto.getProductoId())
                    .orElseGet(() -> {
                        InventarioSedeEntity nuevo = new InventarioSedeEntity();
                        nuevo.setEmpresaId(empresaId);
                        nuevo.setSedeId(dto.getSedeId());
                        nuevo.setBodegaId(dto.getBodegaId());
                        nuevo.setProductoId(dto.getProductoId());
                        nuevo.setStockActual(BigDecimal.ZERO);
                        nuevo.setStockReservado(BigDecimal.ZERO);
                        nuevo.setStockDisponible(BigDecimal.ZERO);
                        nuevo.setCostoPromedio(BigDecimal.ZERO);
                        nuevo.setActivo((short) 1);
                        nuevo.setCreatedAt(ahora);
                        nuevo.setCreatedBy(usuarioId);
                        return nuevo;
                    });
            stock.setStockActual(stock.getStockActual().add(dto.getCantidad()));
            stock.setStockDisponible(stock.getStockActual().subtract(
                    stock.getStockReservado() != null ? stock.getStockReservado() : BigDecimal.ZERO));
            if (dto.getCantidad().compareTo(BigDecimal.ZERO) > 0) {
                stock.setUltimaEntradaAt(ahora);
            } else {
                stock.setUltimaSalidaAt(ahora);
            }
            stock.setUpdatedAt(ahora);
            stock.setUpdatedBy(usuarioId);
            inventarioSedeJPARepository.save(stock);
        }

        return obtenerPorId(saved.getId());
    }
}
