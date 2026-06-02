---
name: SubTrack Visual Language
colors:
  surface: '#15121b'
  surface-dim: '#15121b'
  surface-bright: '#3b3742'
  surface-container-lowest: '#0f0d15'
  surface-container-low: '#1d1a23'
  surface-container: '#211e27'
  surface-container-high: '#2c2832'
  surface-container-highest: '#37333d'
  on-surface: '#e7e0ed'
  on-surface-variant: '#cbc3d7'
  inverse-surface: '#e7e0ed'
  inverse-on-surface: '#322f39'
  outline: '#958ea0'
  outline-variant: '#494454'
  surface-tint: '#d0bcff'
  primary: '#d0bcff'
  on-primary: '#3c0091'
  primary-container: '#a078ff'
  on-primary-container: '#340080'
  inverse-primary: '#6d3bd7'
  secondary: '#adc6ff'
  on-secondary: '#002e6a'
  secondary-container: '#0566d9'
  on-secondary-container: '#e6ecff'
  tertiary: '#ffb869'
  on-tertiary: '#482900'
  tertiary-container: '#ca801e'
  on-tertiary-container: '#3f2300'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#e9ddff'
  primary-fixed-dim: '#d0bcff'
  on-primary-fixed: '#23005c'
  on-primary-fixed-variant: '#5516be'
  secondary-fixed: '#d8e2ff'
  secondary-fixed-dim: '#adc6ff'
  on-secondary-fixed: '#001a42'
  on-secondary-fixed-variant: '#004395'
  tertiary-fixed: '#ffdcbb'
  tertiary-fixed-dim: '#ffb869'
  on-tertiary-fixed: '#2c1700'
  on-tertiary-fixed-variant: '#673d00'
  background: '#15121b'
  on-background: '#e7e0ed'
  surface-variant: '#37333d'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 40px
    fontWeight: '700'
    lineHeight: 48px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
    letterSpacing: -0.01em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.05em
rounded:
  sm: 0.5rem
  DEFAULT: 1rem
  md: 1.5rem
  lg: 2rem
  xl: 3rem
  full: 9999px
spacing:
  base: 8px
  margin-mobile: 24px
  gutter: 16px
  section-padding: 32px
---

## Brand & Style

The design system is engineered for a high-end fintech experience that feels both technically precise and approachable. It adopts a **Minimalist-Glassmorphic** style, characterized by deep-space surfaces, vibrant accents, and translucent layers.

The aesthetic draws inspiration from modern productivity tools like Linear and Notion, prioritizing clarity and data density while maintaining a premium "dark mode" atmosphere. The emotional goal is to evoke a sense of control, security, and sophisticated financial management. Every interaction should feel fluid, with subtle glowing transitions and soft-depth layering that suggests a physical, glass-like stack of information.

## Colors

The palette is optimized for OLED displays, utilizing a deep charcoal-black foundation to minimize eye strain and maximize the vibrance of the accent gradients.

- **Foundations:** The primary background is a rich `#0F1115`. Interactive surfaces and cards use `#1A1D24` to create a clear visual hierarchy through tonal layering.
- **Accents:** A professional "Electric Indigo to Azure" gradient is the core brand identifier, used for primary actions and highlights.
- **Functional:** Secondary text is rendered in `#9CA3AF` (Soft Gray) to ensure high-contrast headers remain the focal point. Alerts use high-saturation reds and oranges, but should be used sparingly to maintain the "calm" tech-focused aesthetic.

## Typography

This design system uses **Inter** exclusively to achieve a clean, systematic, and utilitarian feel that mirrors modern enterprise-grade software.

- **Headers:** Large, bold headers utilize negative letter-spacing (`-0.02em`) to feel tighter and more impactful on mobile screens. 
- **Hierarchy:** Use `display-lg` for subscription totals and primary dashboard greetings. Use `label-sm` with increased letter-spacing for category headers and "all-caps" secondary metadata.
- **Readability:** Body text maintains a generous line-height to ensure financial data is easy to scan at a glance.

## Layout & Spacing

The layout philosophy follows a **Fluid Grid** model with a heavy emphasis on "Safe Area" margins.

- **Rhythm:** An 8px base unit governs all spatial relationships. 
- **Margins:** A generous 24px horizontal margin is enforced on mobile devices to provide "breathing room" and prevent the UI from feeling cramped against the hardware edges.
- **Containment:** Content is grouped into cards that span the full width of the safe area. 
- **Mobile Patterns:** Use Edge-to-Edge layouts for hero sections, while functional tools (like filters or add-new forms) must utilize **Bottom Sheets** for ergonomic thumb-reach.

## Elevation & Depth

Depth is conveyed through **Glassmorphism** and **Tonal Stacking** rather than traditional drop shadows.

- **The Stack:** Level 0 is the background. Level 1 is the primary card surface (`#1A1D24`). Level 2 consists of floating action buttons and modal sheets.
- **Glass Effects:** Top-level navigation bars and bottom sheets should use a `backdrop-filter: blur(20px)` with a 10% white tint to create a frosted-glass appearance.
- **Subtle Outlines:** Every card and button should have a 1px inner border (stroke) at 10-15% opacity to define the shape against the dark background.
- **Glows:** Primary CTA buttons utilize a soft, 20px blur outer glow that inherits the primary gradient colors, creating a "pulsing" luminescent effect.

## Shapes

The shape language is defined by large, friendly radii that contrast with the technical typography.

- **Cards:** Use the maximum defined roundedness (24px to 28px) for primary containers to create a soft, modern Android feel.
- **Inputs & Buttons:** Maintain consistent high-radius corners to ensure the UI feels unified.
- **Icons:** Use "rounded" variant icon sets (e.g., Lucide or Phosphor) with a 2px stroke weight to match the corner treatment of the UI containers.

## Components

- **Primary Button:** Gradient fill (Purple to Blue), 16px vertical padding, 24px radius. Includes a subtle glow effect (`box-shadow: 0 10px 20px -5px rgba(139, 92, 246, 0.3)`).
- **Glass Cards:** Background `#1A1D24` at 80% opacity with a 20px blur. 1px solid border at `#FFFFFF10`.
- **Subscription List Item:** Features a prominent brand icon on the left, primary text in white, and the price in a bold `body-lg` weight on the right.
- **Bottom Sheets:** 32px top-corner radius, translucent background, and a subtle "handle" indicator at the top center.
- **Input Fields:** Darker surface than the background (`#000000` or deep gray), 16px radius, with a 2px primary gradient border that appears only on focus.
- **Status Chips:** Small, pill-shaped indicators for "Active," "Paused," or "Due." Use low-opacity background tints of the status color with high-contrast text.