# FASE 2 - CUMPLIMIENTO, PERSONAS Y CONTROL

## Descripción
Extender el núcleo con cumplimiento tributario y laboral colombiano, control presupuestal y gestión de activos.

## Módulos Cubiertos
- Tributario Colombia
- Talento humano, contratación y SST
- Nómina, activos fijos y presupuesto

---

## HU-F2-TRI-001: Parametrización de Impuestos y Retenciones

**Rol:** Contador tributario

**Historia de Usuario:**
> Como contador tributario, quiero parametrizar impuestos y retenciones para aplicarlos según la naturaleza de la transacción.

**Criterios de Aceptación:**
- Los conceptos tributarios tienen tipo, porcentaje, base mínima
- Cuenta contable asociada

**Tablas:** impuestos, retenciones

**Lógica de Negocio:**
- Impuestos globales compartidos, de empresa específicos
- Porcentaje puede ser 0 para exentos
- Base mínima aplica para retenciones

---

## HU-F2-TRI-002: Responsabilidades Fiscales de Terceros

**Rol:** Analista fiscal

**Historia de Usuario:**
> Como analista fiscal, quiero asignar responsabilidades tributarias a los terceros para calcular correctamente impuestos y retenciones.

**Criterios de Aceptación:**
- Un tercero puede tener varias responsabilidades con vigencia y estado activo

**Tablas:** responsabilidades_fiscales, terceros_responsabilidades_fiscales

**Lógica de Negocio:**
- Un tercero puede tener múltiples responsabilidades
- Vigencia permite historias de cambios

---

## HU-F2-TRI-003: Impuestos y Retenciones en Facturas

**Rol:** Facturador

**Historia de Usuario:**
> Como facturador, quiero que la factura guarde el detalle de impuestos y retenciones para soportar el cálculo tributario.

**Criterios de Aceptación:**
- La factura almacena bases, porcentajes y valores discriminados por concepto

**Tablas:** factura_impuestos, factura_retenciones, factura_proveedor_retenciones

**Lógica de Negocio:**
- Cálculo automático según responsabilidad del cliente
- Puede haber múltiples impuestos por factura

---

## HU-F2-TH-001: Gestión de Empleados

**Rol:** Analista de talento humano

**Historia de Usuario:**
> Como analista, quiero crear empleados a partir de terceros para consolidar su información laboral.

**Criterios de Aceptación:**
- El empleado queda ligado a cargo, sede, afiliaciones y código interno sin duplicidad

**Tablas:** empleados, terceros, cargos, tipos_contrato

**Lógica de Negocio:**
- Código de empleado único por empresa
- Vinculación a tercero (datos personales)
- Afiliaciones a seguridad social

---

## HU-F2-TH-002: Contratos Laborales

**Rol:** Coordinador de contratación

**Historia de Usuario:**
> Como coordinador, quiero registrar contratos por empleado para controlar vigencia, salario y estado contractual.

**Criterios de Aceptación:**
- Cada contrato almacena fechas, tipo, salario base, periodicidad de pago y estado

**Tablas:** contratos_empleado, tipos_contrato

**Lógica de Negocio:**
- Un empleado puede tener múltiples contratos (histórico)
- Contrato activo es el vigente
- Fecha fin null = contrato indefinido

---

## HU-F2-TH-003: Novedades de Nómina

**Rol:** Auxiliar de nómina

**Historia de Usuario:**
> Como auxiliar, quiero registrar novedades laborales para que impacten la liquidación de nómina.

**Criterios de Aceptación:**
- La novedad puede tener rango de fechas, valor, tipo y marcar si afecta nómina

**Tablas:** novedades_empleado

**Lógica de Negocio:**
- Tipos: horas extra, bonificaciones, deducciones, etc
- Afecta nómina indica si entra en cálculo

---

## HU-F2-TH-004: Perfiles de Cargo y Riesgos

**Rol:** Responsable SST

**Historia de Usuario:**
> Como responsable SST, quiero definir perfiles de cargo y riesgos asociados para soportar cumplimiento ocupacional.

**Criterios de Aceptación:**
- Cada perfil de cargo puede tener múltiples factores de riesgo y nivel asociado

**Tablas:** perfiles_cargo, factores_riesgo, perfil_cargo_riesgos

**Lógica de Negocio:**
- Clasificación de riesgos según tabla legal
- Niveles: bajo, medio, alto, crítico

---

## HU-F2-TH-005: Exámenes Ocupacionales

**Rol:** Médico ocupacional

**Historia de Usuario:**
> Como médico ocupacional, quiero registrar exámenes del empleado para mantener trazabilidad de aptitud y seguimiento.

**Criterios de Aceptación:**
- Los exámenes se clasifican por tipo y quedan ligados al empleado con fecha y resultado

**Tablas:** examenes_ocupacionales, empleado_examenes_ocupacionales

**Lógica de Negocio:**
- Tipos: ingreso, periódico, retiro
- Resultados: Apto, No Apto, Apto con restricciones

---

## HU-F2-TH-006: Dotación e Incidentes

**Rol:** Responsable SST

**Historia de Usuario:**
> Como responsable SST, quiero registrar entregas de dotación y reportes de incidentes para control preventivo.

**Criterios de Aceptación:**
- La dotación y los incidentes quedan asociados al empleado, fecha y observaciones

**Tablas:** dotacion, dotacion_empleado, incidentes_accidentes_trabajo

**Lógica de Negocio:**
- Seguimiento de dotación entregada
- Registro de incidentes laborales
- Reporte a ARL obligatorio

---

## HU-F2-NOM-001: Liquidación de Nómina

**Rol:** Analista de nómina

**Historia de Usuario:**
> Como analista, quiero liquidar la nómina por período para calcular devengos, deducciones y neto a pagar.

**Criterios de Aceptación:**
- La nómina se genera por empleado y período con detalle por concepto

**Tablas:** periodos_nomina, nominas, nomina_detalle, conceptos_nomina

**Lógica de Negocio:**
- Períodos: semanal, quincenal, mensual
- Conceptos con fórmulas configurables
- Cálculo automático: eps, pension, libranzas

---

## HU-F2-NOM-002: Contabilización de Nómina

**Rol:** Contador

**Historia de Usuario:**
> Como contador, quiero que la nómina tenga trazabilidad al costo y luego pueda integrarse a contabilidad.

**Criterios de Aceptación:**
- La liquidación conserva su detalle por concepto y empleado para posterior contabilización

**Tablas:** nominas, nomina_detalle, comprobantes

**Lógica de Negocio:**
- Generación automática de comprobante contable
- Detalle por cuenta contable configurada en concepto

---

## HU-F2-ACT-001: Gestión de Activos Fijos

**Rol:** Auxiliar de activos fijos

**Historia de Usuario:**
> Como auxiliar, quiero registrar activos y su depreciación para controlar su valor en libros.

**Criterios de Aceptación:**
- El activo guarda fecha de compra, vida útil, cuentas contables y depreciaciones periódicas

**Tablas:** activos, depreciaciones

**Lógica de Negocio:**
- Cálculo depreciación línea recta
- Valor en libros = valor compra - depreciación acumulada
- Vida útil en años

---

## HU-F2-ACT-002: Mantenimiento de Activos

**Rol:** Jefe administrativo

**Historia de Usuario:**
> Como jefe administrativo, quiero registrar mantenimientos de activos para controlar costo y estado.

**Criterios de Aceptación:**
- Cada mantenimiento se asocia al activo, tercero ejecutor, fecha y costo

**Tablas:** mantenimiento_activos

**Lógica de Negocio:**
- Tipos: preventivo, correctivo
- Estados: programado, ejecutado, cancelado

---

## HU-F2-PRE-001: Gestión de Presupuestos

**Rol:** Director financiero

**Historia de Usuario:**
> Como director financiero, quiero crear presupuestos por centro de costo y cuenta para comparar planeado vs ejecutado.

**Criterios de Aceptación:**
- El presupuesto soporta versiones, detalle mensual y ejecución ligada a contabilidad

**Tablas:** presupuestos, presupuesto_detalle, ejecucion_presupuestal

**Lógica de Negocio:**
- Versiones para modificaciones
- Comparación real vs presupuestado
- Por centro de costo y cuenta

---

## Tablas de Fase 2

### Tributario Colombia
- responsabilidades_fiscales
- impuestos
- retenciones
- terceros_responsabilidades_fiscales
- factura_impuestos
- factura_retenciones
- factura_proveedor_retenciones

### Talento Humano, Contratación y SST
- tipos_contrato
- cargos
- empleados
- contratos_empleado
- novedades_empleado
- perfiles_cargo
- factores_riesgo
- perfil_cargo_riesgos
- examenes_ocupacionales
- empleado_examenes_ocupacionales
- dotacion
- dotacion_empleado
- incidentes_accidentes_trabajo
- aseguradoras
- eps
- fondos_pension
- arl
- cajas_compensacion

### Nómina, Activos Fijos y Presupuesto
- conceptos_nomina
- periodos_nomina
- nominas
- nomina_detalle
- activos
- depreciaciones
- mantenimiento_activos
- presupuestos
- presupuesto_detalle
- ejecucion_presupuestal
