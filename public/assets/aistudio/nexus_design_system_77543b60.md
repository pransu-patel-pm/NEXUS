---
name: "Nexus — Design System"
description: "Material 3 design system for Nexus, a verified-skill portfolio, team formation, and mentorship Android app for Indian college and early-career students."
---

## Overview

Nexus is a verified-skill portfolio, team formation, and mentorship app for Indian college and early-career students. The interface balances **Corporate / Modern** Material 3 clarity with warm, grounded academic craft: crisp Deep Indigo trust anchors, energetic Saffron/Marigold streak highlights, and Mint Green verification signals set against a Warm Off-White canvas.

Cultural motifs remain subtle, modern, and festival-neutral:
- Thin geometric rangoli-inspired dot-lattice lines serve as section dividers.
- Soft 12% opacity marigold-to-indigo linear gradients accent level-up headers and portfolio banners.
- Clean geometric kolam/symmetry line-art anchors empty states without clichés or religious/festival imagery.

## Colors

Deep Indigo (`#283593`) establishes trust for primary actions, active navigation, and team formation CTAs. Saffron/Marigold (`#F59E0B`) celebrates streaks, level badges, and peer ratings. Mint Green (`#10B981`) is reserved strictly for verified-skill checks, auto-logged portfolio tags, privacy shields, and completed states.

```yaml
colors:
  heatmap-3: "#10B981"
  light:
    primary: "#283593"
    on-primary: "#FFFFFF"
    primary-container: "#E8EAF6"
    on-primary-container: "#1A237E"
    secondary: "#F59E0B"
    on-secondary: "#1A1D2E"
    secondary-container: "#FEF3C7"
    on-secondary-container: "#1A1D2E"
    background: "#FAF8F5"
    on-background: "#1A1D2E"
    surface: "#FFFFFF"
    on-surface: "#1A1D2E"
    surface-variant: "#EFECE6"
    on-surface-variant: "#5A607A"
    success: "#10B981"
    on-success: "#052E22"
    success-container: "#D1FAE5"
    on-success-container: "#064E3B"
    error: "#DC2626"
    on-error: "#FFFFFF"
    text-primary: "#1A1D2E"
    text-secondary: "#5A607A"
    outline: "#DDD8CE"
    heatmap-0: "#EFECE6"
    heatmap-1: "#C6F6D5"
    heatmap-2: "#6EE7B7"
    heatmap-4: "#047857"
  dark:
    primary: "#7986CB"
    on-primary: "#0F1642"
    primary-container: "#1E2558"
    on-primary-container: "#E8EAF6"
    secondary: "#FBBF24"
    on-secondary: "#1A1D2E"
    secondary-container: "#452B06"
    on-secondary-container: "#FEF3C7"
    background: "#101322"
    on-background: "#F4F3EF"
    surface: "#181C30"
    on-surface: "#F4F3EF"
    surface-variant: "#242942"
    on-surface-variant: "#A4ABC4"
    success: "#34D399"
    on-success: "#052E22"
    success-container: "#064E3B"
    on-success-container: "#D1FAE5"
    error: "#F87171"
    on-error: "#450A0A"
    text-primary: "#F4F3EF"
    text-secondary: "#A4ABC4"
    outline: "#2E3452"
    heatmap-0: "#242942"
    heatmap-1: "#064E3B"
    heatmap-2: "#047857"
    heatmap-4: "#34D399"
```

## Typography

**Plus Jakarta Sans** (SemiBold, Bold) anchors display titles, screen headers, and card headings. **Inter** (Regular, Medium, SemiBold) handles UI labels, body copy, metadata, and tabular counters.

Icons: Material Symbols Rounded

```yaml
typography:
  headline-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg-mobile:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.15px
  title-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
  title-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
  title-sm:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
  body-md:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 21px
  body-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 18px
  label-lg:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
  label-md:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
  label-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 14px
```

## Layout & Spacing

Mobile-first Android Material 3 fluid layout (`390px` viewport). Screens use `16px` horizontal padding (`page-margin`) and `12px` vertical/grid card gaps (`card-gap`), with `80px` bottom clearance when a persistent bottom navigation bar or composer bar is present.

```yaml
spacing:
  xs: 4px
  sm: 8px
  card-gap: 12px
  page-margin: 16px
  lg: 20px
  xl: 24px
  section: 32px
```

## Elevation & Depth

Cards sit on `#FFFFFF` (`light-surface`) against `#FAF8F5` (`light-background`) using crisp `1px` warm borders (`light-outline`) and subtle ambient shadows (`0 1px 3px rgba(26, 29, 46, 0.05)`) rather than heavy drop shadows. Bottom sheets and floating action buttons use elevated surface contrast and clean Material 3 scrims.

## Shapes

Material 3 rounded geometry: `16px` (`lg`) for cards and bottom-sheet top corners, `12px` (`md`) for buttons, inputs, and skill/filter chips, `3px` (`heatmap`) for 52-week contribution heatmap cells, and `9999px` (`full`) for avatars, status pills, and navigation indicators.

```yaml
rounded:
  heatmap: 3px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Interactions feel crisp and encouraging. State changes on chips, checkboxes, and tab toggles resolve in `120ms`; bottom sheets and collapsible task groups animate with Material 3 standard decelerate easing.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone**: Confident, warm, encouraging, plain-spoken English with light Indian-English warmth (e.g., `"Nice work shipping that!"`, `"Ready to team up?"`). Never use cliché slang.
- **Capitalization**: Sentence case for body copy and descriptions; Title Case for screen titles, navigation tabs, and primary button labels.
- **Action Labels**: Specific verb phrases (`"Request to Join"`, `"Submit Anonymous Rating"`, `"Request Mentorship"`).
- **Empty States**: Paired with clean geometric kolam line-art, plain explanation, and one clear next action.
- **Privacy & Trust**: Never display phone numbers or email addresses in team chat or peer-review flows; reinforce anonymity and E2E encryption with mint shield indicators.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
