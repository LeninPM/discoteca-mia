---
name: "Mia Club Chosica — Sistema de Diseño"
description: "Sistema de diseño nocturno, sobrio y de alta legibilidad para la aplicación web interna del personal de Mia Club Chosica."
---

## Overview

**Mia Club Chosica** es la plataforma operativa interna utilizada por el personal de la discoteca (encargados de reservas, cajeros, bartenders, seguridad y administradores) en computadoras de escritorio durante turnos nocturnos prolongados.

El sistema adopta un estilo **Nocturno Sobrio de Alto Contraste**: parte de un negro profundo (`#050505`) que evita el deslumbramiento en cabina o barra, combinado con superficies neutras oscuras (`#121212` y `#1C1B1B`) que jerarquizan los formularios y paneles sin saturar la vista. El rojo institucional **Rojo Mia (`#DD010B`)** se reserva estrictamente para acciones principales y estados activos; el **Rosado (`#F25AAE`)** aporta acentos secundarios sutiles en detalles de interfaz; y el **Amarillo (`#FFDE00`)** queda restringido exclusivamente a avisos importantes. Todo el texto principal es blanco puro o gris neutro claro para garantizar lectura inmediata sin fatiga visual.

## Colors

La paleta mantiene los colores exactos de la identidad de Mia Chosica sobre superficies oscuras calibradas para turnos largos:

- **Fondo Negro (`#050505`) y Superficies:** El lienzo base es `#050505`, con contenedores elevados en `#121212` (`surface-container`) y `#1C1B1B` (`surface-container-high`) para separar tarjetas y campos sin depender de sombras pesadas.
- **Rojo Mia (`#DD010B`):** Color principal (`primary`) para botones de acción primaria, indicadores de foco y elementos activos.
- **Rosado (`#F25AAE`):** Color secundario (`secondary`) para detalles sutiles, enlaces de apoyo y acentos puntuales.
- **Amarillo (`#FFDE00`):** Reservado exclusivamente para avisos importantes (`warning`).
- **Texto Blanco (`#FFFFFF`) y Neutros:** Texto principal en blanco puro (`#FFFFFF`) y etiquetas secundarias en `#ADABAA` para mantener contraste WCAG AA.

```yaml
colors:
  fondo-negro: "#050505"
  rojo-mia: "#DD010B"
  rosado-mia: "#F25AAE"
  amarillo-aviso: "#FFDE00"
  primary: "#DD010B"
  primary-hover: "#C00008"
  on-primary: "#FFFFFF"
  secondary: "#F25AAE"
  on-secondary: "#050505"
  surface: "#050505"
  surface-container: "#121212"
  surface-container-high: "#1C1B1B"
  surface-container-highest: "#313030"
  on-surface: "#FFFFFF"
  on-surface-muted: "#ADABAA"
  outline: "#474646"
  outline-variant: "#313030"
  error: "#FF5449"
  on-error: "#050505"
  error-container: "#410002"
  on-error-container: "#FFDAD6"
  success: "#34D399"
  on-success: "#050505"
  success-container: "#052E16"
  on-success-container: "#DCFCE7"
  warning: "#FFDE00"
  on-warning: "#050505"
  warning-container: "#211B00"
  on-warning-container: "#FFF1B9"
```

## Typography

Se utiliza una dupla tipográfica moderna y técnica pensada para lectura sostenida en pantallas de escritorio: **Mulish** en titulares para proyectar carácter geométrico y firmeza, e **Instrument Sans** en formularios, etiquetas y mensajes del sistema por su apertura de ojo y claridad en español. **Spline Sans Mono** se reserva para códigos o datos tabulares.

```yaml
typography:
  display-lg:
    fontFamily: "Mulish"
    fontSize: 36px
    fontWeight: 800
    lineHeight: 44px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Mulish"
    fontSize: 28px
    fontWeight: 800
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Mulish"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Mulish"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

El sistema está optimizado para **computadoras de escritorio** (`1280px+`) con un modelo de cuadrícula centrada para flujos de autenticación y cuadrícula fluida de 12 columnas para módulos operativos. Usa una escala estricta de **4px / 8px** para mantener alineación precisa entre campos, botones y avisos.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 48px
  page-margin: 32px
```

## Elevation & Depth

En entornos nocturnos, la profundidad se construye mediante **capas tonales y bordes sutiles** en lugar de sombras difusas o brillos neón. El fondo `#050505` actúa como plano base, la tarjeta principal se eleva a `#121212` con un borde nítido de `1px` en `#313030` (`outline-variant`), y los campos de entrada usan `#1C1B1B` con borde `#474646` (`outline`) que cambia a `#DD010B` al enfocar. No se usa desenfoque de vidrio (`backdrop-blur`) ni halos decorativos.

## Shapes

Geometría sobria y funcional con esquinas moderadamente redondeadas: `8px` (`DEFAULT`) para campos de texto, botones y alertas; `12px` (`md`) para tarjetas y contenedores de formulario; y `9999px` (`full`) únicamente para avatares o insignias circulares.

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

Las transiciones son rápidas y discretas para no ralentizar la operación en caja o puerta. Los cambios de estado en botones y campos ocurren en `120ms`, mientras que la aparición de mensajes de estado o paneles usa `200ms` con desaceleración suave.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

Todo el contenido de la interfaz se redacta en **español claro, directo y profesional**, sin jerga innecesaria ni anglicismos evitables.

- **Tono:** Sobrio, operativo y preciso.
- **Mayúsculas:** Tipo oración (*Sentence case*) en títulos, etiquetas y botones (por ejemplo, `"Iniciar sesión"`, `"¿Olvidaste tu contraseña?"`).
- **Mensajes de estado:** Breves y accionables, acompañados siempre de icono y texto legible (`"Credenciales incorrectas"`, `"Bienvenido usuario"`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Alert** → `@components/alert.html` — `alert-info`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
