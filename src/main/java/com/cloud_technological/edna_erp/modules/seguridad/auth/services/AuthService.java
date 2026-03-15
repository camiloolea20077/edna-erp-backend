package com.cloud_technological.edna_erp.modules.seguridad.auth.services;

import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.CreateSuperAdminDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.LoginDto;
import com.cloud_technological.edna_erp.modules.seguridad.auth.dto.LoginResponseDto;

public interface AuthService {
    LoginResponseDto login(LoginDto dto);
    LoginResponseDto crearSuperAdmin(CreateSuperAdminDto dto);
}
