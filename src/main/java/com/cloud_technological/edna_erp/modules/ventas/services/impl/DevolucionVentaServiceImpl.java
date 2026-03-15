package com.cloud_technological.edna_erp.modules.ventas.services.impl;

import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.CreateDevolucionVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.CreateDevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDetalleDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaDto;
import com.cloud_technological.edna_erp.modules.ventas.dto.devolucionventa.DevolucionVentaTableDto;
import com.cloud_technological.edna_erp.modules.ventas.entities.DevolucionVentaDetalleEntity;
import com.cloud_technological.edna_erp.modules.ventas.entities.DevolucionVentaEntity;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.DevolucionVentaDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.jpa.DevolucionVentaJPARepository;
import com.cloud_technological.edna_erp.modules.ventas.repositories.query.DevolucionVentaQueryRepository;
import com.cloud_technological.edna_erp.modules.ventas.services.DevolucionVentaService;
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
public class DevolucionVentaServiceImpl implements DevolucionVentaService {

    @Autowired private DevolucionVentaJPARepository devolucionJPARepository;
    @Autowired private DevolucionVentaDetalleJPARepository devolucionDetalleJPARepository;
    @Autowired private DevolucionVentaQueryRepository devolucionQueryRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<DevolucionVentaTableDto> listar(PageableDto<?> pageable) {
        return devolucionQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public DevolucionVentaDto obtenerPorId(Long id) {
        return devolucionQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Devolución de venta no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DevolucionVentaDetalleDto> listarDetalle(Long devolucionId) {
        return devolucionQueryRepository.listarDetalle(devolucionId);
    }

    @Override
    public DevolucionVentaDto crear(CreateDevolucionVentaDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (devolucionJPARepository.existsByNumeroDocumentoAndEmpresaIdAndDeletedAtIsNull(
                dto.getNumeroDocumento(), empresaId)) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una devolución con el número de documento: " + dto.getNumeroDocumento());
        }

        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal impuestoSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;

        for (CreateDevolucionVentaDetalleDto det : dto.getDetalle()) {
            BigDecimal subtotal = det.getCantidad().multiply(det.getPrecioUnitario());
            subtotalSum = subtotalSum.add(subtotal);
            totalSum = totalSum.add(subtotal);
        }

        DevolucionVentaEntity entity = new DevolucionVentaEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setFacturaId(dto.getFacturaId());
        entity.setTerceroId(dto.getTerceroId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setMotivo(dto.getMotivo());
        entity.setEstadoDocumentoId(dto.getEstadoDocumentoId());
        entity.setSubtotal(subtotalSum);
        entity.setImpuestoTotal(impuestoSum);
        entity.setTotal(totalSum);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        DevolucionVentaEntity saved = devolucionJPARepository.save(entity);
        Long savedId = saved.getId();
        Long sedeId = dto.getSedeId();

        for (CreateDevolucionVentaDetalleDto det : dto.getDetalle()) {
            BigDecimal subtotal = det.getCantidad().multiply(det.getPrecioUnitario());

            DevolucionVentaDetalleEntity detEntity = new DevolucionVentaDetalleEntity();
            detEntity.setDevolucionId(savedId);
            detEntity.setFacturaDetalleId(det.getFacturaDetalleId());
            detEntity.setProductoId(det.getProductoId());
            detEntity.setCantidad(det.getCantidad());
            detEntity.setPrecioUnitario(det.getPrecioUnitario());
            detEntity.setSubtotal(subtotal);
            detEntity.setTotal(subtotal);
            detEntity.setActivo((short) 1);
            detEntity.setCreatedAt(LocalDateTime.now());
            detEntity.setCreatedBy(usuarioId);
            devolucionDetalleJPARepository.save(detEntity);

            if (det.getProductoId() != null) {
                // INCREASE inventario_sede on devolucion
                jdbcTemplate.update(
                        "INSERT INTO inventario_sede (empresa_id, sede_id, bodega_id, producto_id, stock_actual, " +
                        "stock_reservado, stock_disponible, costo_promedio, activo, created_at, created_by) " +
                        "VALUES (?,?,NULL,?,?,0,?,0,1,?,?) " +
                        "ON CONFLICT ON CONSTRAINT uq_inventario_sede DO UPDATE SET " +
                        "stock_actual = inventario_sede.stock_actual + EXCLUDED.stock_actual, " +
                        "stock_disponible = inventario_sede.stock_actual + EXCLUDED.stock_actual - inventario_sede.stock_reservado, " +
                        "ultima_entrada_at = now(), updated_at = now(), updated_by = EXCLUDED.created_by",
                        empresaId, sedeId, det.getProductoId(),
                        det.getCantidad(), det.getCantidad(), LocalDateTime.now(), usuarioId);
            }
        }

        return obtenerPorId(savedId);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();
        DevolucionVentaEntity entity = devolucionJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Devolución de venta no encontrada"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioId);
        devolucionJPARepository.save(entity);
    }
}
