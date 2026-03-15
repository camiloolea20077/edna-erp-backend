# FASE 4 - GESTIÓN DOCUMENTAL

## Descripción
Vincular soportes y expedientes a las operaciones para garantizar evidencia, control de versiones y trazabilidad jurídica.

## Módulos Cubiertos
- Documentos, expedientes y firmas

---

## HU-F4-DOC-001: Tipos de Documentos

**Rol:** Analista documental

**Historia de Usuario:**
> Como analista documental, quiero clasificar tipos de documentos para estandarizar expedientes y soportes.

**Criterios de Aceptación:**
- Cada tipo define la entidad a la que aplica, vigencia y obligatoriedad si se requiere

**Tablas:** documentos_tipo

**Lógica de Negocio:**
- Configuración de obligatoriedad
- Vigencia configurable por tipo

---

## HU-F4-DOC-002: Adjuntar Documentos a Entidades

**Rol:** Usuario operativo

**Historia de Usuario:**
> Como usuario, quiero adjuntar soportes a un documento de negocio para respaldar la transacción.

**Criterios de Aceptación:**
- El soporte queda vinculado a la entidad, registro, tipo de documento y archivo físico

**Tablas:** documentos_entidad, archivos

**Lógica de Negocio:**
- Vinculación a cualquier entidad del sistema
- Almacenamiento de archivos con hash

---

## HU-F4-DOC-003: Expedientes

**Rol:** Gestor documental

**Historia de Usuario:**
> Como gestor documental, quiero administrar expedientes por empleado, tercero o proceso para centralizar la documentación.

**Criterios de Aceptación:**
- El expediente agrupa documentos y permite consultar historial de versiones

**Tablas:** expedientes, expediente_documentos, versiones_documento

**Lógica de Negocio:**
- Agrupación por entidad
- Control de versiones
- Historial de modificaciones

---

## HU-F4-DOC-004: Firmas Documentales

**Rol:** Aprobador

**Historia de Usuario:**
> Como aprobador, quiero registrar firmas documentales para dejar evidencia formal de aceptación o validación.

**Criterios de Aceptación:**
- La firma queda asociada al documento, firmante, fecha y versión firmada

**Tablas:** firmas_documentales, versiones_documento

**Lógica de Negocio:**
- Tipos: electrónica, manuscrita, digital
- Hash para validar integridad

---

## Tablas de Fase 4
- documentos_tipo
- documentos_entidad
- archivos
- expedientes
- expediente_documentos
- versiones_documento
- firmas_documentales
