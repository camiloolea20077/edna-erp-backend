-- =========================================================
-- ERP COLOMBIA PREMIUM
-- SQL COMPLETO FASE 1 A FASE 6
-- PostgreSQL | Multiempresa | Multisede | Colombia First
-- =========================================================
-- Convenciones:
-- - activo SMALLINT: 1 activo, 0 inactivo
-- - soft delete: deleted_at
-- - auditoria base en tablas de negocio
-- - empresa_id obligatorio en tablas operativas
-- =========================================================

BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =========================================================
-- FUNCION AUXILIAR DE updated_at
-- =========================================================
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- =========================================================
-- FASE 1 - CORE OPERATIVO
-- =========================================================

-- -------------------------
-- GEOGRAFIA Y PARAMETROS
-- -------------------------
CREATE TABLE paises (
    id BIGSERIAL PRIMARY KEY,
    codigo_iso2 VARCHAR(5) NOT NULL UNIQUE,
    codigo_iso3 VARCHAR(5),
    nombre VARCHAR(120) NOT NULL,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE departamentos (
    id BIGSERIAL PRIMARY KEY,
    pais_id BIGINT NOT NULL REFERENCES paises(id),
    codigo VARCHAR(20),
    nombre VARCHAR(120) NOT NULL,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_departamentos UNIQUE (pais_id, nombre)
);

CREATE TABLE ciudades (
    id BIGSERIAL PRIMARY KEY,
    pais_id BIGINT NOT NULL REFERENCES paises(id),
    departamento_id BIGINT NOT NULL REFERENCES departamentos(id),
    codigo VARCHAR(20),
    nombre VARCHAR(120) NOT NULL,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_ciudades UNIQUE (departamento_id, nombre)
);

CREATE TABLE listas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT,
    codigo VARCHAR(80) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    es_global SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_listas UNIQUE (empresa_id, codigo)
);

CREATE TABLE lista_items (
    id BIGSERIAL PRIMARY KEY,
    lista_id BIGINT NOT NULL REFERENCES listas(id),
    codigo VARCHAR(80) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    valor VARCHAR(200),
    orden_visual INTEGER DEFAULT 0,
    metadata JSONB,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_lista_items UNIQUE (lista_id, codigo)
);

-- -------------------------
-- CORE
-- -------------------------
CREATE TABLE empresas (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    razon_social VARCHAR(250) NOT NULL,
    nit VARCHAR(50) NOT NULL UNIQUE,
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    codigo_postal VARCHAR(20),
    logo_url TEXT,
    sitio_web VARCHAR(200),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

ALTER TABLE listas
ADD CONSTRAINT fk_listas_empresa FOREIGN KEY (empresa_id) REFERENCES empresas(id);

CREATE TABLE sedes (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    codigo VARCHAR(50),
    nombre VARCHAR(150) NOT NULL,
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    es_principal SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_sedes UNIQUE (empresa_id, codigo)
);

CREATE TABLE modulos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    orden_visual INTEGER,
    ruta VARCHAR(200),
    icono VARCHAR(100),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    es_sistema SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_roles UNIQUE (empresa_id, nombre)
);

CREATE TABLE permisos (
    id BIGSERIAL PRIMARY KEY,
    modulo_id BIGINT REFERENCES modulos(id),
    codigo VARCHAR(100) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    username VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash TEXT NOT NULL,
    nombres VARCHAR(150) NOT NULL,
    apellidos VARCHAR(150),
    telefono VARCHAR(50),
    estado_acceso SMALLINT NOT NULL DEFAULT 1,
    ultimo_acceso_at TIMESTAMP,
    requiere_2fa SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_usuarios_empresa_username UNIQUE (empresa_id, username),
    CONSTRAINT uq_usuarios_email UNIQUE (email)
);

CREATE TABLE usuario_roles (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    rol_id BIGINT NOT NULL REFERENCES roles(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_usuario_roles UNIQUE (usuario_id, rol_id)
);

CREATE TABLE rol_permisos (
    id BIGSERIAL PRIMARY KEY,
    rol_id BIGINT NOT NULL REFERENCES roles(id),
    permiso_id BIGINT NOT NULL REFERENCES permisos(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_rol_permisos UNIQUE (rol_id, permiso_id)
);

CREATE TABLE configuracion_empresa (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    clave VARCHAR(120) NOT NULL,
    valor TEXT,
    tipo_dato VARCHAR(30) DEFAULT 'string',
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_configuracion_empresa UNIQUE (empresa_id, clave)
);

CREATE TABLE parametros_sistema (
    id BIGSERIAL PRIMARY KEY,
    clave VARCHAR(120) NOT NULL UNIQUE,
    valor TEXT,
    tipo_dato VARCHAR(30) DEFAULT 'string',
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE archivos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    modulo_id BIGINT REFERENCES modulos(id),
    entidad VARCHAR(100),
    entidad_id BIGINT,
    nombre_original VARCHAR(255) NOT NULL,
    nombre_almacenado VARCHAR(255) NOT NULL,
    extension VARCHAR(20),
    mime_type VARCHAR(100),
    ruta TEXT NOT NULL,
    tamano_bytes BIGINT,
    hash_archivo VARCHAR(128),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE notificaciones (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    usuario_id BIGINT REFERENCES usuarios(id),
    tipo VARCHAR(50),
    titulo VARCHAR(200) NOT NULL,
    mensaje TEXT NOT NULL,
    url_accion TEXT,
    leida SMALLINT NOT NULL DEFAULT 0,
    fecha_lectura TIMESTAMP,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE auditoria_log (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    usuario_id BIGINT REFERENCES usuarios(id),
    modulo_id BIGINT REFERENCES modulos(id),
    tabla_afectada VARCHAR(120),
    registro_id BIGINT,
    accion VARCHAR(30) NOT NULL,
    valores_anteriores JSONB,
    valores_nuevos JSONB,
    ip_origen VARCHAR(50),
    user_agent TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- TERCEROS
-- -------------------------
CREATE TABLE terceros (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    tipo_tercero_id BIGINT REFERENCES lista_items(id),
    tipo_documento_id BIGINT REFERENCES lista_items(id),
    numero_documento VARCHAR(60) NOT NULL,
    digito_verificacion VARCHAR(5),
    nombre VARCHAR(120),
    apellido VARCHAR(120),
    razon_social VARCHAR(250),
    telefono VARCHAR(50),
    celular VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    fecha_nacimiento DATE,
    contacto_principal VARCHAR(150),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_terceros_empresa_documento UNIQUE (empresa_id, numero_documento)
);

ALTER TABLE usuarios
ADD COLUMN tercero_id BIGINT REFERENCES terceros(id);

CREATE TABLE terceros_contactos (
    id BIGSERIAL PRIMARY KEY,
    tercero_id BIGINT NOT NULL REFERENCES terceros(id) ON DELETE CASCADE,
    nombre VARCHAR(150) NOT NULL,
    cargo VARCHAR(100),
    telefono VARCHAR(50),
    celular VARCHAR(50),
    email VARCHAR(150),
    es_principal SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE bancos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    pais_id BIGINT REFERENCES paises(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE terceros_bancos (
    id BIGSERIAL PRIMARY KEY,
    tercero_id BIGINT NOT NULL REFERENCES terceros(id) ON DELETE CASCADE,
    banco_id BIGINT NOT NULL REFERENCES bancos(id),
    tipo_cuenta_id BIGINT REFERENCES lista_items(id),
    numero_cuenta VARCHAR(80) NOT NULL,
    titular VARCHAR(200),
    es_principal SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_terceros_bancos UNIQUE (tercero_id, numero_cuenta)
);

-- -------------------------
-- INVENTARIO Y COMPRAS
-- -------------------------
CREATE TABLE categorias (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    categoria_padre_id BIGINT REFERENCES categorias(id),
    codigo VARCHAR(50),
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_categorias UNIQUE (empresa_id, codigo)
);

CREATE TABLE unidades_medida (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    abreviatura VARCHAR(20),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_unidades_medida UNIQUE (empresa_id, codigo)
);

CREATE TABLE productos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    categoria_id BIGINT REFERENCES categorias(id),
    unidad_medida_id BIGINT REFERENCES unidades_medida(id),
    codigo VARCHAR(80) NOT NULL,
    codigo_barras VARCHAR(100),
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    tipo_producto_id BIGINT REFERENCES lista_items(id),
    maneja_inventario SMALLINT NOT NULL DEFAULT 1,
    maneja_lotes SMALLINT NOT NULL DEFAULT 0,
    maneja_series SMALLINT NOT NULL DEFAULT 0,
    costo_promedio NUMERIC(18,6) NOT NULL DEFAULT 0,
    precio_venta NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_id BIGINT REFERENCES lista_items(id),
    stock_minimo NUMERIC(18,4) DEFAULT 0,
    stock_maximo NUMERIC(18,4) DEFAULT 0,
    peso NUMERIC(18,4),
    volumen NUMERIC(18,4),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_productos UNIQUE (empresa_id, codigo)
);

CREATE TABLE producto_unidades (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    producto_id BIGINT NOT NULL REFERENCES productos(id),
    unidad_medida_id BIGINT NOT NULL REFERENCES unidades_medida(id),
    es_principal SMALLINT NOT NULL DEFAULT 0,
    factor_conversion NUMERIC(18,6) NOT NULL DEFAULT 1,
    codigo_barras VARCHAR(100),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_producto_unidades UNIQUE (producto_id, unidad_medida_id)
);

CREATE TABLE bodegas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT NOT NULL REFERENCES sedes(id),
    codigo VARCHAR(50),
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    es_principal SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_bodegas UNIQUE (empresa_id, sede_id, codigo)
);

CREATE TABLE inventario_sede (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT NOT NULL REFERENCES sedes(id),
    bodega_id BIGINT REFERENCES bodegas(id),
    producto_id BIGINT NOT NULL REFERENCES productos(id),
    stock_actual NUMERIC(18,4) NOT NULL DEFAULT 0,
    stock_reservado NUMERIC(18,4) NOT NULL DEFAULT 0,
    stock_disponible NUMERIC(18,4) NOT NULL DEFAULT 0,
    costo_promedio NUMERIC(18,6) NOT NULL DEFAULT 0,
    ultima_entrada_at TIMESTAMP,
    ultima_salida_at TIMESTAMP,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_inventario_sede UNIQUE (empresa_id, sede_id, bodega_id, producto_id)
);

CREATE TABLE movimientos_inventario (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    bodega_id BIGINT REFERENCES bodegas(id),
    producto_id BIGINT NOT NULL REFERENCES productos(id),
    tercero_id BIGINT REFERENCES terceros(id),
    tipo_movimiento_id BIGINT REFERENCES lista_items(id),
    fecha_movimiento TIMESTAMP NOT NULL,
    documento_origen VARCHAR(80),
    modulo_origen VARCHAR(50),
    referencia VARCHAR(150),
    cantidad NUMERIC(18,4) NOT NULL,
    costo_unitario NUMERIC(18,6) NOT NULL DEFAULT 0,
    costo_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE traslado_inventario (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_origen_id BIGINT NOT NULL REFERENCES sedes(id),
    bodega_origen_id BIGINT REFERENCES bodegas(id),
    sede_destino_id BIGINT NOT NULL REFERENCES sedes(id),
    bodega_destino_id BIGINT REFERENCES bodegas(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    fecha_aplicacion TIMESTAMP,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_traslado_inventario UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE traslado_inventario_detalle (
    id BIGSERIAL PRIMARY KEY,
    traslado_id BIGINT NOT NULL REFERENCES traslado_inventario(id) ON DELETE CASCADE,
    producto_id BIGINT NOT NULL REFERENCES productos(id),
    cantidad NUMERIC(18,4) NOT NULL,
    costo_unitario NUMERIC(18,6) NOT NULL DEFAULT 0,
    costo_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE ordenes_compra (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    comprador_id BIGINT REFERENCES usuarios(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    fecha_entrega DATE,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    descuento_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_ordenes_compra UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE orden_compra_detalle (
    id BIGSERIAL PRIMARY KEY,
    orden_compra_id BIGINT NOT NULL REFERENCES ordenes_compra(id) ON DELETE CASCADE,
    producto_id BIGINT REFERENCES productos(id),
    descripcion TEXT,
    cantidad NUMERIC(18,4) NOT NULL,
    cantidad_recibida NUMERIC(18,4) NOT NULL DEFAULT 0,
    precio_unitario NUMERIC(18,6) NOT NULL,
    descuento_porcentaje NUMERIC(8,4) DEFAULT 0,
    impuesto_id BIGINT REFERENCES lista_items(id),
    impuesto_porcentaje NUMERIC(8,4) DEFAULT 0,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE facturas_proveedor (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    orden_compra_id BIGINT REFERENCES ordenes_compra(id),
    numero_documento VARCHAR(80) NOT NULL,
    numero_factura_ext VARCHAR(80),
    fecha_documento DATE NOT NULL,
    fecha_vencimiento DATE,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    descuento_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    retencion_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_pendiente NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_facturas_proveedor UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE factura_proveedor_detalle (
    id BIGSERIAL PRIMARY KEY,
    factura_proveedor_id BIGINT NOT NULL REFERENCES facturas_proveedor(id) ON DELETE CASCADE,
    producto_id BIGINT REFERENCES productos(id),
    descripcion TEXT,
    cantidad NUMERIC(18,4) NOT NULL,
    precio_unitario NUMERIC(18,6) NOT NULL,
    descuento_porcentaje NUMERIC(8,4) DEFAULT 0,
    impuesto_id BIGINT REFERENCES lista_items(id),
    impuesto_porcentaje NUMERIC(8,4) DEFAULT 0,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE devoluciones_compra (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    factura_proveedor_id BIGINT NOT NULL REFERENCES facturas_proveedor(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    motivo TEXT,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_devoluciones_compra UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE devolucion_compra_detalle (
    id BIGSERIAL PRIMARY KEY,
    devolucion_id BIGINT NOT NULL REFERENCES devoluciones_compra(id) ON DELETE CASCADE,
    factura_proveedor_detalle_id BIGINT REFERENCES factura_proveedor_detalle(id),
    producto_id BIGINT REFERENCES productos(id),
    cantidad NUMERIC(18,4) NOT NULL,
    precio_unitario NUMERIC(18,6) NOT NULL,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- VENTAS Y CXC
-- -------------------------
CREATE TABLE cotizaciones (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    vendedor_id BIGINT REFERENCES usuarios(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    fecha_vencimiento DATE,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    descuento_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_cotizaciones UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE cotizacion_detalle (
    id BIGSERIAL PRIMARY KEY,
    cotizacion_id BIGINT NOT NULL REFERENCES cotizaciones(id) ON DELETE CASCADE,
    producto_id BIGINT REFERENCES productos(id),
    descripcion TEXT,
    cantidad NUMERIC(18,4) NOT NULL,
    precio_unitario NUMERIC(18,6) NOT NULL,
    descuento_porcentaje NUMERIC(8,4) DEFAULT 0,
    impuesto_id BIGINT REFERENCES lista_items(id),
    impuesto_porcentaje NUMERIC(8,4) DEFAULT 0,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE pedidos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    cotizacion_id BIGINT REFERENCES cotizaciones(id),
    vendedor_id BIGINT REFERENCES usuarios(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    fecha_entrega DATE,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    descuento_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_pedidos UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE pedido_detalle (
    id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id BIGINT REFERENCES productos(id),
    descripcion TEXT,
    cantidad NUMERIC(18,4) NOT NULL,
    cantidad_despachada NUMERIC(18,4) NOT NULL DEFAULT 0,
    precio_unitario NUMERIC(18,6) NOT NULL,
    descuento_porcentaje NUMERIC(8,4) DEFAULT 0,
    impuesto_id BIGINT REFERENCES lista_items(id),
    impuesto_porcentaje NUMERIC(8,4) DEFAULT 0,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE facturas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    pedido_id BIGINT REFERENCES pedidos(id),
    vendedor_id BIGINT REFERENCES usuarios(id),
    numero_documento VARCHAR(80) NOT NULL,
    prefijo VARCHAR(20),
    fecha_documento DATE NOT NULL,
    fecha_vencimiento DATE,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    descuento_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    retencion_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_pendiente NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_facturas UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE factura_detalle (
    id BIGSERIAL PRIMARY KEY,
    factura_id BIGINT NOT NULL REFERENCES facturas(id) ON DELETE CASCADE,
    producto_id BIGINT REFERENCES productos(id),
    descripcion TEXT,
    cantidad NUMERIC(18,4) NOT NULL,
    precio_unitario NUMERIC(18,6) NOT NULL,
    descuento_porcentaje NUMERIC(8,4) DEFAULT 0,
    impuesto_id BIGINT REFERENCES lista_items(id),
    impuesto_porcentaje NUMERIC(8,4) DEFAULT 0,
    centro_costo_id BIGINT,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE devoluciones_venta (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    factura_id BIGINT NOT NULL REFERENCES facturas(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    motivo TEXT,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    impuesto_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_devoluciones_venta UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE devolucion_venta_detalle (
    id BIGSERIAL PRIMARY KEY,
    devolucion_id BIGINT NOT NULL REFERENCES devoluciones_venta(id) ON DELETE CASCADE,
    factura_detalle_id BIGINT REFERENCES factura_detalle(id),
    producto_id BIGINT REFERENCES productos(id),
    cantidad NUMERIC(18,4) NOT NULL,
    precio_unitario NUMERIC(18,6) NOT NULL,
    subtotal NUMERIC(18,6) NOT NULL DEFAULT 0,
    total NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE cuentas_cobrar (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    factura_id BIGINT REFERENCES facturas(id),
    fecha_documento DATE NOT NULL,
    fecha_vencimiento DATE,
    numero_documento VARCHAR(80) NOT NULL,
    valor_original NUMERIC(18,6) NOT NULL,
    saldo_actual NUMERIC(18,6) NOT NULL,
    estado_cartera_id BIGINT REFERENCES lista_items(id),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_cuentas_cobrar UNIQUE (empresa_id, numero_documento)
);

-- -------------------------
-- TESORERIA, CAJA Y CXP
-- -------------------------
CREATE TABLE cajas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    responsable_id BIGINT REFERENCES usuarios(id),
    saldo_inicial NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_actual NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_cajas UNIQUE (empresa_id, codigo)
);

CREATE TABLE aperturas_caja (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    caja_id BIGINT NOT NULL REFERENCES cajas(id),
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    fecha_apertura TIMESTAMP NOT NULL,
    fecha_cierre TIMESTAMP,
    saldo_inicial NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_cierre NUMERIC(18,6),
    estado_apertura SMALLINT NOT NULL DEFAULT 1,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE movimientos_caja (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    caja_id BIGINT NOT NULL REFERENCES cajas(id),
    apertura_caja_id BIGINT REFERENCES aperturas_caja(id),
    tercero_id BIGINT REFERENCES terceros(id),
    tipo_movimiento_id BIGINT REFERENCES lista_items(id),
    fecha_movimiento TIMESTAMP NOT NULL,
    numero_documento VARCHAR(80),
    modulo_origen VARCHAR(50),
    referencia_id BIGINT,
    descripcion TEXT,
    ingreso NUMERIC(18,6) NOT NULL DEFAULT 0,
    egreso NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_resultante NUMERIC(18,6),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT chk_movimientos_caja CHECK ((ingreso >= 0) AND (egreso >= 0) AND NOT (ingreso > 0 AND egreso > 0))
);

CREATE TABLE cuentas_bancarias (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    banco_id BIGINT NOT NULL REFERENCES bancos(id),
    tipo_cuenta_id BIGINT REFERENCES lista_items(id),
    numero_cuenta VARCHAR(80) NOT NULL,
    titular VARCHAR(200),
    saldo_actual NUMERIC(18,6) NOT NULL DEFAULT 0,
    activa_banca SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_cuentas_bancarias UNIQUE (empresa_id, numero_cuenta)
);

CREATE TABLE movimientos_bancarios (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    cuenta_bancaria_id BIGINT NOT NULL REFERENCES cuentas_bancarias(id),
    tercero_id BIGINT REFERENCES terceros(id),
    fecha_movimiento TIMESTAMP NOT NULL,
    numero_documento VARCHAR(80),
    tipo_movimiento_id BIGINT REFERENCES lista_items(id),
    descripcion TEXT,
    debito NUMERIC(18,6) NOT NULL DEFAULT 0,
    credito NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_resultante NUMERIC(18,6),
    conciliado SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT chk_movimientos_bancarios CHECK ((debito >= 0) AND (credito >= 0) AND NOT (debito > 0 AND credito > 0))
);

CREATE TABLE conciliaciones_bancarias (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    cuenta_bancaria_id BIGINT NOT NULL REFERENCES cuentas_bancarias(id),
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    saldo_extracto NUMERIC(18,6) NOT NULL DEFAULT 0,
    saldo_sistema NUMERIC(18,6) NOT NULL DEFAULT 0,
    diferencia NUMERIC(18,6) NOT NULL DEFAULT 0,
    estado_conciliacion SMALLINT NOT NULL DEFAULT 1,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE recibos_caja (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    caja_id BIGINT REFERENCES cajas(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    tipo_pago_id BIGINT REFERENCES lista_items(id),
    cuenta_contable_id BIGINT,
    valor_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    referencia_pago VARCHAR(100),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_recibos_caja UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE recibo_detalle (
    id BIGSERIAL PRIMARY KEY,
    recibo_caja_id BIGINT NOT NULL REFERENCES recibos_caja(id) ON DELETE CASCADE,
    cuenta_cobrar_id BIGINT NOT NULL REFERENCES cuentas_cobrar(id),
    valor_aplicado NUMERIC(18,6) NOT NULL,
    descuento NUMERIC(18,6) NOT NULL DEFAULT 0,
    retencion NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE cuentas_pagar (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    factura_proveedor_id BIGINT REFERENCES facturas_proveedor(id),
    fecha_documento DATE NOT NULL,
    fecha_vencimiento DATE,
    numero_documento VARCHAR(80) NOT NULL,
    valor_original NUMERIC(18,6) NOT NULL,
    saldo_actual NUMERIC(18,6) NOT NULL,
    estado_cartera_id BIGINT REFERENCES lista_items(id),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_cuentas_pagar UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE egresos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    caja_id BIGINT REFERENCES cajas(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    tipo_pago_id BIGINT REFERENCES lista_items(id),
    cuenta_contable_id BIGINT,
    valor_total NUMERIC(18,6) NOT NULL DEFAULT 0,
    referencia_pago VARCHAR(100),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_egresos UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE egreso_detalle (
    id BIGSERIAL PRIMARY KEY,
    egreso_id BIGINT NOT NULL REFERENCES egresos(id) ON DELETE CASCADE,
    cuenta_pagar_id BIGINT NOT NULL REFERENCES cuentas_pagar(id),
    valor_aplicado NUMERIC(18,6) NOT NULL,
    descuento NUMERIC(18,6) NOT NULL DEFAULT 0,
    retencion NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- CONTABILIDAD
-- -------------------------
CREATE TABLE plan_cuentas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    cuenta_padre_id BIGINT REFERENCES plan_cuentas(id),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    tipo_cuenta_id BIGINT REFERENCES lista_items(id),
    nivel SMALLINT NOT NULL,
    naturaleza VARCHAR(1) NOT NULL,
    permite_movimiento SMALLINT NOT NULL DEFAULT 1,
    exige_tercero SMALLINT NOT NULL DEFAULT 0,
    exige_centro_costo SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_plan_cuentas UNIQUE (empresa_id, codigo),
    CONSTRAINT chk_plan_cuentas_naturaleza CHECK (naturaleza IN ('D','C'))
);

CREATE TABLE centros_costo (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    centro_padre_id BIGINT REFERENCES centros_costo(id),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_centros_costo UNIQUE (empresa_id, codigo)
);

CREATE TABLE periodos_contables (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    anio INTEGER NOT NULL,
    mes SMALLINT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    cerrado SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_periodos_contables UNIQUE (empresa_id, anio, mes)
);

CREATE TABLE comprobantes (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    periodo_contable_id BIGINT REFERENCES periodos_contables(id),
    tipo_comprobante_id BIGINT REFERENCES lista_items(id),
    numero_documento VARCHAR(80) NOT NULL,
    fecha_documento DATE NOT NULL,
    fecha_contable DATE NOT NULL,
    tercero_id BIGINT REFERENCES terceros(id),
    concepto TEXT NOT NULL,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    total_debito NUMERIC(18,6) NOT NULL DEFAULT 0,
    total_credito NUMERIC(18,6) NOT NULL DEFAULT 0,
    referencia_externa VARCHAR(120),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_comprobantes UNIQUE (empresa_id, numero_documento)
);

CREATE TABLE comprobante_detalle (
    id BIGSERIAL PRIMARY KEY,
    comprobante_id BIGINT NOT NULL REFERENCES comprobantes(id) ON DELETE CASCADE,
    plan_cuenta_id BIGINT NOT NULL REFERENCES plan_cuentas(id),
    tercero_id BIGINT REFERENCES terceros(id),
    centro_costo_id BIGINT REFERENCES centros_costo(id),
    descripcion TEXT,
    debito NUMERIC(18,6) NOT NULL DEFAULT 0,
    credito NUMERIC(18,6) NOT NULL DEFAULT 0,
    base_impuesto NUMERIC(18,6) DEFAULT 0,
    documento_referencia VARCHAR(100),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT chk_comprobante_detalle CHECK ((debito >= 0) AND (credito >= 0) AND NOT (debito > 0 AND credito > 0))
);

ALTER TABLE factura_detalle
ADD CONSTRAINT fk_factura_detalle_centro_costo FOREIGN KEY (centro_costo_id) REFERENCES centros_costo(id);

ALTER TABLE recibos_caja
ADD CONSTRAINT fk_recibos_caja_cuenta_contable FOREIGN KEY (cuenta_contable_id) REFERENCES plan_cuentas(id);

ALTER TABLE egresos
ADD CONSTRAINT fk_egresos_cuenta_contable FOREIGN KEY (cuenta_contable_id) REFERENCES plan_cuentas(id);

-- =========================================================
-- FASE 2 - CUMPLIMIENTO, SST, TRIBUTARIO Y KPIs
-- =========================================================

-- -------------------------
-- TRIBUTARIO COLOMBIA
-- -------------------------
CREATE TABLE responsabilidades_fiscales (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE impuestos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    tipo_impuesto VARCHAR(40) NOT NULL,
    porcentaje NUMERIC(8,4) NOT NULL DEFAULT 0,
    cuenta_contable_id BIGINT REFERENCES plan_cuentas(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_impuestos UNIQUE (empresa_id, codigo)
);

CREATE TABLE retenciones (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    tipo_retencion VARCHAR(40) NOT NULL,
    porcentaje NUMERIC(8,4) NOT NULL DEFAULT 0,
    base_minima NUMERIC(18,6) NOT NULL DEFAULT 0,
    cuenta_contable_id BIGINT REFERENCES plan_cuentas(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_retenciones UNIQUE (empresa_id, codigo)
);

CREATE TABLE terceros_responsabilidades_fiscales (
    id BIGSERIAL PRIMARY KEY,
    tercero_id BIGINT NOT NULL REFERENCES terceros(id) ON DELETE CASCADE,
    responsabilidad_fiscal_id BIGINT NOT NULL REFERENCES responsabilidades_fiscales(id),
    fecha_inicio DATE NOT NULL DEFAULT CURRENT_DATE,
    fecha_fin DATE,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE factura_impuestos (
    id BIGSERIAL PRIMARY KEY,
    factura_id BIGINT NOT NULL REFERENCES facturas(id) ON DELETE CASCADE,
    factura_detalle_id BIGINT REFERENCES factura_detalle(id),
    impuesto_id BIGINT NOT NULL REFERENCES impuestos(id),
    base NUMERIC(18,6) NOT NULL DEFAULT 0,
    porcentaje NUMERIC(8,4) NOT NULL DEFAULT 0,
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE factura_retenciones (
    id BIGSERIAL PRIMARY KEY,
    factura_id BIGINT NOT NULL REFERENCES facturas(id) ON DELETE CASCADE,
    retencion_id BIGINT NOT NULL REFERENCES retenciones(id),
    base NUMERIC(18,6) NOT NULL DEFAULT 0,
    porcentaje NUMERIC(8,4) NOT NULL DEFAULT 0,
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE factura_proveedor_retenciones (
    id BIGSERIAL PRIMARY KEY,
    factura_proveedor_id BIGINT NOT NULL REFERENCES facturas_proveedor(id) ON DELETE CASCADE,
    retencion_id BIGINT NOT NULL REFERENCES retenciones(id),
    base NUMERIC(18,6) NOT NULL DEFAULT 0,
    porcentaje NUMERIC(8,4) NOT NULL DEFAULT 0,
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- TALENTO HUMANO, CONTRATACION Y SST
-- -------------------------
CREATE TABLE aseguradoras (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50),
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    tipo_aseguradora_id BIGINT REFERENCES lista_items(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE eps (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50),
    regimen_eps_id BIGINT REFERENCES lista_items(id),
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE fondos_pension (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50),
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE arl (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50),
    clase_riesgo_maxima SMALLINT,
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE cajas_compensacion (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50),
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE cesantias_fondos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50),
    telefono VARCHAR(50),
    email VARCHAR(150),
    direccion VARCHAR(255),
    pais_id BIGINT REFERENCES paises(id),
    departamento_id BIGINT REFERENCES departamentos(id),
    ciudad_id BIGINT REFERENCES ciudades(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE tipos_contrato (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(40) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    requiere_fecha_fin SMALLINT NOT NULL DEFAULT 0,
    genera_prestaciones SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_tipos_contrato UNIQUE (empresa_id, codigo)
);

CREATE TABLE cargos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    codigo VARCHAR(50),
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    area VARCHAR(100),
    salario_base NUMERIC(18,6),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_cargos UNIQUE (empresa_id, codigo)
);

CREATE TABLE empleados (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    tercero_id BIGINT NOT NULL REFERENCES terceros(id),
    cargo_id BIGINT REFERENCES cargos(id),
    jefe_id BIGINT REFERENCES empleados(id),
    codigo_empleado VARCHAR(50) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    fecha_retiro DATE,
    tipo_contrato_id BIGINT REFERENCES tipos_contrato(id),
    salario NUMERIC(18,6),
    eps_id BIGINT REFERENCES eps(id),
    fondo_pension_id BIGINT REFERENCES fondos_pension(id),
    arl_id BIGINT REFERENCES arl(id),
    caja_compensacion_id BIGINT REFERENCES cajas_compensacion(id),
    fondo_cesantias_id BIGINT REFERENCES cesantias_fondos(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_empleados_codigo UNIQUE (empresa_id, codigo_empleado),
    CONSTRAINT uq_empleados_tercero UNIQUE (tercero_id)
);

CREATE TABLE contratos_empleado (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    tipo_contrato_id BIGINT REFERENCES tipos_contrato(id),
    numero_contrato VARCHAR(80) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE,
    salario_base NUMERIC(18,6) NOT NULL DEFAULT 0,
    auxilio_transporte NUMERIC(18,6) NOT NULL DEFAULT 0,
    jornada_tipo_id BIGINT REFERENCES lista_items(id),
    periodicidad_pago_id BIGINT REFERENCES lista_items(id),
    estado_contrato_id BIGINT REFERENCES lista_items(id),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_contratos_empleado UNIQUE (empresa_id, numero_contrato)
);

CREATE TABLE novedades_empleado (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    contrato_id BIGINT REFERENCES contratos_empleado(id),
    tipo_novedad_id BIGINT REFERENCES lista_items(id),
    fecha_novedad DATE NOT NULL,
    fecha_inicio DATE,
    fecha_fin DATE,
    valor NUMERIC(18,6) DEFAULT 0,
    descripcion TEXT,
    afecta_nomina SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE asistencia (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha DATE NOT NULL,
    hora_entrada TIMESTAMP,
    hora_salida TIMESTAMP,
    horas_trabajadas NUMERIC(10,2),
    novedad VARCHAR(150),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_asistencia UNIQUE (empleado_id, fecha)
);

CREATE TABLE vacaciones (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    dias NUMERIC(10,2) NOT NULL,
    estado_solicitud_id BIGINT REFERENCES lista_items(id),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE incapacidades (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    dias NUMERIC(10,2) NOT NULL,
    tipo_incapacidad_id BIGINT REFERENCES lista_items(id),
    entidad VARCHAR(150),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE perfiles_cargo (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    cargo_id BIGINT NOT NULL REFERENCES cargos(id),
    objetivo_cargo TEXT,
    funciones TEXT,
    competencias TEXT,
    nivel_educativo VARCHAR(120),
    experiencia_requerida TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE factores_riesgo (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    tipo_riesgo VARCHAR(60),
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE perfil_cargo_riesgos (
    id BIGSERIAL PRIMARY KEY,
    perfil_cargo_id BIGINT NOT NULL REFERENCES perfiles_cargo(id) ON DELETE CASCADE,
    factor_riesgo_id BIGINT NOT NULL REFERENCES factores_riesgo(id),
    nivel_riesgo VARCHAR(30),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE examenes_ocupacionales (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    tipo_examen VARCHAR(50),
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE empleado_examenes_ocupacionales (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    examen_ocupacional_id BIGINT NOT NULL REFERENCES examenes_ocupacionales(id),
    fecha_examen DATE NOT NULL,
    resultado VARCHAR(100),
    aptitud VARCHAR(100),
    observaciones TEXT,
    proximo_control DATE,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE dotacion (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    vida_util_meses INTEGER,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_dotacion UNIQUE (empresa_id, codigo)
);

CREATE TABLE dotacion_empleado (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    dotacion_id BIGINT NOT NULL REFERENCES dotacion(id),
    fecha_entrega DATE NOT NULL,
    cantidad NUMERIC(18,2) NOT NULL DEFAULT 1,
    fecha_reposicion DATE,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE incidentes_accidentes_trabajo (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    empleado_id BIGINT REFERENCES empleados(id),
    fecha_evento TIMESTAMP NOT NULL,
    tipo_evento_id BIGINT REFERENCES lista_items(id),
    sede_id BIGINT REFERENCES sedes(id),
    descripcion TEXT NOT NULL,
    lesionado SMALLINT NOT NULL DEFAULT 0,
    dias_incapacidad NUMERIC(10,2) DEFAULT 0,
    investigado SMALLINT NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- NOMINA
-- -------------------------
CREATE TABLE conceptos_nomina (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    tipo_concepto VARCHAR(30) NOT NULL,
    naturaleza VARCHAR(1) NOT NULL,
    formula TEXT,
    base_seguridad_social SMALLINT NOT NULL DEFAULT 0,
    base_parafiscales SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_conceptos_nomina UNIQUE (empresa_id, codigo)
);

CREATE TABLE periodos_nomina (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    tipo_nomina_id BIGINT REFERENCES lista_items(id),
    cerrado SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_periodos_nomina UNIQUE (empresa_id, fecha_inicio, fecha_fin)
);

CREATE TABLE nominas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    periodo_nomina_id BIGINT NOT NULL REFERENCES periodos_nomina(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha_liquidacion DATE NOT NULL,
    subtotal_devengado NUMERIC(18,6) NOT NULL DEFAULT 0,
    subtotal_deducido NUMERIC(18,6) NOT NULL DEFAULT 0,
    neto_pagar NUMERIC(18,6) NOT NULL DEFAULT 0,
    estado_documento_id BIGINT REFERENCES lista_items(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_nominas UNIQUE (periodo_nomina_id, empleado_id)
);

CREATE TABLE nomina_detalle (
    id BIGSERIAL PRIMARY KEY,
    nomina_id BIGINT NOT NULL REFERENCES nominas(id) ON DELETE CASCADE,
    concepto_nomina_id BIGINT NOT NULL REFERENCES conceptos_nomina(id),
    cantidad NUMERIC(18,4) NOT NULL DEFAULT 1,
    base_calculo NUMERIC(18,6) NOT NULL DEFAULT 0,
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- ACTIVOS FIJOS
-- -------------------------
CREATE TABLE activos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    codigo VARCHAR(60) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    categoria_id BIGINT REFERENCES categorias(id),
    fecha_compra DATE,
    valor_compra NUMERIC(18,6) NOT NULL DEFAULT 0,
    valor_residual NUMERIC(18,6) NOT NULL DEFAULT 0,
    vida_util_meses INTEGER,
    metodo_depreciacion VARCHAR(30),
    tercero_id BIGINT REFERENCES terceros(id),
    cuenta_activo_id BIGINT REFERENCES plan_cuentas(id),
    cuenta_depreciacion_id BIGINT REFERENCES plan_cuentas(id),
    estado_activo_id BIGINT REFERENCES lista_items(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_activos UNIQUE (empresa_id, codigo)
);

CREATE TABLE depreciaciones (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    activo_id BIGINT NOT NULL REFERENCES activos(id),
    periodo_contable_id BIGINT REFERENCES periodos_contables(id),
    fecha DATE NOT NULL,
    valor_depreciacion NUMERIC(18,6) NOT NULL,
    depreciacion_acumulada NUMERIC(18,6) NOT NULL DEFAULT 0,
    valor_en_libros NUMERIC(18,6) NOT NULL DEFAULT 0,
    comprobante_id BIGINT REFERENCES comprobantes(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE mantenimiento_activos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    activo_id BIGINT NOT NULL REFERENCES activos(id),
    tercero_id BIGINT REFERENCES terceros(id),
    fecha_programada DATE,
    fecha_ejecucion DATE,
    costo NUMERIC(18,6) NOT NULL DEFAULT 0,
    descripcion TEXT,
    estado_mantenimiento_id BIGINT REFERENCES lista_items(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- PRESUPUESTO
-- -------------------------
CREATE TABLE presupuestos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    anio INTEGER NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    estado_presupuesto_id BIGINT REFERENCES lista_items(id),
    fecha_aprobacion DATE,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_presupuestos UNIQUE (empresa_id, codigo)
);

CREATE TABLE presupuesto_detalle (
    id BIGSERIAL PRIMARY KEY,
    presupuesto_id BIGINT NOT NULL REFERENCES presupuestos(id) ON DELETE CASCADE,
    centro_costo_id BIGINT REFERENCES centros_costo(id),
    plan_cuenta_id BIGINT REFERENCES plan_cuentas(id),
    mes SMALLINT NOT NULL,
    valor_presupuestado NUMERIC(18,6) NOT NULL DEFAULT 0,
    valor_ejecutado NUMERIC(18,6) NOT NULL DEFAULT 0,
    variacion NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_presupuesto_detalle UNIQUE (presupuesto_id, centro_costo_id, plan_cuenta_id, mes)
);

CREATE TABLE ejecucion_presupuestal (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    presupuesto_id BIGINT NOT NULL REFERENCES presupuestos(id),
    presupuesto_detalle_id BIGINT REFERENCES presupuesto_detalle(id),
    comprobante_detalle_id BIGINT REFERENCES comprobante_detalle(id),
    fecha_movimiento DATE NOT NULL,
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    tipo_ejecucion VARCHAR(30),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- -------------------------
-- VISTAS MATERIALIZADAS KPI
-- -------------------------
CREATE MATERIALIZED VIEW mv_kpi_cartera AS
SELECT
    empresa_id,
    COUNT(*) AS total_documentos,
    COALESCE(SUM(valor_original),0) AS valor_original,
    COALESCE(SUM(saldo_actual),0) AS saldo_actual
FROM cuentas_cobrar
WHERE deleted_at IS NULL AND activo = 1
GROUP BY empresa_id;

CREATE MATERIALIZED VIEW mv_kpi_tesoreria AS
SELECT
    empresa_id,
    COALESCE(SUM(saldo_actual),0) AS saldo_total_bancos
FROM cuentas_bancarias
WHERE deleted_at IS NULL AND activo = 1
GROUP BY empresa_id;

CREATE MATERIALIZED VIEW mv_kpi_ventas AS
SELECT
    empresa_id,
    COUNT(*) AS total_facturas,
    COALESCE(SUM(total),0) AS ventas_totales
FROM facturas
WHERE deleted_at IS NULL AND activo = 1
GROUP BY empresa_id;

CREATE MATERIALIZED VIEW mv_kpi_presupuesto AS
SELECT
    p.empresa_id,
    p.anio,
    COALESCE(SUM(pd.valor_presupuestado),0) AS total_presupuestado,
    COALESCE(SUM(pd.valor_ejecutado),0) AS total_ejecutado
FROM presupuestos p
JOIN presupuesto_detalle pd ON pd.presupuesto_id = p.id
WHERE p.deleted_at IS NULL AND p.activo = 1
GROUP BY p.empresa_id, p.anio;

-- =========================================================
-- FASE 3 - WORKFLOW Y REGLAS
-- =========================================================
CREATE TABLE workflows (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    modulo VARCHAR(80),
    entidad VARCHAR(100),
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_workflows UNIQUE (empresa_id, codigo)
);

CREATE TABLE workflow_pasos (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES workflows(id) ON DELETE CASCADE,
    orden_paso INTEGER NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    rol_id BIGINT REFERENCES roles(id),
    requiere_aprobacion SMALLINT NOT NULL DEFAULT 1,
    es_final SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE workflow_condiciones (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES workflows(id) ON DELETE CASCADE,
    paso_id BIGINT REFERENCES workflow_pasos(id),
    campo VARCHAR(100) NOT NULL,
    operador VARCHAR(30) NOT NULL,
    valor_esperado VARCHAR(200),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE workflow_asignaciones (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES workflows(id) ON DELETE CASCADE,
    paso_id BIGINT REFERENCES workflow_pasos(id),
    usuario_id BIGINT REFERENCES usuarios(id),
    rol_id BIGINT REFERENCES roles(id),
    es_responsable SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE aprobaciones_documento (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    workflow_id BIGINT REFERENCES workflows(id),
    paso_id BIGINT REFERENCES workflow_pasos(id),
    entidad VARCHAR(100) NOT NULL,
    entidad_id BIGINT NOT NULL,
    usuario_aprueba_id BIGINT REFERENCES usuarios(id),
    estado_aprobacion VARCHAR(30) NOT NULL,
    observacion TEXT,
    fecha_aprobacion TIMESTAMP,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE historial_estados_documento (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    entidad VARCHAR(100) NOT NULL,
    entidad_id BIGINT NOT NULL,
    estado_anterior_id BIGINT REFERENCES lista_items(id),
    estado_nuevo_id BIGINT REFERENCES lista_items(id),
    usuario_id BIGINT REFERENCES usuarios(id),
    comentario TEXT,
    fecha_cambio TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE tareas_pendientes (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    usuario_id BIGINT REFERENCES usuarios(id),
    rol_id BIGINT REFERENCES roles(id),
    entidad VARCHAR(100),
    entidad_id BIGINT,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT,
    fecha_limite TIMESTAMP,
    prioridad VARCHAR(20),
    completada SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE reglas_negocio (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    modulo VARCHAR(80),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    condicion JSONB,
    accion JSONB,
    prioridad INTEGER DEFAULT 0,
    activa_regla SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_reglas_negocio UNIQUE (empresa_id, codigo)
);

CREATE TABLE eventos_sistema (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    modulo VARCHAR(80),
    entidad VARCHAR(100),
    entidad_id BIGINT,
    tipo_evento VARCHAR(80) NOT NULL,
    payload JSONB,
    procesado SMALLINT NOT NULL DEFAULT 0,
    fecha_evento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- =========================================================
-- FASE 4 - GESTION DOCUMENTAL
-- =========================================================
CREATE TABLE documentos_tipo (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(40) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    requiere_vigencia SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_documentos_tipo UNIQUE (empresa_id, codigo)
);

CREATE TABLE expedientes (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    tipo_expediente VARCHAR(50) NOT NULL,
    entidad VARCHAR(100) NOT NULL,
    entidad_id BIGINT NOT NULL,
    codigo VARCHAR(50),
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE documentos_entidad (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    expediente_id BIGINT REFERENCES expedientes(id),
    documento_tipo_id BIGINT REFERENCES documentos_tipo(id),
    archivo_id BIGINT NOT NULL REFERENCES archivos(id),
    entidad VARCHAR(100),
    entidad_id BIGINT,
    fecha_documento DATE,
    fecha_vencimiento DATE,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE expediente_documentos (
    id BIGSERIAL PRIMARY KEY,
    expediente_id BIGINT NOT NULL REFERENCES expedientes(id) ON DELETE CASCADE,
    documento_entidad_id BIGINT NOT NULL REFERENCES documentos_entidad(id) ON DELETE CASCADE,
    orden_visual INTEGER DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE versiones_documento (
    id BIGSERIAL PRIMARY KEY,
    documento_entidad_id BIGINT NOT NULL REFERENCES documentos_entidad(id) ON DELETE CASCADE,
    version_numero INTEGER NOT NULL,
    archivo_id BIGINT NOT NULL REFERENCES archivos(id),
    comentario_version TEXT,
    es_actual SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_versiones_documento UNIQUE (documento_entidad_id, version_numero)
);

CREATE TABLE firmas_documentales (
    id BIGSERIAL PRIMARY KEY,
    documento_entidad_id BIGINT NOT NULL REFERENCES documentos_entidad(id) ON DELETE CASCADE,
    usuario_id BIGINT REFERENCES usuarios(id),
    tercero_id BIGINT REFERENCES terceros(id),
    fecha_firma TIMESTAMP,
    tipo_firma VARCHAR(30),
    hash_firma VARCHAR(128),
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- =========================================================
-- FASE 5 - ANALITICA Y CONTROL DE GESTION
-- =========================================================
CREATE TABLE indicadores (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    modulo VARCHAR(80),
    definicion TEXT,
    formula TEXT,
    frecuencia VARCHAR(30),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_indicadores UNIQUE (empresa_id, codigo)
);

CREATE TABLE metas_indicador (
    id BIGSERIAL PRIMARY KEY,
    indicador_id BIGINT NOT NULL REFERENCES indicadores(id) ON DELETE CASCADE,
    anio INTEGER NOT NULL,
    mes SMALLINT,
    valor_meta NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE alertas_indicador (
    id BIGSERIAL PRIMARY KEY,
    indicador_id BIGINT NOT NULL REFERENCES indicadores(id) ON DELETE CASCADE,
    condicion VARCHAR(30) NOT NULL,
    valor_umbral NUMERIC(18,6) NOT NULL DEFAULT 0,
    severidad VARCHAR(20),
    mensaje VARCHAR(250),
    activa_alerta SMALLINT NOT NULL DEFAULT 1,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE snapshots_kpi (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    indicador_id BIGINT REFERENCES indicadores(id),
    fecha_corte TIMESTAMP NOT NULL,
    dimension VARCHAR(100),
    dimension_valor VARCHAR(150),
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    metadata JSONB,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE tableros (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT REFERENCES empresas(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    publico SMALLINT NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_tableros UNIQUE (empresa_id, codigo)
);

CREATE TABLE tablero_widgets (
    id BIGSERIAL PRIMARY KEY,
    tablero_id BIGINT NOT NULL REFERENCES tableros(id) ON DELETE CASCADE,
    indicador_id BIGINT REFERENCES indicadores(id),
    tipo_widget VARCHAR(40) NOT NULL,
    titulo VARCHAR(150),
    posicion_x INTEGER DEFAULT 0,
    posicion_y INTEGER DEFAULT 0,
    ancho INTEGER DEFAULT 4,
    alto INTEGER DEFAULT 3,
    configuracion JSONB,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- =========================================================
-- FASE 6 - PROYECTOS Y PLANEACION AVANZADA
-- =========================================================
CREATE TABLE proyectos (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    sede_id BIGINT REFERENCES sedes(id),
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    cliente_id BIGINT REFERENCES terceros(id),
    responsable_id BIGINT REFERENCES usuarios(id),
    fecha_inicio DATE,
    fecha_fin DATE,
    estado_proyecto_id BIGINT REFERENCES lista_items(id),
    presupuesto_total NUMERIC(18,6) DEFAULT 0,
    costo_total NUMERIC(18,6) DEFAULT 0,
    descripcion TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_proyectos UNIQUE (empresa_id, codigo)
);

CREATE TABLE proyecto_presupuesto (
    id BIGSERIAL PRIMARY KEY,
    proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    centro_costo_id BIGINT REFERENCES centros_costo(id),
    plan_cuenta_id BIGINT REFERENCES plan_cuentas(id),
    valor_presupuestado NUMERIC(18,6) NOT NULL DEFAULT 0,
    valor_ejecutado NUMERIC(18,6) NOT NULL DEFAULT 0,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE proyecto_ejecucion (
    id BIGSERIAL PRIMARY KEY,
    proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    fecha_movimiento DATE NOT NULL,
    tipo_movimiento VARCHAR(40),
    entidad_origen VARCHAR(100),
    entidad_origen_id BIGINT,
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    observaciones TEXT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE ordenes_trabajo (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL REFERENCES empresas(id),
    proyecto_id BIGINT REFERENCES proyectos(id),
    sede_id BIGINT REFERENCES sedes(id),
    codigo VARCHAR(50) NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT,
    responsable_id BIGINT REFERENCES usuarios(id),
    fecha_programada DATE,
    fecha_cierre DATE,
    estado_orden_id BIGINT REFERENCES lista_items(id),
    prioridad VARCHAR(20),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uq_ordenes_trabajo UNIQUE (empresa_id, codigo)
);

CREATE TABLE costos_proyecto (
    id BIGSERIAL PRIMARY KEY,
    proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    fecha_costo DATE NOT NULL,
    tipo_costo VARCHAR(40),
    descripcion TEXT,
    tercero_id BIGINT REFERENCES terceros(id),
    valor NUMERIC(18,6) NOT NULL DEFAULT 0,
    entidad_origen VARCHAR(100),
    entidad_origen_id BIGINT,
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE cronogramas (
    id BIGSERIAL PRIMARY KEY,
    proyecto_id BIGINT NOT NULL REFERENCES proyectos(id) ON DELETE CASCADE,
    actividad VARCHAR(200) NOT NULL,
    fecha_inicio DATE,
    fecha_fin DATE,
    porcentaje_avance NUMERIC(5,2) DEFAULT 0,
    responsable_id BIGINT REFERENCES usuarios(id),
    estado_actividad_id BIGINT REFERENCES lista_items(id),
    activo SMALLINT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

-- =========================================================
-- INDICES CLAVE
-- =========================================================
CREATE INDEX idx_departamentos_pais_id ON departamentos(pais_id);
CREATE INDEX idx_ciudades_departamento_id ON ciudades(departamento_id);
CREATE INDEX idx_sedes_empresa_id ON sedes(empresa_id);
CREATE INDEX idx_usuarios_empresa_id ON usuarios(empresa_id);
CREATE INDEX idx_terceros_empresa_documento ON terceros(empresa_id, numero_documento);
CREATE INDEX idx_productos_empresa_codigo ON productos(empresa_id, codigo);
CREATE INDEX idx_inventario_empresa_producto ON inventario_sede(empresa_id, producto_id);
CREATE INDEX idx_mov_inv_empresa_fecha ON movimientos_inventario(empresa_id, fecha_movimiento);
CREATE INDEX idx_facturas_empresa_fecha ON facturas(empresa_id, fecha_documento);
CREATE INDEX idx_cxc_empresa_vencimiento ON cuentas_cobrar(empresa_id, fecha_vencimiento);
CREATE INDEX idx_cxp_empresa_vencimiento ON cuentas_pagar(empresa_id, fecha_vencimiento);
CREATE INDEX idx_comprobantes_empresa_fecha ON comprobantes(empresa_id, fecha_documento);
CREATE INDEX idx_presupuestos_empresa_anio ON presupuestos(empresa_id, anio);
CREATE INDEX idx_empleados_empresa_codigo ON empleados(empresa_id, codigo_empleado);
CREATE INDEX idx_nominas_periodo_empleado ON nominas(periodo_nomina_id, empleado_id);
CREATE INDEX idx_auditoria_empresa_fecha ON auditoria_log(empresa_id, created_at);
CREATE INDEX idx_aprobaciones_entidad ON aprobaciones_documento(empresa_id, entidad, entidad_id);
CREATE INDEX idx_documentos_entidad ON documentos_entidad(empresa_id, entidad, entidad_id);
CREATE INDEX idx_snapshots_kpi ON snapshots_kpi(empresa_id, fecha_corte);

-- =========================================================
-- RLS (DESACTIVADO POR DEFECTO)
-- Habilitar en despliegues SaaS maduros
-- =========================================================
-- ALTER TABLE terceros ENABLE ROW LEVEL SECURITY;
-- CREATE POLICY terceros_empresa_policy ON terceros
-- USING (empresa_id = current_setting('app.empresa_id')::BIGINT);

-- =========================================================
-- TRIGGERS updated_at
-- =========================================================
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN
        SELECT table_name
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND column_name = 'updated_at'
    LOOP
        EXECUTE format('
            DROP TRIGGER IF EXISTS trg_%I_updated_at ON %I;
            CREATE TRIGGER trg_%I_updated_at
            BEFORE UPDATE ON %I
            FOR EACH ROW EXECUTE FUNCTION set_updated_at();',
            r.table_name, r.table_name, r.table_name, r.table_name
        );
    END LOOP;
END $$;

COMMIT;

-- =========================================================
-- RECOMENDACIONES DE EVOLUCION
-- =========================================================
-- 1) Particionar auditoria_log y movimientos_inventario por fecha.
-- 2) Evaluar particiones en comprobante_detalle, factura_detalle y nomina_detalle.
-- 3) Materializar reglas tributarias DIAN por documento.
-- 4) Integrar motor de eventos con colas y workers.
-- 5) Implementar RLS por empresa_id y logging de seguridad reforzado.
