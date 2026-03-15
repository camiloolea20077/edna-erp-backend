# ERP Colombia Premium - Historias de Usuario Completas

## FASE 1 - NÚCLEO OPERATIVO

---

### HU-F1-CORE-001: Crear Empresas y Sedes

**Rol:** Administrador del sistema

**Historia de Usuario:**
> Como administrador, quiero crear empresas y sedes para separar la operación por tenant y ubicación.

**Criterios de Aceptación:**
- La empresa puede registrarse con datos legales y las sedes quedan asociadas a ella con estado activo
- Una empresa puede tener múltiples sedes
- Solo una sede por empresa puede marcarse como principal
- Los datos de empresa incluyen: nombre, razón social, NIT, teléfono, email, dirección, ubicación geográfica

**Campos/Tablas Relacionadas:**

*Tabla: empresas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK autoincremental |
| nombre | VARCHAR(200) | Sí | Nombre comercial |
| razon_social | VARCHAR(250) | Sí | Razón social legal |
| nit | VARCHAR(50) | Sí | NIT único |
| telefono | VARCHAR(50) | No | Teléfono principal |
| email | VARCHAR(150) | No | Email principal |
| direccion | VARCHAR(255) | No | Dirección principal |
| pais_id | BIGINT | No | FK paises |
| departamento_id | BIGINT | No | FK departamentos |
| ciudad_id | BIGINT | No | FK ciudades |
| codigo_postal | VARCHAR(20) | No | Código postal |
| logo_url | TEXT | No | URL del logo |
| sitio_web | VARCHAR(200) | No | Sitio web |
| activo | SMALLINT | Sí | 1=activo, 0=inactivo |

*Tabla: sedes*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | No | Código único por empresa |
| nombre | VARCHAR(150) | Sí | Nombre de la sede |
| telefono | VARCHAR(50) | No | Teléfono sede |
| email | VARCHAR(150) | No | Email sede |
| direccion | VARCHAR(255) | No | Dirección sede |
| pais_id | BIGINT | No | FK paises |
| departamento_id | BIGINT | No | FK departamentos |
| ciudad_id | BIGINT | No | FK ciudades |
| es_principal | SMALLINT | Sí | 1=principal |
| activo | SMALLINT | Sí | 1=activo |

**Lógica de Negocio:**
- El NIT de empresa debe ser único a nivel global
- El código de sede debe ser único dentro de la empresa
- Solo una sede puede ser principal por empresa
- Al crear una empresa se crea automáticamente una sede principal
- Los campos de auditoría (created_at, updated_at, created_by, updated_by) se gestionan automáticamente
- Soft delete: los registros no se eliminan físicamente, se marca deleted_at

---

### HU-F1-CORE-002: Gestión de Usuarios y Roles

**Rol:** Administrador del sistema

**Historia de Usuario:**
> Como administrador, quiero crear usuarios y asignarles roles para controlar el acceso por responsabilidad.

**Criterios de Aceptación:**
- El usuario queda vinculado a una empresa y opcionalmente a una sede
- Los permisos se heredan por rol
- Un usuario puede tener múltiples roles
- Un rol puede tener múltiples permisos

**Campos/Tablas Relacionadas:**

*Tabla: usuarios*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| username | VARCHAR(100) | Sí | Nombre de usuario único por empresa |
| email | VARCHAR(150) | Sí | Email único global |
| password_hash | TEXT | Sí | Hash de contraseña |
| nombres | VARCHAR(150) | Sí | Nombres completos |
| apellidos | VARCHAR(150) | No | Apellidos |
| telefono | VARCHAR(50) | No | Teléfono |
| estado_acceso | SMALLINT | Sí | 1=activo, 0=bloqueado |
| ultimo_acceso_at | TIMESTAMP | No | Último acceso |
| requiere_2fa | SMALLINT | Sí | Requiere autenticación de dos factores |
| activo | SMALLINT | Sí | Estado general |
| tercero_id | BIGINT | No | FK terceros (si es empleado) |

*Tabla: roles*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas (null = rol sistema) |
| nombre | VARCHAR(120) | Sí | Nombre del rol |
| descripcion | TEXT | No | Descripción |
| es_sistema | SMALLINT | Sí | 1=rol de sistema |
| activo | SMALLINT | Sí | Estado |

*Tabla: usuario_roles*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| usuario_id | BIGINT | Sí | FK usuarios |
| rol_id | BIGINT | Sí | FK roles |
| activo | SMALLINT | Sí | Estado |

*Tabla: permisos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| modulo_id | BIGINT | No | FK modulos |
| codigo | VARCHAR(100) | Sí | Código único |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: rol_permisos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| rol_id | BIGINT | Sí | FK roles |
| permiso_id | BIGINT | FK permisos |
| activo | SMALLINT | Sí | Estado |

*Tabla: modulos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| codigo | VARCHAR(50) | Sí | Código único |
| nombre | VARCHAR(100) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| orden_visual | INTEGER | No | Orden en menú |
| ruta | VARCHAR(200) | No | Ruta del módulo |
| icono | VARCHAR(100) | No | Icono |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- El username debe ser único por empresa
- El email debe ser único globalmente
- Los roles de sistema (es_sistema=1) no pueden eliminarse
- Un usuario puede tener roles de empresa y de sistema
- La herencia de permisos es: usuario -> roles -> permisos
- Password debe cumplir política de seguridad (mínimo 8 caracteres)
- Registro de último acceso actualizado en cada login
- Soporte para autenticación 2FA opcional por usuario

---

### HU-F1-CORE-003: Configuración por Empresa

**Rol:** Administrador funcional

**Historia de Usuario:**
> Como administrador funcional, quiero parametrizar valores por empresa para adaptar el ERP a cada cliente.

**Criterios de Aceptación:**
- Las claves de configuración quedan guardadas por empresa
- Pueden consultarse en los módulos operativos
- Existen parámetros globales y por empresa

**Campos/Tablas Relacionadas:**

*Tabla: configuracion_empresa*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| clave | VARCHAR(120) | Sí | Clave única por empresa |
| valor | TEXT | No | Valor de configuración |
| tipo_dato | VARCHAR(30) | Sí | string, number, boolean, json |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: parametros_sistema*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| clave | VARCHAR(120) | Sí | Clave única global |
| valor | TEXT | No | Valor |
| tipo_dato | VARCHAR(30) | Sí | Tipo de dato |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Las claves de configuración son únicas por empresa
- Parámetros del sistema son globales (una sola instancia)
- Tipos de datos permitidos: string, number, boolean, json
- La configuración de empresa tiene prioridad sobre parámetros del sistema

---

### HU-F1-CORE-004: Bitácora de Auditoría

**Rol:** Auditor interno

**Historia de Usuario:**
> Como auditor, quiero consultar la bitácora de acciones para revisar quién hizo cambios en el sistema.

**Criterios de Aceptación:**
- Cada evento registra usuario, tabla, acción, fecha
- Incluye valores anteriores y nuevos cuando aplique
- No puede modificarse la bitácora

**Campos/Tablas Relacionadas:**

*Tabla: auditoria_log*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas |
| usuario_id | BIGINT | No | FK usuarios |
| modulo_id | BIGINT | No | FK modulos |
| tabla_afectada | VARCHAR(120) | No | Nombre de tabla |
| registro_id | BIGINT | No | ID del registro |
| accion | VARCHAR(30) | Sí | INSERT, UPDATE, DELETE |
| valores_anteriores | JSONB | No | Valores previos |
| valores_nuevos | JSONB | No | Valores nuevos |
| ip_origen | VARCHAR(50) | No | IP del cliente |
| user_agent | TEXT | No | Navegador/cliente |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Auditoría automática en todas las operaciones CRUD
- Se registra IP y user agent del cliente
- Los JSONB permiten almacenar estructuras variables
- La bitácora es de solo lectura (no hay update/delete)
- Filtrable por empresa, usuario, módulo, tabla, fecha

---

### HU-F1-TER-001: Listas Parametrizables

**Rol:** Analista maestro

**Historia de Usuario:**
> Como analista, quiero administrar listas parametrizables para no depender de catálogos fijos en código.

**Criterios de Aceptación:**
- Las listas e ítems pueden activarse, ordenarse
- Se usan como referencia en otros procesos
- Las listas pueden ser globales o por empresa

**Campos/Tablas Relacionadas:**

*Tabla: listas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas (null = global) |
| codigo | VARCHAR(80) | Sí | Código único por empresa |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| es_global | SMALLINT | Sí | 1=global, 0=empresa |
| activo | SMALLINT | Sí | Estado |

*Tabla: lista_items*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| lista_id | BIGINT | Sí | FK listas |
| codigo | VARCHAR(80) | Sí | Código único por lista |
| nombre | VARCHAR(150) | Sí | Nombre |
| valor | VARCHAR(200) | No | Valor adicional |
| orden_visual | INTEGER | No | Orden de visualización |
| metadata | JSONB | No | Metadatos adicionales |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Las listas globales son compartidas por todas las empresas
- Las listas de empresa son privadas
- Código de lista único por empresa (o global)
- Código de ítem único por lista
- Orden visual para presentar en combos y listas

---

### HU-F1-TER-002: Terceros Universales

**Rol:** Auxiliar administrativo

**Historia de Usuario:**
> Como usuario, quiero registrar terceros universales para reutilizarlos como cliente, proveedor, empleado o socio.

**Criterios de Aceptación:**
- El tercero guarda tipo, identificación, datos de contacto y ubicación
- Sin duplicidad por empresa
- Un tercero puede ser cliente, proveedor, empleado simultáneamente

**Campos/Tablas Relacionadas:**

*Tabla: terceros*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| tipo_tercero_id | BIGINT | No | FK lista_items (Cliente/Proveedor/Empleado) |
| tipo_documento_id | BIGINT | No | FK lista_items (CC, NIT, etc) |
| numero_documento | VARCHAR(60) | Sí | Número de identificación |
| digito_verificacion | VARCHAR(5) | No | Dígito de verificación (NIT) |
| nombre | VARCHAR(120) | No | Nombre (persona natural) |
| apellido | VARCHAR(120) | No | Apellidos |
| razon_social | VARCHAR(250) | No | Razón social (jurídica) |
| telefono | VARCHAR(50) | No | Teléfono fijo |
| celular | VARCHAR(50) | No | Celular |
| email | VARCHAR(150) | No | Email |
| direccion | VARCHAR(255) | No | Dirección |
| pais_id | BIGINT | No | FK paises |
| departamento_id | BIGINT | No | FK departamentos |
| ciudad_id | BIGINT | No | FK ciudades |
| fecha_nacimiento | DATE | No | Fecha nacimiento |
| contacto_principal | VARCHAR(150) | No | Nombre contacto |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: terceros_contactos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| tercero_id | BIGINT | Sí | FK terceros |
| nombre | VARCHAR(150) | Sí | Nombre contacto |
| cargo | VARCHAR(100) | No | Cargo |
| telefono | VARCHAR(50) | No | Teléfono |
| celular | VARCHAR(50) | No | Celular |
| email | VARCHAR(150) | No | Email |
| es_principal | SMALLINT | Sí | 1=principal |
| activo | SMALLINT | Sí | Estado |

*Tabla: terceros_bancos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| tercero_id | BIGINT | Sí | FK terceros |
| banco_id | BIGINT | Sí | FK bancos |
| tipo_cuenta_id | BIGINT | No | FK lista_items (Ahorros/Corriente) |
| numero_cuenta | VARCHAR(80) | Sí | Número de cuenta |
| titular | VARCHAR(200) | No | Nombre titular |
| es_principal | SMALLINT | Sí | 1=principal |
| activo | SMALLINT | Sí | Estado |

*Tabla: bancos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| codigo | VARCHAR(30) | Sí | Código único |
| nombre | VARCHAR(150) | Sí | Nombre banco |
| pais_id | BIGINT | No | FK paises |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Número de documento único por empresa
- Cálculo automático de dígito de verificación para NIT
- Datos diferentes para persona natural vs jurídica
- Múltiples contactos por tercero
- Múltiples cuentas bancarias por tercero
- Una cuenta principal por tercero

---

### HU-F1-INV-001: Gestión de Productos y Categorías

**Rol:** Jefe de inventario

**Historia de Usuario:**
> Como jefe de inventario, quiero crear productos y categorías para organizar el catálogo y controlar existencias.

**Criterios de Aceptación:**
- Cada producto queda asociado a unidad principal, categoría, tipo
- Indicadores de control: maneja inventario, lotes, series
- Código único por empresa

**Campos/Tablas Relacionadas:**

*Tabla: categorias*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| categoria_padre_id | BIGINT | No | FK categorias (jerarquía) |
| codigo | VARCHAR(50) | No | Código único |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: unidades_medida*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas (null = global) |
| codigo | VARCHAR(20) | Sí | Código |
| nombre | VARCHAR(80) | Sí | Nombre |
| abreviatura | VARCHAR(20) | No | Abreviatura |
| activo | SMALLINT | Sí | Estado |

*Tabla: productos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| categoria_id | BIGINT | No | FK categorias |
| unidad_medida_id | BIGINT | No | FK unidades_medida |
| codigo | VARCHAR(80) | Sí | Código interno |
| codigo_barras | VARCHAR(100) | No | Código de barras |
| nombre | VARCHAR(200) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| tipo_producto_id | BIGINT | No | FK lista_items (Producto/Servicio) |
| maneja_inventario | SMALLINT | Sí | Controla stock |
| maneja_lotes | SMALLINT | Sí | Controla lotes |
| maneja_series | SMALLINT | Sí | Controla series |
| costo_promedio | NUMERIC(18,6) | Sí | Costo promedio |
| precio_venta | NUMERIC(18,6) | Sí | Precio venta |
| impuesto_id | BIGINT | No | FK lista_items |
| stock_minimo | NUMERIC(18,4) | No | Stock mínimo |
| stock_maximo | NUMERIC(18,4) | No | Stock máximo |
| peso | NUMERIC(18,4) | No | Peso |
| volumen | NUMERIC(18,4) | No | Volumen |
| activo | SMALLINT | Sí | Estado |

*Tabla: producto_unidades*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| producto_id | BIGINT | Sí | FK productos |
| unidad_medida_id | BIGINT | Sí | FK unidades_medida |
| es_principal | SMALLINT | Sí | 1=unidad principal |
| factor_conversion | NUMERIC(18,6) | Sí | Factor vs principal |
| codigo_barras | VARCHAR(100) | No | Código barras |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Código de producto único por empresa
- Soporte para categorías jerárquicas (subcategorías)
- Múltiples unidades de medida por producto
- Una unidad principal con conversores
- Cálculo automático de costo promedio
- Control de stock mínimo y máximo

---

### HU-F1-INV-002: Control de Inventario por Sede y Bodega

**Rol:** Bodeguero

**Historia de Usuario:**
> Como bodeguero, quiero visualizar existencias por sede y bodega para saber el stock disponible real.

**Criterios de Aceptación:**
- El inventario muestra stock actual, reservado y disponible
- Por producto y ubicación (sede/bodega)
- Cálculo automático: disponible = actual - reservado

**Campos/Tablas Relacionadas:**

*Tabla: bodegas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | Sí | FK sedes |
| codigo | VARCHAR(50) | No | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| es_principal | SMALLINT | Sí | 1=principal |
| activo | SMALLINT | Sí | Estado |

*Tabla: inventario_sede*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | Sí | FK sedes |
| bodega_id | BIGINT | No | FK bodegas |
| producto_id | BIGINT | Sí | FK productos |
| stock_actual | NUMERIC(18,4) | Sí | Stock físico |
| stock_reservado | NUMERIC(18,4) | Sí | Stock reservado |
| stock_disponible | NUMERIC(18,4) | Sí | Stock disponible (calculado) |
| costo_promedio | NUMERIC(18,6) | Sí | Costo promedio |
| ultima_entrada_at | TIMESTAMP | No | Última entrada |
| ultima_salida_at | TIMESTAMP | No | Última salida |
| activo | SMALLINT | Sí | Estado |

*Tabla: movimientos_inventario*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| bodega_id | BIGINT | No | FK bodegas |
| producto_id | BIGINT | Sí | FK productos |
| tercero_id | BIGINT | No | FK terceros |
| tipo_movimiento_id | BIGINT | No | FK lista_items |
| fecha_movimiento | TIMESTAMP | Sí | Fecha |
| documento_origen | VARCHAR(80) | No | Doc origen |
| modulo_origen | VARCHAR(50) | No | Módulo origen |
| referencia | VARCHAR(150) | No | Referencia |
| cantidad | NUMERIC(18,4) | Sí | Cantidad |
| costo_unitario | NUMERIC(18,6) | Sí | Costo unitario |
| costo_total | NUMERIC(18,6) | Sí | Costo total |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Una bodega por sede es principal por defecto
- Stock disponible = stock actual - stock reservado
- Actualización automática en cada movimiento
- Trazabilidad completa de entradas y salidas
- Una bodega puede estar vacía (sin registros)

---

### HU-F1-INV-003: Órdenes de Compra

**Rol:** Comprador

**Historia de Usuario:**
> Como comprador, quiero registrar órdenes de compra para formalizar solicitudes a proveedores.

**Criterios de Aceptación:**
- La orden guarda proveedor, fechas, estado
- Detalle de productos con cantidades y valores
- Control de cantidad recibida vs ordenada

**Campos/Tablas Relacionadas:**

*Tabla: ordenes_compra*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (proveedor) |
| comprador_id | BIGINT | No | FK usuarios |
| numero_documento | VARCHAR(80) | Sí | Número único |
| fecha_documento | DATE | Sí | Fecha orden |
| fecha_entrega | DATE | No | Fecha entrega esperada |
| estado_documento_id | BIGINT | No | FK lista_items |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| descuento_total | NUMERIC(18,6) | Sí | Descuento total |
| impuesto_total | NUMERIC(18,6) | Sí | Impuesto total |
| total | NUMERIC(18,6) | Sí | Total |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: orden_compra_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| orden_compra_id | BIGINT | Sí | FK ordenes_compra |
| producto_id | BIGINT | No | FK productos |
| descripcion | TEXT | No | Descripción |
| cantidad | NUMERIC(18,4) | Sí | Cantidad ordenada |
| cantidad_recibida | NUMERIC(18,4) | Sí | Cantidad recibida |
| precio_unitario | NUMERIC(18,6) | Sí | Precio |
| descuento_porcentaje | NUMERIC(8,4) | No | Descuento % |
| impuesto_id | BIGINT | No | FK lista_items |
| impuesto_porcentaje | NUMERIC(8,4) | No | % Impuesto |
| subtotal | NUMERIC(18,6) | Sí | Subtotal línea |
| total | NUMERIC(18,6) | Sí | Total línea |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Número de orden único por empresa
- Seguimiento de recepción parcial
- Cálculo automático: subtotal, descuentos, impuestos, total
- Estado documento: Borrador, Pendiente, Aprobado, Recepc. Parcial, Completado, Anulado

---

### HU-F1-INV-004: Facturas de Proveedor

**Rol:** Auxiliar de compras

**Historia de Usuario:**
> Como auxiliar, quiero registrar la factura del proveedor para recibir la compra y actualizar inventario y cuentas por pagar.

**Criterios de Aceptación:**
- La factura proveedor se asocia a la orden
- Genera saldo pendiente
- Genera movimientos de inventario
- Genera cuenta por pagar

**Campos/Tablas Relacionadas:**

*Tabla: facturas_proveedor*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (proveedor) |
| orden_compra_id | BIGINT | No | FK ordenes_compra |
| numero_documento | VARCHAR(80) | Sí | Número único |
| numero_factura_ext | VARCHAR(80) | No | Número factura proveedor |
| fecha_documento | DATE | Sí | Fecha factura |
| fecha_vencimiento | DATE | No | Fecha pago |
| estado_documento_id | BIGINT | No | FK lista_items |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| descuento_total | NUMERIC(18,6) | Sí | Descuento |
| impuesto_total | NUMERIC(18,6) | Sí | Impuestos |
| retencion_total | NUMERIC(18,6) | Sí | Retenciones |
| total | NUMERIC(18,6) | Sí | Total |
| saldo_pendiente | NUMERIC(18,6) | Sí | Saldo por pagar |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: factura_proveedor_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| factura_proveedor_id | BIGINT | Sí | FK facturas_proveedor |
| producto_id | BIGINT | No | FK productos |
| descripcion | TEXT | No | Descripción |
| cantidad | NUMERIC(18,4) | Sí | Cantidad |
| precio_unitario | NUMERIC(18,6) | Sí | Precio |
| descuento_porcentaje | NUMERIC(8,4) | No | Descuento % |
| impuesto_id | BIGINT | No | FK lista_items |
| impuesto_porcentaje | NUMERIC(8,4) | No | % Impuesto |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| total | NUMERIC(18,6) | Sí | Total |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Factura puede vincularse a orden de compra (opcional)
- Actualización automática de inventario al registrar
- Generación automática de cuenta por pagar
- Control de saldo pendiente
- Estados: Pendiente, Parcialmente pagada, Pagada, Anulada

---

### HU-F1-INV-005: Traslado de Inventario

**Rol:** Jefe de bodega

**Historia de Usuario:**
> Como jefe de bodega, quiero trasladar inventario entre bodegas o sedes para mantener disponibilidad operativa.

**Criterios de Aceptación:**
- El traslado genera documento
- Detalle de productos
- Movimientos de salida y entrada
- Trazabilidad completa

**Campos/Tablas Relacionadas:**

*Tabla: traslado_inventario*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_origen_id | BIGINT | Sí | FK sedes origen |
| bodega_origen_id | BIGINT | No | FK bodegas origen |
| sede_destino_id | BIGINT | Sí | FK sedes destino |
| bodega_destino_id | BIGINT | No | FK bodegas destino |
| numero_documento | VARCHAR(80) | Sí | Número único |
| fecha_documento | DATE | Sí | Fecha |
| fecha_aplicacion | TIMESTAMP | No | Fecha aplicación |
| estado_documento_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: traslado_inventario_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| traslado_id | BIGINT | Sí | FK traslado_inventario |
| producto_id | BIGINT | Sí | FK productos |
| cantidad | NUMERIC(18,4) | Sí | Cantidad |
| costo_unitario | NUMERIC(18,6) | Sí | Costo unitario |
| costo_total | NUMERIC(18,6) | Sí | Costo total |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Traslado entre sedes diferentes o misma sede
- Estados: Borrador, Pendiente, Aplicado, Anulado
- Aplicación genera dos movimientos: salida y entrada
- Actualización de inventario en ambas ubicaciones

---

### HU-F1-VTA-001: Conversión de Cotización a Pedido

**Rol:** Asesor comercial

**Historia de Usuario:**
> Como asesor, quiero convertir una cotización en pedido para dar continuidad al cierre de ventas.

**Criterios de Aceptación:**
- El pedido hereda cliente, detalle, valores
- Desde la cotización
- Actualización de estado en cotización

**Campos/Tablas Relacionadas:**

*Tabla: cotizaciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (cliente) |
| vendedor_id | BIGINT | No | FK usuarios |
| numero_documento | VARCHAR(80) | Sí | Número único |
| fecha_documento | DATE | Sí | Fecha |
| fecha_vencimiento | DATE | No | Fecha vencimiento |
| estado_documento_id | BIGINT | No | FK lista_items |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| descuento_total | NUMERIC(18,6) | Sí | Descuento |
| impuesto_total | NUMERIC(18,6) | Sí | Impuestos |
| total | NUMERIC(18,6) | Sí | Total |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: cotizacion_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| cotizacion_id | BIGINT | Sí | FK cotizaciones |
| producto_id | BIGINT | No | FK productos |
| descripcion | TEXT | No | Descripción |
| cantidad | NUMERIC(18,4) | Sí | Cantidad |
| precio_unitario | NUMERIC(18,6) | Sí | Precio |
| descuento_porcentaje | NUMERIC(8,4) | No | Descuento % |
| impuesto_id | BIGINT | No | FK lista_items |
| impuesto_porcentaje | NUMERIC(8,4) | No | % Impuesto |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| total | NUMERIC(18,6) | Sí | Total |
| activo | SMALLINT | Sí | Estado |

*Tabla: pedidos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (cliente) |
| cotizacion_id | BIGINT | No | FK cotizaciones |
| vendedor_id | BIGINT | No | FK usuarios |
| numero_documento | VARCHAR(80) | Sí | Número único |
| fecha_documento | DATE | Sí | Fecha |
| fecha_entrega | DATE | No | Fecha entrega |
| estado_documento_id | BIGINT | No | FK lista_items |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| descuento_total | NUMERIC(18,6) | Sí | Descuento |
| impuesto_total | NUMERIC(18,6) | Sí | Impuestos |
| total | NUMERIC(18,6) | Sí | Total |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: pedido_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| pedido_id | BIGINT | Sí | FK pedidos |
| producto_id | BIGINT | No | FK productos |
| descripcion | TEXT | No | Descripción |
| cantidad | NUMERIC(18,4) | Sí | Cantidad |
| cantidad_despachada | NUMERIC(18,4) | Sí | Cantidad despachada |
| precio_unitario | NUMERIC(18,6) | Sí | Precio |
| descuento_porcentaje | NUMERIC(8,4) | No | Descuento % |
| impuesto_id | BIGINT | No | FK lista_items |
| impuesto_porcentaje | NUMERIC(8,4) | No | % Impuesto |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| total | NUMERIC(18,6) | Sí | Total |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Conversión copia datos de cotización a pedido
- Seguimiento de cantidad despachada vs pedida
- Estados cotización: Borrador, Enviada, Aprobada, Rechazada, Convertida
- Estados pedido: Borrador, Pendiente, Parcial, Completo, Anulado

---

### HU-F1-VTA-002: Facturación de Venta

**Rol:** Facturador

**Historia de Usuario:**
> Como facturador, quiero emitir facturas de venta para formalizar el ingreso y generar cartera.

**Criterios de Aceptación:**
- La factura queda ligada al cliente, pedido y detalle
- Con saldo pendiente y estado documental
- Generación automática de cuenta por cobrar

**Campos/Tablas Relacionadas:**

*Tabla: facturas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (cliente) |
| pedido_id | BIGINT | No | FK pedidos |
| vendedor_id | BIGINT | No | FK usuarios |
| numero_documento | VARCHAR(80) | Sí | Número único |
| prefijo | VARCHAR(20) | No | Prefijo facturación |
| fecha_documento | DATE | Sí | Fecha factura |
| fecha_vencimiento | DATE | No | Fecha vencimiento |
| estado_documento | BIGINT | No | FK lista_items |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| descuento_total | NUMERIC(18,6) | Sí | Descuento |
| impuesto_total | NUMERIC(18,6) | Sí | Impuestos |
| retencion_total | NUMERIC(18,6) | Sí | Retenciones |
| total | NUMERIC(18,6) | Sí | Total |
| saldo_pendiente | NUMERIC(18,6) | Sí | Saldo por cobrar |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: factura_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| factura_id | BIGINT | Sí | FK facturas |
| producto_id | BIGINT | No | FK productos |
| descripcion | TEXT | No | Descripción |
| cantidad | NUMERIC(18,4) | Sí | Cantidad |
| precio_unitario | NUMERIC(18,6) | Sí | Precio |
| descuento_porcentaje | NUMERIC(8,4) | No | Descuento % |
| impuesto_id | BIGINT | No | FK lista_items |
| impuesto_porcentaje | NUMERIC(8,4) | No | % Impuesto |
| centro_costo_id | BIGINT | No | FK centros_costo |
| subtotal | NUMERIC(18,6) | Sí | Subtotal |
| total | NUMERIC(18,6) | Sí | Total |
| activo | SMALLINT | Sí | Estado |

*Tabla: cuentas_cobrar*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (cliente) |
| factura_id | BIGINT | No | FK facturas |
| fecha_documento | DATE | Sí | Fecha |
| fecha_vencimiento | DATE | No | Fecha vencimiento |
| numero_documento | VARCHAR(80) | Sí | Número |
| valor_original | NUMERIC(18,6) | Sí | Valor original |
| saldo_actual | NUMERIC(18,6) | Sí | Saldo actual |
| estado_cartera_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Factura puede vincularse a pedido (opcional)
- Actualización automática de inventario (salida)
- Generación automática de cuenta por cobrar
- Control de saldo pendiente
- Prefijos para numeración (ej: FACT, NC, ND)
- Estados: Pendiente, Parcial, Cancelada, Anulada

---

### HU-F1-VTA-003: Recibos de Caja

**Rol:** Analista de cartera

**Historia de Usuario:**
> Como analista, quiero registrar recibos de caja aplicados a facturas para actualizar el saldo de los clientes.

**Criterios de Aceptación:**
- El recibo puede aplicarse parcial o totalmente
- Disminuye el saldo en cuentas por cobrar
- Registra descuentos y retenciones

**Campos/Tablas Relacionadas:**

*Tabla: recibos_caja*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| tercero_id | BIGINT | Sí | FK terceros (cliente) |
| caja_id | BIGINT | No | FK cajas |
| numero_documento | VARCHAR(80) | Sí | Número único |
| fecha_documento | DATE | Sí | Fecha |
| tipo_pago_id | BIGINT | No | FK lista_items (Efectivo, Cheque, etc) |
| cuenta_contable_id | BIGINT | No | FK plan_cuentas |
| valor_total | NUMERIC(18,6) | Sí | Valor total |
| referencia_pago | VARCHAR(100) | No | Referencia |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: recibo_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| recibo_caja_id | BIGINT | Sí | FK recibos_caja |
| cuenta_cobrar_id | BIGINT | Sí | FK cuentas_cobrar |
| valor_aplicado | NUMERIC(18,6) | Sí | Valor aplicado |
| descuento | NUMERIC(18,6) | Sí | Descuento |
| retencion | NUMERIC(18,6) | Sí | Retención |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Un recibo puede aplicarse a múltiples facturas
- Aplicación parcial permite saldos pendientes
- Actualización automática de saldo en cuenta por cobrar
- Si saldo = 0, cambia estado a "Cancelada"

---

### HU-F1-TES-001: Gestión de Cajas

**Rol:** Cajero

**Historia de Usuario:**
> Como cajero, quiero abrir, operar y cerrar una caja para controlar los ingresos y egresos diarios.

**Criterios de Aceptación:**
- La caja registra apertura
- Movimientos y saldo resultante
- Por usuario responsable

**Campos/Tablas Relacionadas:**

*Tabla: cajas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| codigo | VARCHAR(50) | Sí | Código único |
| nombre | VARCHAR(150) | Sí | Nombre |
| responsable_id | BIGINT | No | FK usuarios |
| saldo_inicial | NUMERIC(18,6) | Sí | Saldo inicial |
| saldo_actual | NUMERIC(18,6) | Sí | Saldo actual |
| activo | SMALLINT | Sí | Estado |

*Tabla: aperturas_caja*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| caja_id | BIGINT | Sí | FK cajas |
| usuario_id | BIGINT | Sí | FK usuarios |
| fecha_apertura | TIMESTAMP | Sí | Fecha apertura |
| fecha_cierre | TIMESTAMP | No | Fecha cierre |
| saldo_inicial | NUMERIC(18,6) | Sí | Saldo apertura |
| saldo_cierre | NUMERIC(18,6) | No | Saldo cierre |
| estado_apertura | SMALLINT | Sí | 1=abierta, 0=cerrada |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: movimientos_caja*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| caja_id | BIGINT | Sí | FK cajas |
| apertura_caja_id | BIGINT | No | FK aperturas_caja |
| tercero_id | BIGINT | No | FK terceros |
| tipo_movimiento_id | BIGINT | No | FK lista_items |
| fecha_movimiento | TIMESTAMP | Sí | Fecha |
| numero_documento | VARCHAR(80) | No | Número |
| modulo_origen | VARCHAR(50) | No | Módulo |
| referencia_id | BIGINT | No | ID referencia |
| descripcion | TEXT | No | Descripción |
| ingreso | NUMERIC(18,6) | Sí | Ingreso |
| egreso | NUMERIC(18,6) | Sí | Egreso |
| saldo_resultante | NUMERIC(18,6) | No | Saldo resultante |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Solo una apertura por caja a la vez
- Saldo actual = saldo inicial + ingresos - egresos
- Movimiento solo ingreso O egreso (no ambos)
- Cierre genera reporte de diferencia
- Apertura/cierre por usuario específico

---

### HU-F1-TES-002: Movimientos Bancarios y Conciliación

**Rol:** Tesorero

**Historia de Usuario:**
> Como tesorero, quiero registrar movimientos bancarios y conciliaciones para controlar los saldos de cuentas bancarias.

**Criterios de Aceptación:**
- Cada movimiento queda ligado a una cuenta bancaria
- Puede marcarse como conciliado
- Conciliación compara saldo sistema vs extracto

**Campos/Tablas Relacionadas:**

*Tabla: cuentas_bancarias*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| banco_id | BIGINT | Sí | FK bancos |
| tipo_cuenta_id | BIGINT | No | FK lista_items |
| numero_cuenta | VARCHAR(80) | Sí | Número único |
| titular | VARCHAR(200) | No | Nombre titular |
| saldo_actual | NUMERIC(18,6) | Sí | Saldo actual |
| activa_banca | SMALLINT | Sí | Activa para banca |
| activo | SMALLINT | Sí | Estado |

*Tabla: movimientos_bancarios*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| cuenta_bancaria_id | BIGINT | Sí | FK cuentas_bancarias |
| tercero_id | BIGINT | No | FK terceros |
| fecha_movimiento | TIMESTAMP | Sí | Fecha |
| numero_documento | VARCHAR(80) | No | Número |
| tipo_movimiento_id | BIGINT | No | FK lista_items |
| descripcion | TEXT | No | Descripción |
| debito | NUMERIC(18,6) | Sí | Débito |
| credito | NUMERIC(18,6) | Sí | Crédito |
| saldo_resultante | NUMERIC(18,6) | No | Saldo resultante |
| conciliado | SMALLINT | Sí | 1=conciliado |
| activo | SMALLINT | Sí | Estado |

*Tabla: conciliaciones_bancarias*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| cuenta_bancaria_id | BIGINT | Sí | FK cuentas_bancarias |
| fecha_inicio | DATE | Sí | Fecha inicio período |
| fecha_fin | DATE | Sí | Fecha fin período |
| saldo_extracto | NUMERIC(18,6) | Sí | Saldo del banco |
| saldo_sistema | NUMERIC(18,6) | Sí | Saldo en sistema |
| diferencia | NUMERIC(18,6) | Sí | Diferencia |
| estado_conciliacion | SMALLINT | Sí | 1=pendiente, 2=conciliada |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Saldo actual se actualiza automáticamente
- Un movimiento es débito O crédito (no ambos)
- Conciliación por período específico
- Diferencia = saldo_extracto - saldo_sistema

---

### HU-F1-CON-001: Comprobantes Contables

**Rol:** Contador

**Historia de Usuario:**
> Como contador, quiero generar comprobantes contables para reflejar el impacto financiero de la operación.

**Criterios de Aceptación:**
- El comprobante valida débitos y créditos
- Fecha contable y período
- Trazabilidad al documento origen

**Campos/Tablas Relacionadas:**

*Tabla: plan_cuentas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| cuenta_padre_id | BIGINT | No | FK plan_cuentas (jerarquía) |
| codigo | VARCHAR(30) | Sí | Código cuenta |
| nombre | VARCHAR(200) | Sí | Nombre |
| tipo_cuenta_id | BIGINT | No | FK lista_items |
| nivel | SMALLINT | Sí | Nivel en plan |
| naturaleza | VARCHAR(1) | Sí | D=Débito, C=Crédito |
| permite_movimiento | SMALLINT | Sí | Permite movimientos |
| exige_tercero | SMALLINT | Sí | Exige tercero |
| exige_centro_costo | SMALLINT | Sí | Exige centro costo |
| activo | SMALLINT | Sí | Estado |

*Tabla: centros_costo*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| centro_padre_id | BIGINT | No | FK centros_costo |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: periodos_contables*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| anio | INTEGER | Sí | Año |
| mes | SMALLINT | Sí | Mes |
| fecha_inicio | DATE | Sí | Fecha inicio |
| fecha_fin | DATE | Sí | Fecha fin |
| cerrado | SMALLINT | Sí | 1=cerrado |
| activo | SMALLINT | Sí | Estado |

*Tabla: comprobantes*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| sede_id | BIGINT | No | FK sedes |
| periodo_contable_id | BIGINT | No | FK periodos_contables |
| tipo_comprobante_id | BIGINT | No | FK lista_items |
| numero_documento | VARCHAR(80) | Sí | Número único |
| fecha_documento | DATE | Sí | Fecha documento |
| fecha_contable | DATE | Sí | Fecha contable |
| tercero_id | BIGINT | No | FK terceros |
| concepto | TEXT | Sí | Concepto |
| estado_documento_id | BIGINT | No | FK lista_items |
| total_debito | NUMERIC(18,6) | Sí | Total débito |
| total_credito | NUMERIC(18,6) | Sí | Total crédito |
| referencia_externa | VARCHAR(120) | No | Referencia |
| activo | SMALLINT | Sí | Estado |

*Tabla: comprobante_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| comprobante_id | BIGINT | Sí | FK comprobantes |
| plan_cuenta_id | BIGINT | Sí | FK plan_cuentas |
| tercero_id | BIGINT | No | FK terceros |
| centro_costo_id | BIGINT | No | FK centros_costo |
| descripcion | TEXT | No | Descripción |
| debito | NUMERIC(18,6) | Sí | Débito |
| credito | NUMERIC(18,6) | Sí | Crédito |
| base_impuesto | NUMERIC(18,6) | No | Base para impuesto |
| documento_referencia | VARCHAR(100) | No | Doc referencia |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Total débitos debe ser igual a total créditos
- Fecha contable debe estar en período abierto
- Código de cuenta único por empresa
- Soporte para cuentas jerárquicas
- Naturaleza: D (aumenta con débitos) o C (aumenta con créditos)
- Una cuenta puede exigir tercero y/o centro de costo
- Período cerrado no permite movimientos

---

## FASE 2 - CUMPLIMIENTO, PERSONAS Y CONTROL

---

### HU-F2-TRI-001: Parametrización de Impuestos y Retenciones

**Rol:** Contador tributario

**Historia de Usuario:**
> Como contador tributario, quiero parametrizar impuestos y retenciones para aplicarlos según la naturaleza de la transacción.

**Criterios de Aceptación:**
- Los conceptos tributarios tienen tipo, porcentaje, base mínima
- Cuenta contable asociada
- Vigencia por fecha

**Campos/Tablas Relacionadas:**

*Tabla: impuestos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas (null = global) |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| tipo_impuesto | VARCHAR(40) | Sí | Tipo (IVA, IC, etc) |
| porcentaje | NUMERIC(8,4) | Sí | Porcentaje |
| cuenta_contable_id | BIGINT | No | FK plan_cuentas |
| activo | SMALLINT | Sí | Estado |

*Tabla: retenciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| tipo_retencion | VARCHAR(40) | Sí | Tipo |
| porcentaje | NUMERIC(8,4) | Sí | Porcentaje |
| base_minima | NUMERIC(18,6) | Sí | Base mínima |
| cuenta_contable_id | BIGINT | No | FK plan_cuentas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Impuestos globales compartidos, de empresa específicos
- Porcentaje puede ser 0 para exentos
- Base mínima aplica para retenciones
- Cuenta contable para contabilización

---

### HU-F2-TRI-002: Responsabilidades Fiscales de Terceros

**Rol:** Analista fiscal

**Historia de Usuario:**
> Como analista fiscal, quiero asignar responsabilidades tributarias a los terceros para calcular correctamente impuestos y retenciones.

**Criterios de Aceptación:**
- Un tercero puede tener varias responsabilidades
- Con vigencia y estado activo
- Ej: Responsable IVA, No responsable, Autorretenedor

**Campos/Tablas Relacionadas:**

*Tabla: responsabilidades_fiscales*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| codigo | VARCHAR(30) | Sí | Código único |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: terceros_responsabilidades_fiscales*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| tercero_id | BIGINT | Sí | FK terceros |
| responsabilidad_fiscal_id | BIGINT | Sí | FK responsabilidades_fiscales |
| fecha_inicio | DATE | Sí | Fecha inicio |
| fecha_fin | DATE | No | Fecha fin |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Un tercero puede tener múltiples responsabilidades
- Vigencia permite истории de cambios
- Si fecha_fin es null, está vigente

---

### HU-F2-TRI-003: Impuestos y Retenciones en Facturas

**Rol:** Facturador

**Historia de Usuario:**
> Como facturador, quiero que la factura guarde el detalle de impuestos y retenciones para soportar el cálculo tributario.

**Criterios de Aceptación:**
- La factura almacena bases, porcentajes y valores
- Discriminados por concepto
- Aplica según responsabilidades del cliente

**Campos/Tablas Relacionadas:**

*Tabla: factura_impuestos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| factura_id | BIGINT | Sí | FK facturas |
| factura_detalle_id | BIGINT | No | FK factura_detalle |
| impuesto_id | BIGINT | Sí | FK impuestos |
| base | NUMERIC(18,6) | Sí | Base gravable |
| porcentaje | NUMERIC(8,4) | Sí | Porcentaje aplicado |
| valor | NUMERIC(18,6) | Sí | Valor impuesto |
| activo | SMALLINT | Sí | Estado |

*Tabla: factura_retenciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| factura_id | BIGINT | Sí | FK facturas |
| retencion_id | BIGINT | Sí | FK retenciones |
| base | NUMERIC(18,6) | Sí | Base retención |
| porcentaje | NUMERIC(8,4) | Sí | Porcentaje |
| valor | NUMERIC(18,6) | Sí | Valor retención |
| activo | SMALLINT | Sí | Estado |

*Tabla: factura_proveedor_retenciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| factura_proveedor_id | BIGINT | Sí | FK facturas_proveedor |
| retencion_id | BIGINT | Sí | FK retenciones |
| base | NUMERIC(18,6) | Sí | Base |
| porcentaje | NUMERIC(8,4) | Sí | Porcentaje |
| valor | NUMERIC(18,6) | Sí | Valor |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Cálculo automático según responsabilidad del cliente
- Base mínima aplica para retenciones
- Puede haber múltiples impuestos por factura

---

### HU-F2-TH-001: Gestión de Empleados

**Rol:** Analista de talento humano

**Historia de Usuario:**
> Como analista, quiero crear empleados a partir de terceros para consolidar su información laboral.

**Criterios de Aceptación:**
- El empleado queda ligado a cargo, sede
- Afiliaciones y código interno
- Sin duplicidad

**Campos/Tablas Relacionadas:**

*Tabla: tipos_contrato*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(100) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: cargos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(100) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: empleados*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| tercero_id | BIGINT | Sí | FK terceros |
| codigo_empleado | VARCHAR(30) | Sí | Código interno |
| cargo_id | BIGINT | No | FK cargos |
| sede_id | BIGINT | No | FK sedes |
| eps_id | BIGINT | No | FK eps |
| fondo_pension_id | BIGINT | No | FK fondos_pension |
| arl_id | BIGINT | No | FK arl |
| caja_compensacion_id | BIGINT | No | FK cajas_compensacion |
| tipo_contrato_id | BIGINT | No | FK tipos_contrato |
| fecha_ingreso | DATE | No | Fecha ingreso |
| fecha_contrato | DATE | No | Fecha contrato |
| salario | NUMERIC(18,2) | No | Salario |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Código de empleado único por empresa
- Vinculación a tercero (datos personales)
- Afiliaciones a seguridad social
- Un empleado puede tener un cargo

---

### HU-F2-TH-002: Contratos Laborales

**Rol:** Coordinador de contratación

**Historia de Usuario:**
> Como coordinador, quiero registrar contratos por empleado para controlar vigencia, salario y estado contractual.

**Criterios de Aceptación:**
- Cada contrato almacena fechas, tipo
- Salario base, periodicidad de pago
- Estado

**Campos/Tablas Relacionadas:**

*Tabla: contratos_empleado*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empleado_id | BIGINT | Sí | FK empleados |
| tipo_contrato_id | BIGINT | No | FK tipos_contrato |
| numero_contrato | VARCHAR(50) | Sí | Número contrato |
| fecha_inicio | DATE | Sí | Fecha inicio |
| fecha_fin | DATE | No | Fecha fin |
| salario | NUMERIC(18,2) | Sí | Salario |
| periodicidad_pago_id | BIGINT | No | FK lista_items |
| estado_contrato_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Un empleado puede tener múltiples contratos (histórico)
- Contrato activo es el vigente
- Fecha fin null = contrato indefinido

---

### HU-F2-TH-003: Novedades de Nómina

**Rol:** Auxiliar de nómina

**Historia de Usuario:**
> Como auxiliar, quiero registrar novedades laborales para que impacten la liquidación de nómina.

**Criterios de Aceptación:**
- La novedad puede tener rango de fechas
- Valor, tipo
- Marcar si afecta nómina

**Campos/Tablas Relacionadas:**

*Tabla: novedades_empleado*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| empleado_id | BIGINT | Sí | FK empleados |
| tipo_novedad_id | BIGINT | No | FK lista_items |
| fecha_inicio | DATE | Sí | Fecha inicio |
| fecha_fin | DATE | No | Fecha fin |
| cantidad | NUMERIC(18,4) | No | Cantidad |
| valor | NUMERIC(18,2) | No | Valor |
| afecta_nomina | SMALLINT | Sí | 1=afecta |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Tipos: horas extra, bonificaciones, deducciones, etc
- Afecta nómina indica si entra en cálculo

---

### HU-F2-TH-004: Perfiles de Cargo y Riesgos

**Rol:** Responsable SST

**Historia de Usuario:**
> Como responsable SST, quiero definir perfiles de cargo y riesgos asociados para soportar cumplimiento ocupacional.

**Criterios de Aceptación:**
- Cada perfil de cargo puede tener múltiples factores de riesgo
- Nivel asociado
- Clasificación de riesgo

**Campos/Tablas Relacionadas:**

*Tabla: perfiles_cargo*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| cargo_id | BIGINT | Sí | FK cargos |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: factores_riesgo*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| tipo_riesgo_id | BIGINT | No | FK lista_items |
| activo | SMALLINT | Sí | Estado |

*Tabla: perfil_cargo_riesgos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| perfil_cargo_id | BIGINT | Sí | FK perfiles_cargo |
| factor_riesgo_id | BIGINT | Sí | FK factores_riesgo |
| nivel_riesgo_id | BIGINT | No | FK lista_items |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Clasificación de riesgos según tabla legal
- Niveles: bajo, medio, alto, crítico

---

### HU-F2-TH-005: Exámenes Ocupacionales

**Rol:** Médico ocupacional

**Historia de Usuario:**
> Como médico ocupacional, quiero registrar exámenes del empleado para mantener trazabilidad de aptitud y seguimiento.

**Criterios de Aceptación:**
- Los exámenes se clasifican por tipo
- Quedan ligados al empleado
- Fecha y resultado

**Campos/Tablas Relacionadas:**

*Tabla: examenes_ocupacionales*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| tipo_examen_id | BIGINT | No | FK lista_items |
| activo | SMALLINT | Sí | Estado |

*Tabla: empleado_examenes_ocupacionales*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empleado_id | BIGINT | Sí | FK empleados |
| examen_id | BIGINT | Sí | FK examenes_ocupacionales |
| fecha_realizacion | DATE | Sí | Fecha |
| resultado_id | BIGINT | No | FK lista_items |
| fecha_proximo | DATE | No | Fecha próximo |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Examen:**
- Tipos: ingreso, periódico, retiro
- Resultados: Apto, No Apto, Apto con restricciones

---

### HU-F2-TH-006: Dotación e Incidentes

**Rol:** Responsable SST

**Historia de Usuario:**
> Como responsable SST, quiero registrar entregas de dotación y reportes de incidentes para control preventivo.

**Criterios de Aceptación:**
- La dotación y los incidentes quedan asociados al empleado
- Fecha y observaciones

**Campos/Tablas Relacionadas:**

*Tabla: dotacion*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: dotacion_empleado*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empleado_id | BIGINT | Sí | FK empleados |
| dotacion_id | BIGINT | Sí | FK dotacion |
| cantidad | NUMERIC(18,2) | Sí | Cantidad |
| fecha_entrega | DATE | Sí | Fecha |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: incidentes_accidentes_trabajo*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| empleado_id | BIGINT | Sí | FK empleados |
| tipo_incidente_id | BIGINT | No | FK lista_items |
| fecha_incidente | DATE | Sí | Fecha |
| descripcion | TEXT | No | Descripción |
| causa_id | BIGINT | No | FK lista_items |
| tipo_lesion_id | BIGINT | No | FK lista_items |
| parte_cuerpo_id | BIGINT | No | FK lista_items |
| dias_incapacidad | INTEGER | No | Días |
| reporta_arl | SMALLINT | Sí | 1=reportó |
| estado_incidente_id | BIGINT | No | FK lista_items |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Seguimiento de dotación entregada
- Registro de incidentes laborales
- Reporte a ARL obligatorio

---

### HU-F2-NOM-001: Liquidación de Nómina

**Rol:** Analista de nómina

**Historia de Usuario:**
> Como analista, quiero liquidar la nómina por período para calcular devengos, deducciones y neto a pagar.

**Criterios de Aceptación:**
- La nómina se genera por empleado y período
- Detalle por concepto
- Cálculo automático de incapacidades, horas extra

**Campos/Tablas Relacionadas:**

*Tabla: conceptos_nomina*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(30) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| tipo_concepto_id | BIGINT | No | FK lista_items (Devengo/Deducción) |
| naturaleza | VARCHAR(1) | Sí | S=Salario, P=Prestacional |
| formula | TEXT | No | Fórmula cálculo |
| cuenta_contable_id | BIGINT | No | FK plan_cuentas |
| activo | SMALLINT | Sí | Estado |

*Tabla: periodos_nomina*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| tipo_periodo_id | BIGINT | No | FK lista_items |
| numero_periodo | SMALLINT | Sí | Número período |
| fecha_inicio | DATE | Sí | Fecha inicio |
| fecha_fin | DATE | Sí | Fecha fin |
| fecha_pago | DATE | No | Fecha pago |
| estado | SMALLINT | Sí | 1=abierto, 0=cerrado |
| activo | SMALLINT | Sí | Estado |

*Tabla: nominas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| periodo_nomina_id | BIGINT | Sí | FK periodos_nomina |
| empleado_id | BIGINT | Sí | FK empleados |
| numero_documento | VARCHAR(80) | Sí | Número |
| fecha_documento | DATE | Sí | Fecha |
| devengados | NUMERIC(18,2) | Sí | Total devengados |
| deducciones | NUMERIC(18,2) | Sí | Total deducciones |
| neto_pagar | NUMERIC(18,2) | Sí | Neto a pagar |
| estado_nomina_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: nomina_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| nomina_id | BIGINT | Sí | FK nominas |
| concepto_nomina_id | BIGINT | Sí | FK conceptos_nomina |
| cantidad | NUMERIC(18,4) | No | Cantidad |
| valor_unitario | NUMERIC(18,2) | No | Valor unitario |
| valor | NUMERIC(18,2) | Sí | Valor |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Períodos: semanal, quincenal, mensual
- Conceptos con fórmulas configurables
- Cálculo automático: eps, pension, libranzas

---

### HU-F2-ACT-001: Gestión de Activos Fijos

**Rol:** Auxiliar de activos fijos

**Historia de Usuario:**
> Como auxiliar, quiero registrar activos y su depreciación para controlar su valor en libros.

**Criterios de Aceptación:**
- El activo guarda fecha de compra, vida útil
- Cuentas contables
- Depreciaciones periódicas

**Campos/Tablas Relacionadas:**

*Tabla: activos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| tipo_activo_id | BIGINT | No | FK lista_items |
| fecha_compra | DATE | Sí | Fecha adquisición |
| vida_util_anios | NUMERIC(5,2) | No | Vida útil |
| valor_compra | NUMERIC(18,2) | Sí | Valor compra |
| valor_residual | NUMERIC(18,2) | No | Valor residual |
| cuenta_activo_id | BIGINT | No | FK plan_cuentas |
| cuenta_depreciacion_id | BIGINT | No | FK plan_cuentas |
| centro_costo_id | BIGINT | No | FK centros_costo |
| responsable_id | BIGINT | No | FK terceros |
| sede_id | BIGINT | No | FK sedes |
| estado_activo_id | BIGINT | No | FK lista_items |
| activo | SMALLINT | Sí | Estado |

*Tabla: depreciaciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| activo_id | BIGINT | Sí | FK activos |
| periodo_contable_id | BIGINT | No | FK periodos_contables |
| fecha_depreciacion | DATE | Sí | Fecha |
| depreciacion_periodo | NUMERIC(18,2) | Sí | Depreciación período |
| depreciacion_acumulada | NUMERIC(18,2) | Sí | Acumulada |
| valor_libros | NUMERIC(18,2) | Sí | Valor en libros |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Cálculo depreciación línea recta
- Valor en libros = valor compra - depreciación acumulada
- Vida útil en años

---

### HU-F2-ACT-002: Mantenimiento de Activos

**Rol:** Jefe administrativo

**Historia de Usuario:**
> Como jefe administrativo, quiero registrar mantenimientos de activos para controlar costo y estado.

**Criterios de Aceptación:**
- Cada mantenimiento se asocia al activo
- Tercero ejecutor, fecha y costo

**Campos/Tablas Relacionadas:**

*Tabla: mantenimiento_activos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| activo_id | BIGINT | Sí | FK activos |
| tercero_id | BIGINT | No | FK terceros (proveedor) |
| tipo_mantenimiento_id | BIGINT | No | FK lista_items |
| fecha_programada | DATE | No | Fecha programada |
| fecha_ejecutada | DATE | No | Fecha ejecución |
| costo | NUMERIC(18,2) | No | Costo |
| observaciones | TEXT | No | Notas |
| estado_mantenimiento_id | BIGINT | No | FK lista_items |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Tipos: preventivo, correctivo
- Estados: programado, ejecutado, cancelado

---

### HU-F2-PRE-001: Gestión de Presupuestos

**Rol:** Director financiero

**Historia de Usuario:**
> Como director financiero, quiero crear presupuestos por centro de costo y cuenta para comparar planeado vs ejecutado.

**Criterios de Aceptación:**
- El presupuesto soporta versiones
- Detalle mensual
- Ejecución ligada a contabilidad

**Campos/Tablas Relacionadas:**

*Tabla: presupuestos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| centro_costo_id | BIGINT | No | FK centros_costo |
| version | SMALLINT | Sí | Versión |
| anno | INTEGER | Sí | Año |
| fecha_aprobacion | DATE | No | Fecha aprobación |
| presupuesto_total | NUMERIC(18,2) | Sí | Total presupuesto |
| estado_presupuesto_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: presupuesto_detalle*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| presupuesto_id | BIGINT | Sí | FK presupuestos |
| plan_cuenta_id | BIGINT | No | FK plan_cuentas |
| mes | SMALLINT | Sí | Mes |
| valor_presupuestado | NUMERIC(18,2) | Sí | Valor |
| activo | SMALLINT | Sí | Estado |

*Tabla: ejecucion_presupuestal*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| presupuesto_detalle_id | BIGINT | Sí | FK presupuesto_detalle |
| periodo_contable_id | BIGINT | No | FK periodos_contables |
| valor_ejecutado | NUMERIC(18,2) | Sí | Valor ejecutado |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Versiones para modificaciones
- Comparación real vs presupuestado
- Por centro de costo y cuenta

---

## FASE 3 - WORKFLOW Y AUTOMATIZACIÓN

---

### HU-F3-WKF-001: Definición de Workflows

**Rol:** Administrador funcional

**Historia de Usuario:**
> Como administrador funcional, quiero definir workflows por tipo de documento para controlar su ciclo de aprobación.

**Criterios de Aceptación:**
- El workflow permite pasos ordenados
- Roles responsables
- Condiciones de avance

**Campos/Tablas Relacionadas:**

*Tabla: workflows*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| entidad | VARCHAR(100) | Sí | Entidad (factura, orden_compra, etc) |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

*Tabla: workflow_pasos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| workflow_id | BIGINT | Sí | FK workflows |
| paso | SMALLINT | Sí | Orden paso |
| nombre | VARCHAR(150) | Sí | Nombre |
| rol_id | BIGINT | No | FK roles |
| usuario_id | BIGINT | No | FK usuarios |
| tipo_aprobacion_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: workflow_condiciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| workflow_paso_id | BIGINT | Sí | FK workflow_pasos |
| campo | VARCHAR(100) | Sí | Campo evaluar |
| operador | VARCHAR(20) | Sí | =, >, <, >=, <=, <> |
| valor | VARCHAR(200) | Sí | Valor comparación |
| activo | SMALLINT | Sí | Estado |

*Tabla: workflow_asignaciones*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| workflow_paso_id | BIGINT | Sí | FK workflow_pasos |
| tipo_asignacion | VARCHAR(30) | Sí | rol, usuario, grupo |
| asignacion_id | BIGINT | No | ID del rol/usuario |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Pasos secuenciales
- Aprobación por rol o usuario específico
- Condiciones determinan si avanza o no

---

### HU-F3-WKF-002: Aprobación de Documentos

**Rol:** Aprobador

**Historia de Usuario:**
> Como aprobador, quiero aprobar o rechazar documentos pendientes para asegurar control sobre operaciones sensibles.

**Criterios de Aceptación:**
- La decisión queda registrada con usuario, fecha
- Comentario y paso del workflow

**Campos/Tablas Relacionadas:**

*Tabla: aprobaciones_documento*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| documento_tipo | VARCHAR(100) | Sí | Tipo documento |
| documento_id | BIGINT | Sí | ID documento |
| workflow_paso_id | BIGINT | No | FK workflow_pasos |
| usuario_aprueba_id | BIGINT | No | FK usuarios |
| estado_aprobacion_id | BIGINT | No | FK lista_items |
| fecha_aprobacion | TIMESTAMP | No | Fecha |
| comentarios | TEXT | No | Comentarios |
| activo | SMALLINT | Sí | Estado |

*Tabla: historial_estados_documento*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| documento_tipo | VARCHAR(100) | Sí | Tipo |
| documento_id | BIGINT | Sí | ID |
| estado_anterior_id | BIGINT | No | Estado anterior |
| estado_nuevo_id | BIGINT | No | Estado nuevo |
| usuario_cambio_id | BIGINT | No | FK usuarios |
| fecha_cambio | TIMESTAMP | Sí | Fecha |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Estados: Pendiente, Aprobado, Rechazado
- Historial completo de cambios

---

### HU-F3-WKF-003: Reglas de Negocio

**Rol:** Administrador funcional

**Historia de Usuario:**
> Como administrador, quiero parametrizar reglas de negocio para automatizar validaciones y eventos del sistema.

**Criterios de Aceptación:**
- Las reglas pueden asociarse a un módulo, evento
- Condición con estado activo

**Campos/Tablas Relacionadas:**

*Tabla: reglas_negocio*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| modulo_id | BIGINT | No | FK modulos |
| evento | VARCHAR(50) | Sí | Evento (before_insert, after_update, etc) |
| condicion | TEXT | No | Condición SQL/JSON |
| accion | TEXT | No | Acción a ejecutar |
| orden_ejecucion | SMALLINT | Sí | Orden |
| activo | SMALLINT | Sí | Estado |

*Tabla: eventos_sistema*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | No | FK empresas |
| evento | VARCHAR(50) | Sí | Nombre evento |
| descripcion | TEXT | No | Descripción |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
-before/after events en operaciones CRUD
- Condiciones y acciones configurables

---

### HU-F3-WKF-004: Tareas Pendientes

**Rol:** Usuario final

**Historia de Usuario:**
> Como usuario, quiero recibir tareas pendientes derivadas de aprobaciones o procesos automáticos para no perder seguimiento.

**Criterios de Aceptación:**
- Las tareas muestran prioridad, responsable
- Vencimiento y vínculo al documento

**Campos/Tablas Relacionadas:**

*Tabla: tareas_pendientes*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| usuario_asignado_id | BIGINT | No | FK usuarios |
| documento_tipo | VARCHAR(100) | No | Tipo documento |
| documento_id | BIGINT | No | ID documento |
| titulo | VARCHAR(200) | Sí | Título |
| descripcion | TEXT | No | Descripción |
| prioridad | SMALLINT | Sí | 1=baja, 2=media, 3=alta |
| fecha_vencimiento | TIMESTAMP | No | Fecha vencimiento |
| estado_tarea_id | BIGINT | No | FK lista_items |
| fecha_completado | TIMESTAMP | No | Fecha completado |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Estados: Pendiente, En proceso, Completada, Cancelada
- Prioridades: baja, media, alta
- Vínculo a documento origen

---

## FASE 4 - GESTIÓN DOCUMENTAL

---

### HU-F4-DOC-001: Tipos de Documentos

**Rol:** Analista documental

**Historia de Usuario:**
> Como analista documental, quiero clasificar tipos de documentos para estandarizar expedientes y soportes.

**Criterios de Aceptación:**
- Cada tipo define la entidad a la que aplica
- Vigencia y obligatoriedad si se requiere

**Campos/Tablas Relacionadas:**

*Tabla: documentos_tipo*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| entidad | VARCHAR(100) | Sí | Entidad relacionada |
| requiere_vigencia | SMALLINT | Sí | 1=requiere |
| es_obligatorio | SMALLINT | Sí | 1=obligatorio |
| activo | SMALLINT | Sí | Estado |

---

### HU-F4-DOC-002: Adjuntar Documentos a Entidades

**Rol:** Usuario operativo

**Historia de Usuario:**
> Como usuario, quiero adjuntar soportes a un documento de negocio para respaldar la transacción.

**Criterios de Aceptación:**
- El soporte queda vinculado a la entidad, registro
- Tipo de documento y archivo físico

**Campos/Tablas Relacionadas:**

*Tabla: documentos_entidad*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| entidad | VARCHAR(100) | Sí | Entidad |
| entidad_id | BIGINT | Sí | ID registro |
| documento_tipo_id | BIGINT | No | FK documentos_tipo |
| archivo_id | BIGINT | No | FK archivos |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

---

### HU-F4-DOC-003: Expedientes

**Rol:** Gestor documental

**Historia de Usuario:**
> Como gestor documental, quiero administrar expedientes por empleado, tercero o proceso para centralizar la documentación.

**Criterios de Aceptación:**
- El expediente agrupa documentos
- Permite consultar historial de versiones

**Campos/Tablas Relacionadas:**

*Tabla: expedientes*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| numero_expediente | VARCHAR(50) | Sí | Número |
| tipo_expediente_id | BIGINT | No | FK lista_items |
| entidad | VARCHAR(100) | No | Entidad vinculada |
| entidad_id | BIGINT | No | ID |
| fecha_apertura | DATE | Sí | Fecha |
| fecha_cierre | DATE | No | Fecha cierre |
| estado_expediente_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: expediente_documentos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| expediente_id | BIGINT | Sí | FK expedientes |
| documento_entidad_id | BIGINT | No | FK documentos_entidad |
| version | SMALLINT | Sí | Número versión |
| fecha_adicion | TIMESTAMP | Sí | Fecha |
| usuario_adicion_id | BIGINT | No | FK usuarios |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: versiones_documento*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| documento_entidad_id | BIGINT | Sí | FK documentos_entidad |
| version | SMALLINT | Sí | Versión |
| archivo_id | BIGINT | Sí | FK archivos |
| hash_documento | VARCHAR(128) | No | Hash |
| fecha_version | TIMESTAMP | Sí | Fecha |
| usuario_version_id | BIGINT | No | FK usuarios |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

---

### HU-F4-DOC-004: Firmas Documentales

**Rol:** Aprobador

**Historia de Usuario:**
> Como aprobador, quiero registrar firmas documentales para dejar evidencia formal de aceptación o validación.

**Criterios de Aceptación:**
- La firma queda asociada al documento
- Firmante, fecha y versión firmada

**Campos/Tablas Relacionadas:**

*Tabla: firmas_documentales*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| documento_entidad_id | BIGINT | No | FK documentos_entidad |
| version_documento_id | BIGINT | No | FK versiones_documento |
| usuario_firma_id | BIGINT | No | FK usuarios |
| fecha_firma | TIMESTAMP | Sí | Fecha |
| tipo_firma_id | BIGINT | No | FK lista_items |
| hash_firma | VARCHAR(128) | No | Hash firma |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Tipos: electrónica, manuscrita, digital
- Hash para validar integridad

---

## FASE 5 - ANALÍTICA NATIVA

---

### HU-F5-ANA-001: Indicadores y Metas

**Rol:** Gerente financiero

**Historia de Usuario:**
> Como gerente financiero, quiero definir indicadores y metas para medir el desempeño del negocio.

**Criterios de Aceptación:**
- Cada indicador puede tener meta
- Periodicidad, responsable
- Estado activo

**Campos/Tablas Relacionadas:**

*Tabla: indicadores*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| tipo_indicador_id | BIGINT | No | FK lista_items |
| formula | TEXT | No | Fórmula |
| unidad_medida | VARCHAR(20) | No | %, $, # |
| periodicidad_id | BIGINT | No | FK lista_items |
| sentido_id | BIGINT | No | FK lista_items (ascendente/descendente) |
| activo | SMALLINT | Sí | Estado |

*Tabla: metas_indicador*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| indicador_id | BIGINT | Sí | FK indicadores |
| anno | INTEGER | Sí | Año |
| mes | SMALLINT | No | Mes |
| valor_meta | NUMERIC(18,4) | Sí | Valor meta |
| responsable_id | BIGINT | No | FK usuarios |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: alertas_indicador*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| indicador_id | BIGINT | Sí | FK indicadores |
| tipo_alerta_id | BIGINT | No | FK lista_items |
| umbral_minimo | NUMERIC(18,4) | No | Umbral mínimo |
| umbral_maximo | NUMERIC(18,4) | No | Umbral máximo |
| destinatarios | TEXT | No | Emails/usuarios |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

**Lógica de Negocio:**
- Sentido: mayor es mejor o menor es mejor
- Alertas cuando supera umbrales

---

### HU-F5-ANA-002: Tableros y Widgets

**Rol:** Gerencia

**Historia de Usuario:**
> Como gerencia, quiero visualizar tableros con widgets por proceso para tomar decisiones sin depender de herramientas externas.

**Criterios de Aceptación:**
- Un tablero agrupa widgets
- Filtros por empresa, sede, período o módulo

**Campos/Tablas Relacionadas:**

*Tabla: tableros*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(150) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| es_publico | SMALLINT | Sí | 1=público |
| activo | SMALLINT | Sí | Estado |

*Tabla: tablero_widgets*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| tablero_id | BIGINT | Sí | FK tableros |
| indicador_id | BIGINT | No | FK indicadores |
| tipo_widget_id | BIGINT | No | FK lista_items |
| titulo | VARCHAR(150) | No | Título |
| posicion_x | SMALLINT | Sí | Posición X |
| posicion_y | SMALLINT | Sí | Posición Y |
| ancho | SMALLINT | No | Ancho |
| alto | SMALLINT | No | Alto |
| config_widget | JSONB | No | Configuración |
| activo | SMALLINT | Sí | Estado |

---

### HU-F5-ANA-003: Snapshots de KPIs

**Rol:** Controller

**Historia de Usuario:**
> Como controller, quiero almacenar snapshots históricos de KPI para analizar tendencias en el tiempo.

**Criterios de Aceptación:**
- Los snapshots guardan fecha de corte
- Indicador, valor y contexto de cálculo

**Campos/Tablas Relacionadas:**

*Tabla: snapshots_kpi*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| indicador_id | BIGINT | Sí | FK indicadores |
| fecha_corte | DATE | Sí | Fecha corte |
| valor | NUMERIC(18,4) | Sí | Valor |
| contexto | JSONB | No | Contexto |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

---

## FASE 6 - PROYECTOS Y PLANEACIÓN AVANZADA

---

### HU-F6-PRO-001: Gestión de Proyectos

**Rol:** Director de proyectos

**Historia de Usuario:**
> Como director de proyectos, quiero crear proyectos con presupuesto y cronograma para controlar alcance, tiempo y costo.

**Criterios de Aceptación:**
- El proyecto puede asociar presupuesto
- Responsables, fechas y estado

**Campos/Tablas Relacionadas:**

*Tabla: proyectos*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| codigo | VARCHAR(50) | Sí | Código |
| nombre | VARCHAR(200) | Sí | Nombre |
| descripcion | TEXT | No | Descripción |
| director_id | BIGINT | No | FK usuarios |
| cliente_id | BIGINT | No | FK terceros |
| fecha_inicio | DATE | No | Fecha inicio |
| fecha_fin | DATE | No | Fecha fin |
| estado_proyecto_id | BIGINT | No | FK lista_items |
| presupuesto_total | NUMERIC(18,2) | No | Presupuesto |
| activo | SMALLINT | Sí | Estado |

*Tabla: proyecto_presupuesto*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| proyecto_id | BIGINT | Sí | FK proyectos |
| anno | INTEGER | Sí | Año |
| presupuesto | NUMERIC(18,2) | Sí | Presupuesto |
| activo | SMALLINT | Sí | Estado |

*Tabla: cronogramas*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| proyecto_id | BIGINT | Sí | FK proyectos |
| nombre | VARCHAR(150) | Sí | Nombre |
| fecha_inicio | DATE | Sí | Fecha inicio |
| fecha_fin | DATE | Sí | Fecha fin |
| progreso | NUMERIC(5,2) | No | Progreso % |
| activo | SMALLINT | Sí | Estado |

---

### HU-F6-PRO-002: Órdenes de Trabajo

**Rol:** Coordinador operativo

**Historia de Usuario:**
> Como coordinador, quiero emitir órdenes de trabajo ligdas a proyectos para ejecutar actividades controladas.

**Criterios de Aceptación:**
- La orden de trabajo registra responsable
- Fechas, prioridad y estado operativo

**Campos/Tablas Relacionadas:**

*Tabla: ordenes_trabajo*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| empresa_id | BIGINT | Sí | FK empresas |
| proyecto_id | BIGINT | No | FK proyectos |
| numero_orden | VARCHAR(50) | Sí | Número |
| titulo | VARCHAR(200) | Sí | Título |
| descripcion | TEXT | No | Descripción |
| responsable_id | BIGINT | No | FK usuarios |
| prioridad_id | BIGINT | No | FK lista_items |
| fecha_inicio | DATE | No | Fecha inicio |
| fecha_fin | DATE | No | Fecha fin |
| fecha_completado | DATE | No | Fecha completado |
| estado_orden_id | BIGINT | No | FK lista_items |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

---

### HU-F6-PRO-003: Costos y Ejecución de Proyectos

**Rol:** Controller de proyecto

**Historia de Usuario:**
> Como controller, quiero registrar costos y ejecución del proyecto para comparar planeado versus real.

**Criterios de Aceptación:**
- Los costos y la ejecución quedan vinculados al proyecto
- Período y centro de costo cuando aplique

**Campos/Tablas Relacionadas:**

*Tabla: costos_proyecto*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| proyecto_id | BIGINT | Sí | FK proyectos |
| tipo_costo_id | BIGINT | No | FK lista_items |
| centro_costo_id | BIGINT | No | FK centros_costo |
| descripcion | VARCHAR(200) | No | Descripción |
| periodo | INTEGER | Sí | Período |
| valor_planeado | NUMERIC(18,2) | No | Planeado |
| valor_real | NUMERIC(18,2) | No | Real |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

*Tabla: proyecto_ejecucion*
| Campo | Tipo | Requerido | Descripción |
|-------|------|-----------|-------------|
| id | BIGSERIAL | Sí | PK |
| proyecto_id | BIGINT | Sí | FK proyectos |
| proyecto_presupuesto_id | BIGINT | No | FK proyecto_presupuesto |
| periodo_contable_id | BIGINT | No | FK periodos_contables |
| valor_ejecutado | NUMERIC(18,2) | Sí | Ejecutado |
| observaciones | TEXT | No | Notas |
| activo | SMALLINT | Sí | Estado |

---

### HU-F6-PRO-004: Avance Integral de Proyectos

**Rol:** Gerente general

**Historia de Usuario:**
> Como gerente general, quiero visualizar el avance integral de los proyectos para medir cumplimiento y rentabilidad.

**Criterios de Aceptación:**
- El sistema consolida cronograma, presupuesto
- Ejecución y costos por proyecto

**Lógica de Negocio:**
- Dashboard consolidado de proyectos
- Comparación planeado vs real
- Rentabilidad por proyecto
