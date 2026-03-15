package com.cloud_technological.edna_erp.modules.contabilidad.services.impl;

import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDetalleDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.ComprobanteTableDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.CreateComprobanteDetalleDto;
import com.cloud_technological.edna_erp.modules.contabilidad.dto.comprobante.CreateComprobanteDto;
import com.cloud_technological.edna_erp.modules.contabilidad.entities.ComprobanteDetalleEntity;
import com.cloud_technological.edna_erp.modules.contabilidad.entities.ComprobanteEntity;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa.ComprobanteDetalleJPARepository;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.jpa.ComprobanteJPARepository;
import com.cloud_technological.edna_erp.modules.contabilidad.repositories.query.ComprobanteQueryRepository;
import com.cloud_technological.edna_erp.modules.contabilidad.services.ComprobanteService;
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
import java.util.List;

@Service
@Transactional
public class ComprobanteServiceImpl implements ComprobanteService {

    @Autowired private ComprobanteJPARepository comprobanteJPARepository;
    @Autowired private ComprobanteDetalleJPARepository comprobanteDetalleJPARepository;
    @Autowired private ComprobanteQueryRepository comprobanteQueryRepository;
    @Autowired private SecurityUtils securityUtils;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<ComprobanteTableDto> listar(PageableDto<?> pageable) {
        return comprobanteQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public ComprobanteDto obtenerPorId(Long id) {
        return comprobanteQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Comprobante no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComprobanteDetalleDto> listarDetalle(Long comprobanteId) {
        return comprobanteQueryRepository.listarDetalle(comprobanteId);
    }

    @Override
    public ComprobanteDto crear(CreateComprobanteDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        if (dto.getDetalle() == null || dto.getDetalle().isEmpty()) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "El comprobante debe tener al menos una línea de detalle");
        }

        BigDecimal totalDebito = dto.getDetalle().stream()
                .map(d -> d.getDebito() != null ? d.getDebito() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredito = dto.getDetalle().stream()
                .map(d -> d.getCredito() != null ? d.getCredito() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDebito.compareTo(totalCredito) != 0) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "El total de débitos debe ser igual al total de créditos");
        }

        ComprobanteEntity entity = new ComprobanteEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setPeriodoId(dto.getPeriodoId());
        entity.setTipoComprobanteId(dto.getTipoComprobanteId());
        entity.setNumeroDocumento(dto.getNumeroDocumento());
        entity.setFechaDocumento(dto.getFechaDocumento());
        entity.setFechaContable(dto.getFechaContable());
        entity.setDescripcion(dto.getDescripcion());
        entity.setTotalDebito(totalDebito);
        entity.setTotalCredito(totalCredito);
        entity.setModuloOrigen(dto.getModuloOrigen());
        entity.setDocumentoOrigen(dto.getDocumentoOrigen());
        entity.setEstado((short) 1);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioId);

        ComprobanteEntity saved = comprobanteJPARepository.save(entity);

        for (CreateComprobanteDetalleDto lineaDto : dto.getDetalle()) {
            ComprobanteDetalleEntity linea = new ComprobanteDetalleEntity();
            linea.setComprobanteId(saved.getId());
            linea.setCuentaId(lineaDto.getCuentaId());
            linea.setCentroCostoId(lineaDto.getCentroCostoId());
            linea.setDescripcion(lineaDto.getDescripcion());
            linea.setDebito(lineaDto.getDebito() != null ? lineaDto.getDebito() : BigDecimal.ZERO);
            linea.setCredito(lineaDto.getCredito() != null ? lineaDto.getCredito() : BigDecimal.ZERO);
            linea.setTerceroId(lineaDto.getTerceroId());
            linea.setActivo((short) 1);
            linea.setCreatedAt(LocalDateTime.now());
            linea.setCreatedBy(usuarioId);
            comprobanteDetalleJPARepository.save(linea);
        }

        return obtenerPorId(saved.getId());
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioId = securityUtils.getUsuarioId();

        ComprobanteEntity entity = comprobanteJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Comprobante no encontrado"));

        if (entity.getEstado() == 2) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "No se puede eliminar un comprobante contabilizado");
        }

        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioId);
        comprobanteJPARepository.save(entity);
    }
}
