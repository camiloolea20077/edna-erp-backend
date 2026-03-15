package com.cloud_technological.edna_erp.modules.seguridad.usuarios.services.impl;

import com.cloud_technological.edna_erp.modules.seguridad.roles.repositories.jpa.RolJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.CambiarPasswordDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.CreateUsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UsuarioTableDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.dto.usuario.UpdateUsuarioDto;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.entities.UsuarioEntity;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.repositories.jpa.UsuarioJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.repositories.query.UsuarioQueryRepository;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.services.UsuarioService;
import com.cloud_technological.edna_erp.utils.GlobalException;
import com.cloud_technological.edna_erp.utils.PageableDto;
import com.cloud_technological.edna_erp.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired private UsuarioJPARepository usuarioJPARepository;
    @Autowired private RolJPARepository rolJPARepository;
    @Autowired private UsuarioQueryRepository usuarioQueryRepository;
    @Autowired private SecurityUtils securityUtils;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbcTemplate;

    private Long getEmpresaId() {
        Integer id = securityUtils.getEmpresaId();
        if (id == null) throw new GlobalException(HttpStatus.UNAUTHORIZED, "Token inválido");
        return id.longValue();
    }

    @Override
    @Transactional(readOnly = true)
    public PageImpl<UsuarioTableDto> listar(PageableDto<?> pageable) {
        return usuarioQueryRepository.listar(pageable, getEmpresaId());
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDto obtenerPorId(Long id) {
        return usuarioQueryRepository.obtenerPorId(id, getEmpresaId())
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Override
    public UsuarioDto crear(CreateUsuarioDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioActualId = securityUtils.getUsuarioId();

        if (usuarioJPARepository.existsByEmailAndDeletedAtIsNull(dto.getEmail())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con el email: " + dto.getEmail());
        }

        // Validar que el rol exista y pertenezca a la empresa
        rolJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(dto.getRolId(), empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Rol no encontrado"));

        UsuarioEntity entity = new UsuarioEntity();
        entity.setEmpresaId(empresaId);
        entity.setSedeId(dto.getSedeId());
        entity.setUsername(dto.getEmail());
        entity.setEmail(dto.getEmail());
        entity.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        entity.setNombres(dto.getNombres());
        entity.setApellidos(dto.getApellidos());
        entity.setTelefono(dto.getTelefono());
        entity.setEstadoAcceso((short) 1);
        entity.setRequiere2fa((short) 0);
        entity.setActivo((short) 1);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(usuarioActualId);
        UsuarioEntity saved = usuarioJPARepository.save(entity);

        // Asignar rol
        jdbcTemplate.update(
                "INSERT INTO usuario_roles (usuario_id, rol_id, activo, created_at, created_by) VALUES (?, ?, 1, NOW(), ?)",
                saved.getId(), dto.getRolId(), usuarioActualId
        );

        return obtenerPorId(saved.getId());
    }

    @Override
    public UsuarioDto actualizar(Long id, UpdateUsuarioDto dto) {
        Long empresaId = getEmpresaId();
        Long usuarioActualId = securityUtils.getUsuarioId();

        UsuarioEntity entity = usuarioJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        entity.setNombres(dto.getNombres());
        entity.setApellidos(dto.getApellidos());
        entity.setTelefono(dto.getTelefono());
        entity.setSedeId(dto.getSedeId());
        if (dto.getEstadoAcceso() != null) entity.setEstadoAcceso(dto.getEstadoAcceso());
        if (dto.getActivo() != null) entity.setActivo(dto.getActivo());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioActualId);
        usuarioJPARepository.save(entity);

        // Actualizar rol si se envió
        if (dto.getRolId() != null) {
            rolJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(dto.getRolId(), empresaId)
                    .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Rol no encontrado"));
            jdbcTemplate.update(
                    "UPDATE usuario_roles SET activo = 0, deleted_at = NOW() WHERE usuario_id = ?", id);
            jdbcTemplate.update(
                    "INSERT INTO usuario_roles (usuario_id, rol_id, activo, created_at, created_by) VALUES (?, ?, 1, NOW(), ?)",
                    id, dto.getRolId(), usuarioActualId
            );
        }

        return obtenerPorId(id);
    }

    @Override
    public void eliminar(Long id) {
        Long empresaId = getEmpresaId();
        Long usuarioActualId = securityUtils.getUsuarioId();
        UsuarioEntity entity = usuarioJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        entity.setDeletedAt(LocalDateTime.now());
        entity.setActivo((short) 0);
        entity.setUpdatedBy(usuarioActualId);
        usuarioJPARepository.save(entity);
    }

    @Override
    public void cambiarPassword(Long id, CambiarPasswordDto dto) {
        Long empresaId = getEmpresaId();
        UsuarioEntity entity = usuarioJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (!passwordEncoder.matches(dto.getPasswordActual(), entity.getPasswordHash())) {
            throw new GlobalException(HttpStatus.BAD_REQUEST, "La contraseña actual es incorrecta");
        }
        entity.setPasswordHash(passwordEncoder.encode(dto.getPasswordNueva()));
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(securityUtils.getUsuarioId());
        usuarioJPARepository.save(entity);
    }

    @Override
    public void resetPassword(Long id, String nuevaPassword) {
        Long empresaId = getEmpresaId();
        Long usuarioActualId = securityUtils.getUsuarioId();
        UsuarioEntity entity = usuarioJPARepository.findByIdAndEmpresaIdAndDeletedAtIsNull(id, empresaId)
                .orElseThrow(() -> new GlobalException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        entity.setPasswordHash(passwordEncoder.encode(nuevaPassword));
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(usuarioActualId);
        usuarioJPARepository.save(entity);
    }
}
