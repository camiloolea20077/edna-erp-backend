# FASE 6 - PROYECTOS Y PLANEACIÓN AVANZADA

## Descripción
Gestionar proyectos, órdenes de trabajo y ejecución detallada de recursos sobre iniciativas de negocio.

## Módulos Cubiertos
- Proyectos, costos y cronogramas

---

## HU-F6-PRO-001: Gestión de Proyectos

**Rol:** Director de proyectos

**Historia de Usuario:**
> Como director de proyectos, quiero crear proyectos con presupuesto y cronograma para controlar alcance, tiempo y costo.

**Criterios de Aceptación:**
- El proyecto puede asociar presupuesto, responsables, fechas y estado

**Tablas:** proyectos, proyecto_presupuesto, cronogramas

**Lógica de Negocio:**
- Estados de proyecto: planning, en_ejecucion, completado, cancelado
- Presupuestación por año
- Cronograma con fechas inicio/fin

---

## HU-F6-PRO-002: Órdenes de Trabajo

**Rol:** Coordinador operativo

**Historia de Usuario:**
> Como coordinador, quiero emitir órdenes de trabajo ligadas a proyectos para ejecutar actividades controladas.

**Criterios de Aceptación:**
- La orden de trabajo registra responsable, fechas, prioridad y estado operativo

**Tablas:** ordenes_trabajo, proyectos

**Lógica de Negocio:**
- Estados: pendiente, en_proceso, completada, cancelada
- Prioridades: baja, media, alta, urgente
- Vinculación a proyecto

---

## HU-F6-PRO-003: Costos y Ejecución de Proyectos

**Rol:** Controller de proyecto

**Historia de Usuario:**
> Como controller, quiero registrar costos y ejecución del proyecto para comparar planeado versus real.

**Criterios de Aceptación:**
- Los costos y la ejecución quedan vinculados al proyecto, periodo y centro de costo cuando aplique

**Tablas:** costos_proyecto, proyecto_ejecucion

**Lógica de Negocio:**
- Comparación planeado vs real
- Ejecución por período
- Centro de costo opcional

---

## HU-F6-PRO-004: Avance Integral de Proyectos

**Rol:** Gerente general

**Historia de Usuario:**
> Como gerente general, quiero visualizar el avance integral de los proyectos para medir cumplimiento y rentabilidad.

**Criterios de Aceptación:**
- El sistema consolida cronograma, presupuesto, ejecución y costos por proyecto

**Lógica de Negocio:**
- Dashboard consolidado de proyectos
- Comparación planeado vs real
- Rentabilidad por proyecto

---

## Tablas de Fase 6
- proyectos
- proyecto_presupuesto
- proyecto_ejecucion
- ordenes_trabajo
- costos_proyecto
- cronogramas
