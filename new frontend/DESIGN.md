---
name: Monochromatic Obsidian
colors:
  surface: '#121414'
  surface-dim: '#121414'
  surface-bright: '#37393a'
  surface-container-lowest: '#0c0f0f'
  surface-container-low: '#1a1c1c'
  surface-container: '#1e2020'
  surface-container-high: '#282a2b'
  surface-container-highest: '#333535'
  on-surface: '#e2e2e2'
  on-surface-variant: '#c4c7c7'
  inverse-surface: '#e2e2e2'
  inverse-on-surface: '#2f3131'
  outline: '#8e9192'
  outline-variant: '#444748'
  surface-tint: '#c8c6c5'
  primary: '#c8c6c5'
  on-primary: '#313030'
  primary-container: '#121212'
  on-primary-container: '#7e7d7d'
  inverse-primary: '#5f5e5e'
  secondary: '#c8c6c5'
  on-secondary: '#303030'
  secondary-container: '#474746'
  on-secondary-container: '#b7b5b4'
  tertiary: '#cac6c3'
  on-tertiary: '#32302f'
  tertiary-container: '#131211'
  on-tertiary-container: '#807d7b'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#e5e2e1'
  primary-fixed-dim: '#c8c6c5'
  on-primary-fixed: '#1c1b1b'
  on-primary-fixed-variant: '#474646'
  secondary-fixed: '#e5e2e1'
  secondary-fixed-dim: '#c8c6c5'
  on-secondary-fixed: '#1b1b1c'
  on-secondary-fixed-variant: '#474746'
  tertiary-fixed: '#e6e1df'
  tertiary-fixed-dim: '#cac6c3'
  on-tertiary-fixed: '#1c1b1a'
  on-tertiary-fixed-variant: '#484645'
  background: '#121414'
  on-background: '#e2e2e2'
  surface-variant: '#333535'
typography:
  h1:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '600'
    lineHeight: '1.1'
    letterSpacing: -0.04em
  h2:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: '1.2'
    letterSpacing: -0.03em
  h3:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '500'
    lineHeight: '1.3'
    letterSpacing: -0.02em
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: '1.6'
    letterSpacing: -0.01em
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: '1.6'
    letterSpacing: '0'
  label-caps:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '700'
    lineHeight: '1.0'
    letterSpacing: 0.1em
  caption:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '400'
    lineHeight: '1.4'
    letterSpacing: '0'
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
  xl: 48px
  xxl: 80px
  gutter: 24px
  margin: 40px
---

## Brand & Style

The design system is rooted in the concept of "Stealth Luxury." It targets a high-end audience that values discretion, precision, and quiet confidence. The brand personality is architectural, stoic, and uncompromisingly modern.

The design style is a hybrid of **Minimalism** and **Tactile Depth**. By removing all accent colors, the interface relies entirely on the interplay of light, shadow, and material finish. It mimics physical obsidian—matte surfaces that catch light only at the edges. The emotional response is one of calm focus and professional exclusivity. There are no "loud" elements; hierarchy is earned through luminosity and structural layering rather than hue.

## Colors

This design system utilizes a strictly monochromatic palette. The absence of color shifts the user's cognitive load toward content and structure.

- **Deepest Base (#0A0A0A):** Reserved for the furthest background layer, creating a vacuum of space.
- **Matte Obsidian (#121212):** The primary surface color for large containers.
- **Elevated Gray (#1E1E1E):** Used for interactive components and cards to pull them toward the viewer.
- **Luminous White (#FFFFFF):** Used sparingly for high-priority typography.
- **Zero Accents:** No semantic colors (red/green/blue) are permitted. Status is conveyed through iconography, stroke weight, or luminosity shifts (e.g., a "success" state is a brighter white or a thicker border rather than green).

## Typography

The design system uses **Inter** exclusively to maintain a utilitarian yet sophisticated aesthetic. 

Hierarchy is achieved through drastic weight and value changes. Headlines use tight tracking and heavy weights to feel like solid objects. Body text is set with generous line height for readability against the dark background. Use `label-caps` for secondary navigation or metadata to create a rhythmic, structured feel. Since there is no color, use `text_muted` (#717171) for secondary information and `text_high_contrast` (#FFFFFF) for primary actions.

## Layout & Spacing

The design system employs a **Fixed Grid** model with an 8-column or 12-column structure depending on the screen size. The philosophy is "Negative Space as Luxury." 

Layouts should feel expansive, with large margins (`xxl`) used to separate distinct content groups. Components should never feel crowded; the lack of color requires ample whitespace (or "blackspace") to allow the eye to distinguish between different functional areas. Use the 4px base unit for micro-adjustments within components.

## Elevation & Depth

In a monochromatic world, depth is the primary way to communicate interactivity. 

- **Tonal Layering:** Surfaces "rise" by becoming lighter. A card on the background (#0A0A0A) should be #121212. A dropdown menu on that card should be #1E1E1E.
- **Edge Highlights:** Instead of drop shadows, use 1px inner borders (top and left edges) with a low-opacity white (e.g., `rgba(255,255,255,0.1)`) to simulate light hitting a sharp edge. 
- **Inner Glows:** For active states, use a subtle inner shadow or a "bloom" effect rather than an outer shadow to maintain the stealth aesthetic.
- **Texture:** Use very fine grain overlays (2-3% opacity) on base surfaces to give the "matte" feel and prevent banding on OLED screens.

## Shapes

The shape language is "Soft-Technical." Elements use a **Soft (0.25rem)** corner radius to remain professional and sharp, avoiding the playfulness of larger curves. 

Larger containers (Cards) can use `rounded-lg` (0.5rem), but buttons and inputs must remain strictly at 0.25rem. This creates a structural, architectural feel that aligns with the obsidian theme.

## Components

- **Buttons:** Primary buttons are Solid White (#FFFFFF) with Black text. Secondary buttons are Ghost-style with a #2A2A2A border and White text. Hover states for secondary buttons involve a subtle increase in border luminosity to #4A4A4A.
- **Chips:** Small, #1E1E1E background with `label-caps` typography. They should look like embossed plastic.
- **Inputs:** Darker than the background (#0A0A0A) with a #2A2A2A bottom border only. On focus, the bottom border transitions to #FFFFFF.
- **Lists:** Separated by thin, 1px lines of #1E1E1E. No icons unless necessary; use indentation and typography to define hierarchy.
- **Cards:** No shadows. Use a 1px border of #2A2A2A and a background of #121212. 
- **Checkboxes/Radios:** Square for both. When checked, the box is filled with White and contains a Black checkmark.
- **Glass Overlays:** For modals, use a backdrop-filter blur (20px) with a 60% opacity of #0A0A0A to maintain the focus on the modal's "physical" presence.