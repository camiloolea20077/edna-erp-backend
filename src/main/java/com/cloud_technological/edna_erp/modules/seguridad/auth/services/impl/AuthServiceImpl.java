package com.cloud_technological.edna_erp.modules.seguridad.auth.services.impl;

import com.cloud_technological.edna_erp.config.JwtService;
import com.cloud_technological.edna_erp.modules.empresas.entities.EmpresaEntity;
import com.cloud_technological.edna_erp.modules.empresas.entities.SedeEntity;
import com.cloud_technological.edna_erp.modules.empresas.repositories.jpa.EmpresaJPARepository;
import com.cloud_technological.edna_erp.modules.empresas.repositories.jpa.SedeJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.CreateSuperAdminDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.LoginDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.LoginResponseDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.services.AuthService;
import com.cloud_technological.edna_erp.modules.seguridad.roles.entities.RolEntity;
import com.cloud_technological.edna_erp.modules.seguridad.roles.repositories.jpa.RolJPARepository;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.entities.UsuarioEntity;
import com.cloud_technological.edna_erp.modules.seguridad.usuarios.repositories.jpa.UsuarioJPARepository;
import com.cloud_technological.edna_erp.utils.GlobalException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UsuarioJPARepository usuarioJPARepository;

    @Autowired
    private EmpresaJPARepository empresaJPARepository;

    @Autowired
    private SedeJPARepository sedeJPARepository;

    @Autowired
    private RolJPARepository rolJPARepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = false)
    public LoginResponseDto login(LoginDto dto) {
        // 1. Buscar usuario por email
        UsuarioEntity usuario = usuarioJPARepository.findByEmailAndDeletedAtIsNull(dto.getEmail())
                .orElseThrow(() -> new GlobalException(HttpStatus.UNAUTHORIZED,
                        "Credenciales incorrectas"));

        // 2. Validar estado activo
        if (usuario.getActivo() == 0 || usuario.getEstadoAcceso() == 0) {
            throw new GlobalException(HttpStatus.FORBIDDEN,
                    "Usuario inactivo o bloqueado. Contacte al administrador.");
        }

        // 3. Validar contraseña
        if (!passwordEncoder.matches(dto.getPassword(), usuario.getPasswordHash())) {
            throw new GlobalException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        // 4. Obtener rol principal
        String rol = obtenerRolPrincipal(usuario.getId());

        // 5. Obtener nombre de empresa
        String nombreEmpresa = obtenerNombreEmpresa(usuario.getEmpresaId());

        // 6. Actualizar último acceso
        usuario.setUltimoAccesoAt(LocalDateTime.now());
        usuarioJPARepository.save(usuario);

        // 7. Generar token
        String token = jwtService.generarToken(
                usuario.getId(),
                usuario.getEmpresaId().intValue(),
                usuario.getSedeId(),
                rol
        );

        return new LoginResponseDto(
                token, "Bearer",
                usuario.getId(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getEmail(),
                usuario.getEmpresaId().intValue(),
                usuario.getSedeId(),
                rol,
                nombreEmpresa
        );
    }

    @Override
    @Transactional
    public LoginResponseDto crearSuperAdmin(CreateSuperAdminDto dto) {
        // Verificar que no exista ya un usuario con ese email
        if (usuarioJPARepository.existsByEmailAndDeletedAtIsNull(dto.getEmail())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe un usuario con el email: " + dto.getEmail());
        }

        // Verificar que no exista ya empresa con ese NIT
        if (empresaJPARepository.existsByNitAndDeletedAtIsNull(dto.getNit())) {
            throw new GlobalException(HttpStatus.CONFLICT,
                    "Ya existe una empresa con el NIT: " + dto.getNit());
        }

        // 1. Crear empresa
        EmpresaEntity empresa = new EmpresaEntity();
        empresa.setNombre(dto.getNombreEmpresa());
        empresa.setRazonSocial(dto.getRazonSocial());
        empresa.setNit(dto.getNit());
        empresa.setActivo((short) 1);
        empresa.setCreatedAt(LocalDateTime.now());
        empresa = empresaJPARepository.save(empresa);

        // 2. Crear sede principal
        SedeEntity sede = new SedeEntity();
        sede.setEmpresaId(empresa.getId());
        sede.setCodigo("PRINCIPAL");
        sede.setNombre(dto.getNombreSede() != null ? dto.getNombreSede() : "Principal");
        sede.setEsPrincipal((short) 1);
        sede.setActivo((short) 1);
        sede.setCreatedAt(LocalDateTime.now());
        sede = sedeJPARepository.save(sede);

        // 3. Crear rol SUPER_ADMIN para esta empresa
        RolEntity rol = new RolEntity();
        rol.setEmpresaId(empresa.getId());
        rol.setNombre("SUPER_ADMIN");
        rol.setDescripcion("Super administrador de la empresa");
        rol.setEsSistema((short) 1);
        rol.setActivo((short) 1);
        rol.setCreatedAt(LocalDateTime.now());
        rol = rolJPARepository.save(rol);

        // 4. Crear usuario SUPER_ADMIN
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setEmpresaId(empresa.getId());
        usuario.setSedeId(sede.getId());
        usuario.setUsername(dto.getEmail());
        usuario.setEmail(dto.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        usuario.setNombres(dto.getNombres());
        usuario.setApellidos(dto.getApellidos());
        usuario.setTelefono(dto.getTelefono());
        usuario.setEstadoAcceso((short) 1);
        usuario.setRequiere2fa((short) 0);
        usuario.setActivo((short) 1);
        usuario.setCreatedAt(LocalDateTime.now());
        usuario = usuarioJPARepository.save(usuario);

        // 5. Asignar rol al usuario (tabla usuario_roles)
        jdbcTemplate.update(
                "INSERT INTO usuario_roles (usuario_id, rol_id, activo, created_at) VALUES (?, ?, 1, NOW())",
                usuario.getId(), rol.getId()
        );

        // 6. Generar token
        String token = jwtService.generarToken(
                usuario.getId(),
                empresa.getId().intValue(),
                sede.getId(),
                "SUPER_ADMIN"
        );

        return new LoginResponseDto(
                token, "Bearer",
                usuario.getId(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getEmail(),
                empresa.getId().intValue(),
                sede.getId(),
                "SUPER_ADMIN",
                empresa.getNombre()
        );
    }

    // ── helpers ─────────────────────────────────────────────────────────────
    private String obtenerRolPrincipal(Long usuarioId) {
        try {
            return jdbcTemplate.queryForObject("""
                    SELECT r.nombre FROM roles r
                    INNER JOIN usuario_roles ur ON ur.rol_id = r.id
                    WHERE ur.usuario_id = ? AND ur.activo = 1 AND ur.deleted_at IS NULL
                    LIMIT 1
                    """, String.class, usuarioId);
        } catch (Exception e) {
            return "USER";
        }
    }

    private String obtenerNombreEmpresa(Long empresaId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT nombre FROM empresas WHERE id = ?", String.class, empresaId);
        } catch (Exception e) {
            return "";
        }
    }
}
