# Figma → Vaadin one-shot spec

This document is the contract for translating a Figma design into pixel-accurate Vaadin Flow (Java) views in this project. When a `/goal` references this file, the agent must follow every rule below without deviation.

## Mindset

Screenshot similarity is **not** the success metric — visual similarity at thumbnail scale hides 20px geometry errors. **Element-coordinate parity is the success metric.** The screenshot is only the final sanity check after the measurement diff is already clean.

## Before you start

1. Call `mcp__plugin_figma_figma__get_metadata` on the target node. List every top-level frame with its **name, frame id, width, and height**. Present this list to the user and pause before doing anything else — do not begin implementing until the list is on the screen.
2. Read `pom.xml` and state the Vaadin version. Confirm whether `MasterDetailLayout`, `AppLayout` sections, `Card`, and other layout primitives are available in that version by calling `mcp__Vaadin__get_components_by_version`. Do not assume.

## Workflow

Each step is a **hard gate** — do not skip, do not reorder.

### Step A — Theme (once for the whole design)

Invoke `/figma-to-lumo-theme`. All tokens (colors, typography, radii, spacing, shadows, component sizes) land in `styles.css` against Lumo CSS variables. Before moving on, verify that the following tokens are set (when present in Figma):

- `--vaadin-input-field-height`
- `--vaadin-button-height`
- The side-nav / drawer background token
- `--lumo-font-family` and the full font-size scale
- `--lumo-primary-color` and its `*-10pct` / `*-text-color` variants
- `--lumo-border-radius-m` and `--lumo-border-radius-l`

### Step B — For each frame, in order

#### B1. Download every asset

Call `get_design_context` for the frame. Extract every `imageRef`, every `svg`, every icon, and every logo instance. `curl` each one into `src/main/resources/META-INF/resources/images/<view>/`.

**Never** recreate a logo, icon, or illustration from CSS primitives, gradients, or Unicode characters. If the frame references an `"ACME logo"` instance, you download the ACME logo SVG — you do not draw a square with a border.

#### B2. Pick the right Vaadin layout primitive

Identify the frame's primary layout pattern and search Vaadin docs (`mcp__Vaadin__search_vaadin_docs`) for the built-in component that matches. Use it.

| Figma pattern | Use |
| --- | --- |
| Master-detail screen | `MasterDetailLayout` |
| App shell with drawer | `AppLayout` with named sections |
| KPI / info tile | `Card` with header/content/footer slots |
| Form | `FormLayout` with responsive steps |
| Toolbar | `HorizontalLayout` with `flex-grow`, **not** raw `Div` |
| Tab strip | `Tabs` + `TabSheet` |
| Side navigation | `SideNav` with `SideNavItem` |

**Do not** build custom CSS-grid containers when a Vaadin layout component exists. If you genuinely need custom layout, state why in one sentence before writing it.

#### B3. Scaffold via the skill

Invoke `/figma-to-vaadin` to scaffold the view. **Do not hand-author the view structure.** If the skill output is wrong, iterate inside the skill — do not bypass it by rewriting from scratch.

#### B4. Zero inline styles in view classes

View Java classes contain **no** `getStyle().set(...)` calls. Every visual adjustment lives in `styles.css` against a class name that the view assigns. This is non-negotiable — if you find yourself reaching for `getStyle`, stop and put it in CSS.

#### B5. Verification — measurement, not eyeballing

1. Start the app on localhost. Resize the browser to the frame's exact `width × height` (from the list in "Before you start").
2. Before measuring, wait for **all three**: `networkidle`, `document.fonts.ready`, and removal of `<vaadin-dev-tools>` from the DOM.
3. For every top-level element in the frame (use the node tree from `get_metadata`), extract its bounding box via `page.evaluate(() => el.getBoundingClientRect())`. Compare to the Figma `x / y / width / height` for that node.
4. Any `|Δx|`, `|Δy|`, `|Δwidth|`, `|Δheight|` **> 4px** is a defect. List every defect, fix them, re-measure. Loop until clean.

#### B6. Verification — text content

Every text node string in the Figma frame must appear **verbatim** in `document.body.innerText`. Run this check via `page.evaluate` and list any missing strings. Quotes, special characters, and spaces must match.

#### B7. Mark complete only after B5 + B6 pass

Only after B5 and B6 are clean, capture the final comparison screenshot (full-page, cropped to frame dimensions) and mark the view complete. Premature "looks close enough" completion is the single biggest failure mode — do not do it.

## Acceptance criteria

- Every frame returned by `get_metadata` is implemented as a Vaadin view at the same pixel dimensions as the Figma frame.
- Every asset (logo, icon, image, illustration) is a real file downloaded from Figma. No hand-drawn substitutes.
- View Java classes contain **zero** inline styles. Every visual rule lives in `styles.css` against Lumo CSS variables or scoped classes.
- The bounding-box diff in B5 passes (≤ 4px on every top-level element) for every frame before that frame is marked complete.
- Every text string from the Figma frame is present verbatim in the rendered DOM.
- Theme tokens live in the Lumo theme — no per-view color, spacing, typography, or radius overrides.
- Built-in Vaadin layout components are preferred over custom CSS; any custom layout has a one-sentence justification in code or PR description.

## Failure modes to avoid (lessons from prior runs)

- **Hand-drawing the logo** instead of downloading the SVG → wrong app icon in the top-left.
- **Picking `VaadinIcon.*` from memory** instead of fetching actual icon SVGs from the frame → nav icons render with default color, not the spec's color.
- **Building toolbars as raw `Div` with `border-bottom`** → stray horizontal lines under KPI values.
- **Custom CSS grid for master-detail** instead of `MasterDetailLayout` → grid height doesn't propagate, content overflows or collapses.
- **Unconstrained `DatePicker` widths inside a fixed-width sidebar** → date-range fields overflow.
- **Inline `getStyle().set(...)` for buttons** → height escapes `--vaadin-button-height` and ends up the default 36px instead of the spec's 48px.
- **Marking a view "done" on visual similarity at thumbnail scale** → 20px geometry errors ship.
