package com.cloud_technological.edna_erp.utils;

public interface ErrorLogService {
    void registrarAsync(String metodo, String endpoint, int status, String mensaje,
                        String detalle, String username, String ip);
}
