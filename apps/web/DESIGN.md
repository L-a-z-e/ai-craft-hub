# Design System Specification: The Technical Atelier

## 1. Overview & Creative North Star: "The Digital Curator"
This design system moves beyond the standard "SaaS Dashboard" aesthetic to create a space that feels like a high-end workshop for digital artisans. The **Creative North Star** is "The Digital Curator"—a philosophy that treats AI harnesses not as mere files, but as precision instruments.

To achieve the "GitHub meets Notion" personality, we eschew rigid, boxy layouts in favor of **Intentional Asymmetry** and **Tonal Depth**. By utilizing wide horizontal breathing room (the 1280px max-width) and a collapsible sidebar, we prioritize the "Canvas" feel. We break the "template" look by using exaggerated typographic scales and overlapping surface layers that suggest a sophisticated, multi-dimensional workspace rather than a flat webpage.

---

## 2. Color & Surface Philosophy
The palette is rooted in deep, nocturnal navies, punctuated by electric technical accents. However, the soul of this system lies in how we manage light and transparency.

### The "No-Line" Rule
**Borders are a last resort.** To create a premium, editorial feel, designers are prohibited from using 1px solid borders to define major sections. Instead, boundaries must be defined through:
- **Background Color Shifts:** Use `surface-container-low` for secondary content sitting on a `surface` background.
- **Negative Space:** Use the 8px grid (specifically steps `8`, `12`, and `16`) to create structural "gutters" that define regions.

### Surface Hierarchy & Nesting
Think of the UI as layers of frosted obsidian. Use the `surface-container` tiers to establish importance:
- **Level 0 (`surface` / `#0b1326`):** The base canvas.
- **Level 1 (`surface-container-low`):** Large structural areas like the sidebar or secondary panels.
- **Level 2 (`surface-container-highest`):** High-interaction cards or active workspaces.
*Nesting Principle:* Always place a higher-tier container inside a lower-tier one to create a natural "lift" without the clutter of shadows.

### The "Glass & Gradient" Rule
For floating elements (modals, dropdowns, tooltips), use **Glassmorphism**. Apply `surface-variant` at 60% opacity with a `20px` backdrop-blur. 
*Signature Polish:* Primary CTAs should not be flat blue. Use a linear gradient from `primary` (#adc6ff) to `primary-container` (#4d8eff) at a 135-degree angle to provide a "metallic" technical sheen.

---

## 3. Typography: The Editorial Engineer
We pair the Swiss-style clarity of **Inter** with the precision of **JetBrains Mono** to bridge the gap between "Approachable" and "Developer-focused."

- **Display & Headlines:** Use `display-lg` and `headline-lg` with tight letter-spacing (-0.02em). These are your "Editorial" anchors. 
- **The Technical Monospace:** Use `JetBrains Mono` for all metadata, version numbers, and code snippets. It should always appear in `label-md` or `body-sm` to feel like "fine print" on a technical schematic.
- **Korean Support:** Use `Noto Sans KR` as the fallback, ensuring font-weight is balanced to match Inter’s visual density (usually 400 for Regular, 600 for Semibold).

---

## 4. Elevation & Depth: Tonal Layering
Traditional shadows are replaced by "Ambient Occlusion" and "Luminous Elevation."

- **The Layering Principle:** Depth is achieved by stacking. A `surface-container-lowest` card placed on a `surface-container-high` section creates an "indented" look, perfect for code editors or input areas.
- **Ambient Shadows:** For floating components like Modals (`xl` radius), use an extra-diffused shadow: `0px 20px 40px rgba(0, 0, 0, 0.4)`. The shadow should feel like a soft glow rather than a harsh drop.
- **The "Ghost Border" Fallback:** If a container requires a border for accessibility, use `outline-variant` at **15% opacity**. It should be felt, not seen.
- **Backdrop Blurs:** Any element with `xl` or `lg` roundedness that sits "above" the main content must utilize a backdrop blur to integrate with the deep navy background.

---

## 5. Components: The Crafted Primitive

### Buttons
- **Primary:** Gradient fill (`primary` to `primary-container`), 8px radius, white text (`on-primary`). 
- **Secondary:** Outlined with `outline-variant` (20% opacity). On hover, transition to a subtle `surface-bright` fill.
- **Tertiary (Ghost):** No container. Use `primary` text color. Reserved for low-emphasis actions like "Cancel" or "Docs."

### Inputs (The Signature Harness)
- **Floating Label:** Labels use `label-md`. When focused, the bottom border emphasizes with a 2px `accent` (#3B82F6) line.
- **Micro-Copy:** Use `JetBrains Mono` for helper text to reinforce the technical nature of the hub.

### Cards & Lists
- **The No-Divider Rule:** Explicitly forbid 1px horizontal lines between list items. Use 12px of vertical padding (`spacing.3`) and a subtle background hover state (`surface-container-high`) to separate items.
- **Harness Cards:** 12px radius. Use `surface-container-low`. On hover, shift background to `surface-container-highest` and apply a "Ghost Border."

### Specialized Components
- **The "Harness" Badge:** A small, mono-spaced chip using `secondary` (Emerald) background at 10% opacity with `secondary` text. Used for status indicators (e.g., "Active," "Verified").
- **Code Preview:** A nested `surface-container-lowest` block within cards to showcase prompt logic using JetBrains Mono.

---

## 6. Do's and Don'ts

### Do:
- **Do** use asymmetrical margins to create focal points for important AI metadata.
- **Do** lean on typography size differences rather than color changes to show hierarchy.
- **Do** use `8px` and `16px` spacing consistently to maintain the "Notion-like" rhythm.

### Don't:
- **Don't** use pure black (#000000) for shadows; use a dark navy tint to keep the "Deep Navy" atmosphere.
- **Don't** use 100% opaque borders. They break the "Glass" illusion of the system.
- **Don't** use Inter for code or technical values; JetBrains Mono is the voice of the machine in this system.
- **Don't** use standard "Success/Error" red and green at full saturation. Use the muted Material tokens (`error_container`, `secondary_container`) to keep the "Professional" tone.