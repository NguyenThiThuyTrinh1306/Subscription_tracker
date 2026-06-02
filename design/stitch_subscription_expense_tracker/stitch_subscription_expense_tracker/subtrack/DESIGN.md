---
name: SubTrack
colors:
  surface: '#151218'
  surface-dim: '#151218'
  surface-bright: '#3b383e'
  surface-container-lowest: '#100d12'
  surface-container-low: '#1d1a20'
  surface-container: '#211e24'
  surface-container-high: '#2c292f'
  surface-container-highest: '#37333a'
  on-surface: '#e7e0e8'
  on-surface-variant: '#ccc3d1'
  inverse-surface: '#e7e0e8'
  inverse-on-surface: '#322f35'
  outline: '#968e9a'
  outline-variant: '#4a454f'
  surface-tint: '#d9b9ff'
  primary: '#d9b9ff'
  on-primary: '#3f1f65'
  primary-container: '#a481ce'
  on-primary-container: '#38175e'
  inverse-primary: '#6f4f97'
  secondary: '#d1c0e3'
  on-secondary: '#372b47'
  secondary-container: '#534663'
  on-secondary-container: '#c6b5d8'
  tertiary: '#cfcb61'
  on-tertiary: '#333200'
  tertiary-container: '#b3af49'
  on-tertiary-container: '#434100'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#eedbff'
  primary-fixed-dim: '#d9b9ff'
  on-primary-fixed: '#29044f'
  on-primary-fixed-variant: '#56377d'
  secondary-fixed: '#eedcff'
  secondary-fixed-dim: '#d1c0e3'
  on-secondary-fixed: '#221631'
  on-secondary-fixed-variant: '#4e415e'
  tertiary-fixed: '#ece77a'
  tertiary-fixed-dim: '#cfcb61'
  on-tertiary-fixed: '#1e1d00'
  on-tertiary-fixed-variant: '#4b4900'
  background: '#151218'
  on-background: '#e7e0e8'
  surface-variant: '#37333a'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '700'
    lineHeight: 56px
    letterSpacing: -0.04em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  unit: 4px
  container-padding-mobile: 20px
  container-padding-desktop: 32px
  gutter: 16px
  stack-sm: 8px
  stack-md: 16px
  stack-lg: 24px
  section-gap: 48px
---

## Brand & Style
The design system is engineered for a premium fintech experience centered on subscription management. It evokes a sense of "precision-calm"—a technical, highly organized environment that reduces the cognitive load of tracking recurring expenses. 

The aesthetic is a fusion of **Minimalism** and **Glassmorphism**, now updated with a more sophisticated, muted color palette. The interface relies on a dusty, mid-tone charcoal canvas where content is elevated through translucent glass layers and refined, low-saturation gradients. Every interaction feels intentional, professional, and understated.

## Colors
The palette shifts away from high-vibrancy into a sophisticated, desaturated "Dusty Dark" mode to emphasize professional utility.

- **Primary Canvas:** A muted, warm neutral gray (#7A757C) serves as the foundation.
- **Surface Elevation:** Card components and containers use a tonal shift toward slate-purple (#807191) to create depth.
- **Brand Gradient:** A refined, low-saturation purple gradient is reserved for primary actions and progress indicators.
- **Typography:** High-contrast off-white is utilized for headers, while a desaturated neutral tone is used for body copy to maintain a sophisticated contrast ratio.
- **Status:** Muted Gold (#C2BE56) is used for cautionary states (e.g., upcoming bills), providing a more subtle and "expensive" alternative to standard orange.

## Typography
This design system utilizes **Inter** exclusively to achieve a systematic, utilitarian, yet modern feel. 

Hierarchy is established through aggressive weight scaling rather than just size. Headlines should feel "heavy" and grounded, utilizing negative letter-spacing to create a tight, editorial look. Body text is kept clean with generous line height to ensure readability of financial data. Label styles are used for metadata and secondary navigation elements, often employing higher weights at smaller sizes for legibility.

## Layout & Spacing
The system follows a strict **8px soft grid** (with 4px increments for micro-adjustments). 

- **Mobile:** A single-column fluid layout with 20px side margins. Cards span the full width of the safe area.
- **Desktop/Tablet:** A 12-column fixed grid with a max-width of 1200px. Content is centered with 24px gutters.
- **Philosophy:** Negative space is used as a structural tool. Avoid dividers where spacing can clearly delineate sections. Group related financial information into cohesive "modules" using vertical stack spacing.

## Elevation & Depth
Depth is communicated through **Glassmorphism** and subtle tonal shifts rather than heavy shadows.

- **Surface Layers:** Elevated surfaces use the `#807191` background with a subtle `1px` inner border (stroke) at 15% white opacity to simulate a glass edge.
- **Backdrop Blur:** Modal overlays and navigation bars should use a `20px` to `40px` backdrop blur with a 60% opacity fill of the neutral surface color.
- **Shadows:** Use "Ambient Shadows" sparingly—extra-soft blurs with very low opacity (e.g., `box-shadow: 0 12px 24px rgba(0,0,0,0.2)`).
- **Z-Index Strategy:** Flat (Background) → Raised (Cards) → Floating (Modals/FABs) → Overlay (Tooltips/Toasts).

## Shapes
The shape language is defined by a "Soft Geometric" approach, moving away from ultra-organic forms toward more structured precision.

- **Primary Radius:** All main card components and containers use an `8px` (0.5rem) corner radius to create a professional, organized feel.
- **Secondary Radius:** Smaller UI elements like buttons and input fields use a `4px` radius.
- **Interactive States:** Hover or active states maintain the soft-rectilinear silhouette to ensure the UI feels consistent and intentional.

## Components

### Buttons
- **Primary:** Filled with the primary purple (#8968B2). Text is bold white. 4px corner radius.
- **Secondary:** Transparent background with a 1px border of the secondary color (40% opacity).
- **Ghost:** No background or border, used for low-priority actions.

### Cards (Subscription Items)
Cards are the heart of the design system. They feature an 8px radius, the `#807191` surface color, and a subtle glass-edge stroke. They should include space for a service icon on the left, followed by title and price.

### Inputs
Fields use a darkened neutral background with a `4px` radius. On focus, the border transitions to a 1px solid primary purple (#8968B2). Placeholder text uses the muted neutral secondary color.

### Chips & Tags
Soft-rectilinear (not pill-shaped) elements with a 4px radius used for categories. They use a low-opacity version of the tertiary gold (#C2BE56).

### Progress Bars
Used for "Monthly Budget Used" metrics. A background track of the neutral base with a primary purple fill, featuring soft rounded caps.

### List Items
Minimalist rows with no dividers. Use vertical spacing (16px) to separate items. Interaction is indicated by a subtle background highlight (15% white).