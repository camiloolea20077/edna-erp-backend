# FASE 1 - NÚCLEO OPERATIVO

## Descripción
Poner en producción el núcleo funcional del ERP con operación empresarial base integrada de punta a punta.

## Módulos Cubiertos
- Core y seguridad
- Parametrización y terceros
- Inventario y compras
- Ventas, cartera, tesorería y contabilidad

---

## HU-F1-CORE-001: Crear Empresas y Sedes

**Rol:** Administrador del sistema

**Historia de Usuario:**
> Como administrador, quiero crear empresas y sedes para separar la operación por tenant y ubicación.

**Criterios de Aceptación:**
- La empresa puede registrarse con datos legales y las sedes quedan asociadas a ella con estado activo
- Una empresa puede tener múltiples sedes
- Solo una sede por empresa puede marcarse como principal
- Los datos de empresa incluyen: nombre, razón social, NIT, teléfono, email, dirección, ubicación geográfica

**Tablas:** empresas, sedes

**Lógica de Negocio:**
- El NIT de empresa debe ser único a nivel global
- El código de sede debe ser único dentro de la empresa
- Solo una sede puede ser principal por empresa
- Al crear una empresa se crea automáticamente una sede principal
- Soft delete: los registros no se eliminan físicamente, se marca deleted_at

---

## HU-F1-CORE-002: Gestión de Usuarios y Roles

**Rol:** Administrador del sistema

**Historia de Usuario:**
> Como administrador, quiero crear usuarios y asignarles roles para controlar el acceso por responsabilidad.

**Criterios de Aceptación:**
- El usuario queda vinculado a una empresa y opcionalmente a una sede
- Los permisos se heredan por rol
- Un usuario puede tener múltiples roles

**Tablas:** usuarios, roles, usuario_roles, rol_permisos, modulos, permisos

**Lógica de Negocio:**
- El username debe ser único por empresa
- El email debe ser único globalmente
- Los roles de sistema no pueden eliminarse
- Herencia de permisos: usuario -> roles -> permisos
- Password debe cumplir política de seguridad
- Soporte para autenticación 2FA opcional

---

## HU-F1-CORE-003: Configuración por Empresa

**Rol:** Administrador funcional

**Historia de Usuario:**
> Como administrador funcional, quiero parametrizar valores por empresa para adaptar el ERP a cada cliente.

**Criterios de Aceptación:**
- Las claves de configuración quedan guardadas por empresa
- Pueden consultarse en los módulos operativos

**Tablas:** configuracion_empresa, parametros_sistema

**Lógica de Negocio:**
- Las claves de configuración son únicas por empresa
- Parámetros del sistema son globales
- Tipos de datos: string, number, boolean, json

---

## HU-F1-CORE-004: Bitácora de Auditoría

**Rol:** Auditor interno

**Historia de Usuario:**
> Como auditor, quiero consultar la bitácora de acciones para revisar quién hizo cambios en el sistema.

**Criterios de Aceptación:**
- Cada evento registra usuario, tabla, acción, fecha
- Incluye valores anteriores y nuevos

**Tablas:** auditoria_log

**Lógica de Negocio:**
- Auditoría automática en todas las operaciones CRUD
- Se registra IP y user agent
- La bitácora es de solo lectura

---

## HU-F1-TER-001: Listas Parametrizables

**Rol:** Analista maestro

**Historia de Usuario:**
> Como analista, quiero administrar listas parametrizables para no depender de catálogos fijos en código.

**Criterios de Aceptación:**
- Las listas e ítems pueden activarse, ordenarse
- Se usan como referencia en otros procesos
- Las listas pueden ser globales o por empresa

**Tablas:** listas, lista_items

**Lógica de Negocio:**
- Las listas globales son compartidas por todas las empresas
- Código de lista único por empresa

---

## HU-F1-TER-002: Terceros Universales

**Rol:** Auxiliar administrativo

**Historia de Usuario:**
> Como usuario, quiero registrar terceros universales para reutilizarlos como cliente, proveedor, empleado o socio.

**Criterios de Aceptación:**
- El tercero guarda tipo, identificación, datos de contacto y ubicación
- Sin duplicidad por empresa
- Un tercero puede ser cliente, proveedor, empleado simultáneamente

**Tablas:** terceros, terceros_contactos, terceros_bancos, bancos

**Lógica de Negocio:**
- Número de documento único por empresa
- Cálculo automático de dígito de verificación para NIT
- Múltiples contactos y cuentas bancarias por tercero

---

## HU-F1-INV-001: Gestión de Productos y Categorías

**Rol:** Jefe de inventario

**Historia de Usuario:**
> Como jefe de inventario, quiero crear productos y categorías para organizar el catálogo y controlar existencias.

**Criterios de Aceptación:**
- Cada producto queda asociado a unidad principal, categoría, tipo
- Indicadores de control: maneja inventario, lotes, series

**Tablas:** categorias, productos, unidades_medida, producto_unidades

**Lógica de Negocio:**
- Código de producto único por empresa
- Soporte para categorías jerárquicas
- Múltiples unidades de medida por producto

---

## HU-F1-INV-002: Control de Inventario por Sede y Bodega

**Rol:** Bodeguero

**Historia de Usuario:**
> Como bodeguero, quiero visualizar existencias por sede y bodega para saber el stock disponible real.

**Criterios de Aceptación:**
- El inventario muestra stock actual, reservado y disponible
- Por producto y ubicación (sede/bodega)

**Tablas:** inventario_sede, bodegas, movimientos_inventario

**Lógica de Negocio:**
- Stock disponible = stock actual - stock reservado
- Actualización automática en cada movimiento
- Trazabilidad completa de entradas y salidas

---

## HU-F1-INV-003: Órdenes de Compra

**Rol:** Comprador

**Historia de Usuario:**
> Como comprador, quiero registrar órdenes de compra para formalizar solicitudes a proveedores.

**Criterios de Aceptación:**
- La orden guarda proveedor, fechas, estado
- Detalle de productos con cantidades y valores

**Tablas:** ordenes_compra, orden_compra_detalle

**Lógica de Negocio:**
- Número de orden único por empresa
- Seguimiento de recepción parcial
- Estados: Borrador, Pendiente, Aprobado, Recepc. Parcial, Completado, Anulado

---

## HU-F1-INV-004: Facturas de Proveedor

**Rol:** Auxiliar de compras

**Historia de Usuario:**
> Como auxiliar, quiero registrar la factura del proveedor para recibir la compra y actualizar inventario y cuentas por pagar.

**Criterios de Aceptación:**
- La factura proveedor se asocia a la orden
- Genera saldo pendiente y movimientos de inventario
- Genera cuenta por pagar

**Tablas:** facturas_proveedor, factura_proveedor_detalle, movimientos_inventario, cuentas_pagar

**Lógica de Negocio:**
- Factura puede vincularse a orden de compra
- Actualización automática de inventario
- Estados: Pendiente, Parcialmente pagada, Pagada, Anulada

---

## HU-F1-INV-005: Traslado de Inventario

**Rol:** Jefe de bodega

**Historia de Usuario:**
> Como jefe de bodega, quiero trasladar inventario entre bodegas o sedes para mantener disponibilidad operativa.

**Criterios de Aceptación:**
- El traslado genera documento, detalle y movimientos de salida y entrada
- Trazabilidad completa

**Tablas:** traslado_inventario, traslado_inventario_detalle, movimientos_inventario

**Lógica de Negocio:**
- Traslado entre sedes diferentes o misma sede
- Estados: Borrador, Pendiente, Aplicado, Anulado

---

## HU-F1-VTA-001: Conversión de Cotización a Pedido

**Rol:** Asesor comercial

**Historia de Usuario:**
> Como asesor, quiero convertir una cotización en pedido para dar continuidad al cierre de ventas.

**Criterios de Aceptación:**
- El pedido hereda cliente, detalle, valores desde la cotización

**Tablas:** cotizaciones, cotizacion_detalle, pedidos, pedido_detalle

**Lógica de Negocio:**
- Conversión copia datos de cotización a pedido
- Seguimiento de cantidad despachada vs pedida
- Estados cotización: Borrador, Enviada, Aprobada, Rechazada, Convertida

---

## HU-F1-VTA-002: Facturación de Venta

**Rol:** Facturador

**Historia de Usuario:**
> Como facturador, quiero emitir facturas de venta para formalizar el ingreso y generar cartera.

**Criterios de Aceptación:**
- La factura queda ligada al cliente, pedido y detalle
- Con saldo pendiente y estado documental
- Generación automática de cuenta por cobrar

**Tablas:** facturas, factura_detalle, cuentas_cobrar

**Lógica de Negocio:**
- Factura puede vincularse a pedido
- Actualización automática de inventario
- Estados: Pendiente, Parcial, Cancelada, Anulada

---

## HU-F1-VTA-003: Recibos de Caja

**Rol:** Analista de cartera

**Historia de Usuario:**
> Como analista, quiero registrar recibos de caja aplicados a facturas para actualizar el saldo de los clientes.

**Criterios de Aceptación:**
- El recibo puede aplicarse parcial o totalmente
- Disminuye el saldo en cuentas por cobrar

**Tablas:** recibos_caja, recibo_detalle, cuentas_cobrar

**Lógica de Negocio:**
- Un recibo puede aplicarse a múltiples facturas
- Si saldo = 0, cambia estado a "Cancelada"

---

## HU-F1-TES-001: Gestión de Cajas

**Rol:** Cajero

**Historia de Usuario:**
> Como cajero, quiero abrir, operar y cerrar una caja para controlar los ingresos y egresos diarios.

**Criterios de Aceptación:**
- La caja registra apertura, movimientos y saldo resultante
- Por usuario responsable

**Tablas:** cajas, aperturas_caja, movimientos_caja

**Lógica de Negocio:**
- Solo una apertura por caja a la vez
- Saldo actual = saldo inicial + ingresos - egresos
- Solo ingreso O egreso (no ambos)

---

## HU-F1-TES-002: Movimientos Bancarios y Conciliación

**Rol:** Tesorero

**Historia de Usuario:**
> Como tesorero, quiero registrar movimientos bancarios y conciliaciones para controlar los saldos de cuentas bancarias.

**Criterios de Aceptación:**
- Cada movimiento queda ligado a una cuenta bancaria
- Puede marcarse como conciliado

**Tablas:** bancos, cuentas_bancarias, movimientos_bancarios, conciliaciones_bancarias

**Lógica de Negocio:**
- Saldo actual se actualiza automáticamente
- Un movimiento es débito O crédito (no ambos)

---

## HU-F1-CON-001: Comprobantes Contables

**Rol:** Contador

**Historia de Usuario:**
> Como contador, quiero generar comprobantes contables para reflejar el impacto financiero de la operación.

**Criterios de Aceptación:**
- El comprobante valida débitos y créditos, fecha contable, período
- Trazabilidad al documento origen

**Tablas:** plan_cuentas, centros_costo, periodos_contables, comprobantes, comprobante_detalle

**Lógica de Negocio:**
- Total débitos debe ser igual a total créditos
- Fecha contable debe estar en período abierto
- Soporte para cuentas jerárquicas

---

## Tablas de Fase 1

### Core y Seguridad
- empresas
- sedes
- usuarios
- roles
- usuario_roles
- permisos
- rol_permisos
- modulos
- configuracion_empresa
- parametros_sistema
- auditoria_log
- archivos
- notificaciones

### Parametrización y Terceros
- listas
- lista_items
- terceros
- terceros_contactos
- terceros_bancos
- bancos

### Inventario y Compras
- categorias
- productos
- unidades_medida
- producto_unidades
- bodegas
- inventario_sede
- movimientos_inventario
- traslado_inventario
- traslado_inventario_detalle
- ordenes_compra
- orden_compra_detalle
- facturas_proveedor
- factura_proveedor_detalle
- devoluciones_compra
- devolucion_compra_detalle

### Ventas, Cartera y Tesorería
- cotizaciones
- cotizacion_detalle
- pedidos
- pedido_detalle
- facturas
- factura_detalle
- devoluciones_venta
- devolucion_venta_detalle
- cuentas_cobrar
- recibos_caja
- recibo_detalle
- cajas
- aperturas_caja
- movimientos_caja
- cuentas_bancarias
- movimientos_bancarios
- conciliaciones_bancarias
- cuentas_pagar
- egresos
- egreso_detalle

### Contabilidad
- plan_cuentas
- centros_costo
- periodos_contables
- comprobantes
- comprobante_detalle
