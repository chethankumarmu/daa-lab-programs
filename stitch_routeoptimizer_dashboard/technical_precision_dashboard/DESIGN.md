---
name: Technical Precision Dashboard
colors:
  surface: '#0e1417'
  surface-dim: '#0e1417'
  surface-bright: '#333a3d'
  surface-container-lowest: '#080f11'
  surface-container-low: '#161d1f'
  surface-container: '#1a2123'
  surface-container-high: '#242b2d'
  surface-container-highest: '#2f3638'
  on-surface: '#dde4e6'
  on-surface-variant: '#bbc9ce'
  inverse-surface: '#dde4e6'
  inverse-on-surface: '#2a3234'
  outline: '#859398'
  outline-variant: '#3c494d'
  surface-tint: '#00d9ff'
  primary: '#afecff'
  on-primary: '#003641'
  primary-container: '#00d9ff'
  on-primary-container: '#005b6c'
  inverse-primary: '#00687b'
  secondary: '#d2bbff'
  on-secondary: '#3f008e'
  secondary-container: '#6001d1'
  on-secondary-container: '#c9aeff'
  tertiary: '#ffdeaa'
  on-tertiary: '#422d00'
  tertiary-container: '#ffbb2a'
  on-tertiary-container: '#6e4d00'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#aeecff'
  primary-fixed-dim: '#00d9ff'
  on-primary-fixed: '#001f26'
  on-primary-fixed-variant: '#004e5d'
  secondary-fixed: '#eaddff'
  secondary-fixed-dim: '#d2bbff'
  on-secondary-fixed: '#25005a'
  on-secondary-fixed-variant: '#5a00c6'
  tertiary-fixed: '#ffdea9'
  tertiary-fixed-dim: '#febb29'
  on-tertiary-fixed: '#271900'
  on-tertiary-fixed-variant: '#5e4100'
  background: '#0e1417'
  on-background: '#dde4e6'
  surface-variant: '#2f3638'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: '1.2'
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: '1.4'
  body-base:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: '1.6'
  metric-lg:
    fontFamily: JetBrains Mono
    fontSize: 24px
    fontWeight: '600'
    lineHeight: '1.1'
    letterSpacing: -0.05em
  metric-sm:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: '500'
    lineHeight: '1.0'
  label-caps:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '700'
    lineHeight: '1.0'
    letterSpacing: 0.08em
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  unit: 4px
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 40px
  gutter: 16px
  panel-width-collapsed: 64px
  panel-width-expanded: 280px
---

## Brand & Style

The design system is engineered for high-stakes routing environments where clarity and data density are paramount. The brand personality is **Technical, Authoritative, and Precise**, evoking the feeling of a mission control center. It targets network engineers and system architects who require immediate visual feedback from complex datasets.

The aesthetic follows a **Modern Minimalist** approach fused with **Data-Driven Brutalism**. It prioritizes high-contrast legibility over decorative flourishes. Visual interest is generated through the rhythmic repetition of data modules and the strategic use of vibrant, functional color against a monochromatic, deep-charcoal foundation. The emotional response is one of calm control amidst high-velocity information flow.

## Colors

The palette for this design system is built on a "Dark Slate" foundation to minimize eye strain during long monitoring sessions. The background system uses three distinct tiers of charcoal to establish hierarchy without relying on shadows.

- **Primary Cyan (#00d9ff)** is the "Action" color, used for active routing paths, primary buttons, and critical focus states.
- **Secondary Purple (#7c3aed)** represents logical groupings, secondary data streams, or non-critical interactive elements.
- **Functional Colors** (Green, Amber, Red) are reserved strictly for status communication—System Health, Warnings, and Critical Failures—to ensure they "pop" against the muted background.
- **Neutral Tones** utilize Light Gray and Slate to ensure text remains crisp and readable at small scales.

## Typography

This design system utilizes a dual-font strategy. **Inter** serves as the UI workhorse, providing exceptional readability for navigation, labels, and instructional text. Its neutral profile stays out of the way of the data.

**JetBrains Mono** is employed for all quantitative values, IP addresses, and performance metrics. The monospaced nature ensures that numbers do not "jump" during real-time updates and maintains vertical alignment in data tables. Small-caps are used for secondary labels to create a distinct visual texture that separates metadata from primary content.

## Layout & Spacing

The layout utilizes a **Fluid Grid** system designed to maximize screen real estate. The dashboard is divided into three primary zones:
1.  **Global Navigation:** A collapsible left side-panel that can shrink to an icon-only rail to prioritize the workspace.
2.  **The Stage:** A central area usually occupied by the interactive map or primary routing visualization.
3.  **Contextual Panels:** A tabbed bottom panel for logs/events and an optional right-side panel for detailed node inspection.

Spacing follows a strict 4px baseline grid. Internal component padding is kept tight (8px-12px) to maintain high data density, while external margins between major modules are larger (16px) to define clear structural boundaries.

## Elevation & Depth

In this design system, depth is communicated through **Tonal Layering** and **Ghost Borders** rather than traditional shadows. 

- **Level 0 (Base):** Deep Charcoal (#0f1419) for the furthest background layer (e.g., the map canvas background).
- **Level 1 (Surface):** Secondary Charcoal (#1a1f26) for persistent UI elements like sidebars and headers.
- **Level 2 (Module):** Tertiary Charcoal (#252d38) for cards and active containers.

To further define edges, a 1px solid border using a low-opacity version of the text color (or the primary cyan for active states) is applied to all cards and panels. This "Technical Outline" style reinforces the precision-engineered aesthetic.

## Shapes

The design system employs a **Soft (0.25rem)** roundedness approach. This subtle rounding prevents the UI from feeling overly aggressive or dated while maintaining the "engineered" feel of technical software. 

- **Primary Components:** (Buttons, Inputs, Cards) use a 4px radius.
- **Status Indicators:** Performance bars and small tags use a "Pill" (full radius) to distinguish them from structural containers.
- **Map Markers:** Circular icons to contrast against the predominantly rectangular grid.

## Components

### Interactive Elements
- **Buttons:** High-contrast fills for primary actions using Cyan. Secondary actions use the Ghost style (Border-only) with JetBrains Mono text.
- **Inputs:** Dark backgrounds with subtle 1px borders that glow Cyan on focus. Errors are indicated by a 2px Red bottom border.
- **Collapsible Panels:** Smooth CSS transitions for width/height changes. Use "Chevron" iconography for state indication.

### Data Displays
- **Metric Cards:** Feature a JetBrains Mono "Power Stat" at the top-left, a sparkline chart in the center, and a percentage change label at the bottom.
- **Performance Bars:** Horizontal gauges within tables. The background is a dark track, with the fill color determined by the value (Green for >80%, Amber for 50-80%, Red for <50%).
- **Data Tables:** Minimalist styling with no vertical lines. Hover states highlight the entire row in a slightly lighter charcoal (#252d38).

### Map UI
- **Nodes:** Geometric shapes representing different hardware classes.
- **Paths:** Vector lines with varying thicknesses based on bandwidth capacity. Active routing paths use a Cyan pulse animation.