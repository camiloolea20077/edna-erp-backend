# FASE 5 - ANALÍTICA NATIVA

## Descripción
Convertir la operación en información accionable mediante indicadores, metas, alertas y tableros dentro del ERP.

## Módulos Cubiertos
- Indicadores y tableros

---

## HU-F5-ANA-001: Indicadores y Metas

**Rol:** Gerente financiero

**Historia de Usuario:**
> Como gerente financiero, quiero definir indicadores y metas para medir el desempeño del negocio.

**Criterios de Aceptación:**
- Cada indicador puede tener meta, periodicidad, responsable y estado activo

**Tablas:** indicadores, metas_indicador

**Lógica de Negocio:**
- Sentido: mayor es mejor o menor es mejor
- Configuración de fórmulas
- Metas por período

---

## HU-F5-ANA-002: Tableros y Widgets

**Rol:** Gerencia

**Historia de Usuario:**
> Como gerencia, quiero visualizar tableros con widgets por proceso para tomar decisiones sin depender de herramientas externas.

**Criterios de Aceptación:**
- Un tablero agrupa widgets con filtros por empresa, sede, período o módulo

**Tablas:** tableros, tablero_widgets

**Lógica de Negocio:**
- Widgets configurables
- Posicionamiento flexible
- Tipos de visualización: gráficos, tablas, indicadores

---

## HU-F5-ANA-003: Snapshots de KPIs

**Rol:** Controller

**Historia de Usuario:**
> Como controller, quiero almacenar snapshots históricos de KPI para analizar tendencias en el tiempo.

**Criterios de Aceptación:**
- Los snapshots guardan fecha de corte, indicador, valor y contexto de cálculo

**Tablas:** snapshots_kpi

**Lógica de Negocio:**
- Histórico de valores
- Análisis de tendencias
- Contexto configurable

---

## HU-F5-ANA-004: Alertas de Indicadores

**Rol:** Gerente de área

**Historia de Usuario:**
> Como gerente de área, quiero recibir alertas cuando un indicador se desvíe de su meta para reaccionar oportunamente.

**Criterios de Aceptación:**
- La alerta se dispara según regla, umbral y período de evaluación

**Tablas:** alertas_indicador, indicadores

**Lógica de Negocio:**
- Configuración de umbrales
- Notificaciones automáticas
- Estados: activa, inactiva

---

## Tablas de Fase 5
- indicadores
- metas_indicador
- alertas_indicador
- snapshots_kpi
- tableros
- tablero_widgets
