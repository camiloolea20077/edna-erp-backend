# FASE 3 - WORKFLOW Y AUTOMATIZACIÓN

## Descripción
Controlar aprobaciones, estados, reglas y tareas para evitar procesos manuales dispersos.

## Módulos Cubiertos
- Workflow, aprobaciones y reglas

---

## HU-F3-WKF-001: Definición de Workflows

**Rol:** Administrador funcional

**Historia de Usuario:**
> Como administrador funcional, quiero definir workflows por tipo de documento para controlar su ciclo de aprobación.

**Criterios de Aceptación:**
- El workflow permite pasos ordenados, roles responsables y condiciones de avance

**Tablas:** workflows, workflow_pasos, workflow_condiciones, workflow_asignaciones

**Lógica de Negocio:**
- Pasos secuenciales
- Aprobación por rol o usuario específico
- Condiciones determinan si avanza o no

---

## HU-F3-WKF-002: Aprobación de Documentos

**Rol:** Aprobador

**Historia de Usuario:**
> Como aprobador, quiero aprobar o rechazar documentos pendientes para asegurar control sobre operaciones sensibles.

**Criterios de Aceptación:**
- La decisión queda registrada con usuario, fecha, comentario y paso del workflow

**Tablas:** aprobaciones_documento, historial_estados_documento

**Lógica de Negocio:**
- Estados: Pendiente, Aprobado, Rechazado
- Historial completo de cambios de estado

---

## HU-F3-WKF-003: Historial de Estados

**Rol:** Usuario operativo

**Historia de Usuario:**
> Como usuario, quiero consultar el historial de estados de un documento para entender su trazabilidad.

**Criterios de Aceptación:**
- Cada cambio de estado conserva estado anterior, nuevo estado, usuario y fecha

**Tablas:** historial_estados_documento

**Lógica de Negocio:**
- Trazabilidad completa de cambios

---

## HU-F3-WKF-004: Reglas de Negocio

**Rol:** Administrador funcional

**Historia de Usuario:**
> Como administrador, quiero parametrizar reglas de negocio para automatizar validaciones y eventos del sistema.

**Criterios de Aceptación:**
- Las reglas pueden asociarse a un módulo, evento y condición con estado activo

**Tablas:** reglas_negocio, eventos_sistema

**Lógica de Negocio:**
- before/after events en operaciones CRUD
- Condiciones y acciones configurables

---

## HU-F3-WKF-005: Tareas Pendientes

**Rol:** Usuario final

**Historia de Usuario:**
> Como usuario, quiero recibir tareas pendientes derivadas de aprobaciones o procesos automáticos para no perder seguimiento.

**Criterios de Aceptación:**
- Las tareas muestran prioridad, responsable, vencimiento y vínculo al documento

**Tablas:** tareas_pendientes

**Lógica de Negocio:**
- Estados: Pendiente, En proceso, Completada, Cancelada
- Prioridades: baja, media, alta
- Vínculo a documento origen

---

## Tablas de Fase 3
- workflows
- workflow_pasos
- workflow_condiciones
- workflow_asignaciones
- aprobaciones_documento
- historial_estados_documento
- tareas_pendientes
- reglas_negocio
- eventos_sistema
