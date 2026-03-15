# ERP Colombia Premium - Índice de Historias de Usuario

## Archivos por Fase

| Fase | Archivo | Descripción |
|------|---------|-------------|
| Todas las HU | `HISTORIAS_USUARIO_COMPLETAS.md` | Archivo maestro con todas las HU |
| Fase 1 | `FASE_1_Nucleo_Operativo.md` | Núcleo operativo del ERP |
| Fase 2 | `FASE_2_Cumplimiento_Personas_Control.md` | Cumplimiento tributario y laboral |
| Fase 3 | `FASE_3_Workflow_Automatizacion.md` | Workflow y automatización |
| Fase 4 | `FASE_4_Gestion_Documental.md` | Gestión documental |
| Fase 5 | `FASE_5_Analitica_Nativa.md` | Analítica y tableros |
| Fase 6 | `FASE_6_Proyectos_Planeacion.md` | Proyectos y planeación |

---

## Resumen de Fases

### Fase 1 - Núcleo Operativo (12 HU)
- HU-F1-CORE-001 a HU-F1-CORE-004: Core y seguridad
- HU-F1-TER-001 a HU-F1-TER-002: Parametrización y terceros
- HU-F1-INV-001 a HU-F1-INV-005: Inventario y compras
- HU-F1-VTA-001 a HU-F1-VTA-003: Ventas y cartera
- HU-F1-TES-001 a HU-F1-TES-002: Tesorería
- HU-F1-CON-001: Contabilidad

### Fase 2 - Cumplimiento, Personas y Control (10 HU)
- HU-F2-TRI-001 a HU-F2-TRI-003: Tributario Colombia
- HU-F2-TH-001 a HU-F2-TH-006: Talento humano y SST
- HU-F2-NOM-001 a HU-F2-NOM-002: Nómina
- HU-F2-ACT-001 a HU-F2-ACT-002: Activos fijos
- HU-F2-PRE-001: Presupuesto

### Fase 3 - Workflow y Automatización (5 HU)
- HU-F3-WKF-001 a HU-F3-WKF-005

### Fase 4 - Gestión Documental (4 HU)
- HU-F4-DOC-001 a HU-F4-DOC-004

### Fase 5 - Analítica Nativa (4 HU)
- HU-F5-ANA-001 a HU-F5-ANA-004

### Fase 6 - Proyectos y Planeación (4 HU)
- HU-F6-PRO-001 a HU-F6-PRO-004

---

## Distribución de HU por Fase

```
Fase 1: ████████████████████ 29 HU
Fase 2: ████████████ 12 HU
Fase 3: █████ 5 HU
Fase 4: ████ 4 HU
Fase 5: ████ 4 HU
Fase 6: ████ 4 HU
-----------------------------------
Total: 58 HU
```

---

## Contenido de Cada HU

Cada historia de usuario incluye:

1. **Código de referencia** - Identificador único
2. **Rol** - Quién solicita o ejecuta
3. **Historia de usuario** - Formato "Como... quiero... para..."
4. **Criterios de aceptación** - Requisitos verificables
5. **Tablas relacionadas** - Estructura de datos affected
6. **Lógica de negocio** - Reglas y validaciones
7. **Campos detallados** - Tipos, requerimientos, descripciones

---

## Convenciones Utilizadas

### Estados
- `activo`: 1 = activo, 0 = inactivo
- Soft delete mediante `deleted_at`

### Tipos de datos
- BIGSERIAL: Primary key autoincremental
- VARCHAR(n): Cadena de texto
- NUMERIC(p,s): Número con precisión
- DATE: Fecha sin hora
- TIMESTAMP: Fecha con hora
- JSONB: JSON binario
- SMALLINT: Entero pequeño (2 bytes)

### Convenciones SQL
- FK: Foreign Key
- PK: Primary Key
- unique: Valor único en la tabla
- NOT NULL: Campo obligatorio
