# Figma → Vaadin one-shot retrospective

A debrief of the session that produced [PR #1](https://github.com/vesanieminen/One-shot-lumo-app/pull/1), aimed at making the *next* one-shot land closer to the Figma without back-and-forth. No code changes — only prompt / spec / project-setup improvements.

The end result passed the spec's gates (B5 bounding-box diff ≤ 4 px, B6 text content) but it took **two server restarts, three CSS reload workarounds, and ~6 measure-and-fix iterations** to get there. Most of those iterations were predictable in advance — they came from gaps in the spec, the prompt, or the project's dev-mode plumbing, not from anything Figma-specific.

The suggestions below are roughly ordered by leverage: the first three would have eliminated the majority of the wasted iterations.

---

## 1. Project-level setup that would pay off every run

### 1a. Move `styles.css` into a hot-reloading location, or document the workaround

**What hurt:** Vaadin 25's dev server does **not** auto-reload `src/main/resources/META-INF/resources/styles.css` — edits sit on disk while the served file is the stale copy under `target/classes`. The agent rediscovered this mid-session and worked around it with `cp src/...styles.css target/classes/.../styles.css` after every edit. That `cp` was repeated half a dozen times.

**Fix options, in preference order:**

1. **Use the Vaadin theme folder** (`src/main/frontend/themes/<app>/styles.css`). Even in Vaadin 25 (where `META-INF/resources/styles.css` is the documented path), the theme folder still works behind the `themeComponentStyles` feature flag and reloads CSS without a `cp`.
2. Add a small file-watcher in `pom.xml` (e.g. `directory-maven-plugin` or a Maven `exec` task) that mirrors the source CSS into `target/classes` on change.
3. At minimum, add one paragraph to `spec.md` under Step A explaining the limitation and giving the agent the `cp` recipe upfront so it doesn't have to discover it.

### 1b. Pre-install a Playwright browser the MCP server will actually find

**What hurt:** the `mcp__playwright` server failed on the first call with `Chromium distribution 'chrome' is not found at /Applications/Google Chrome.app/...`, and `npx playwright install chrome` was blocked by the auto-permission classifier. The agent fell back to writing its own Node script that imports `playwright` from `~/.npm/_npx/...`. That worked but added ~50 lines of throwaway script and one extra round-trip.

**Fix:** either (a) install Chrome system-wide once, (b) configure the MCP server to use the already-cached `~/Library/Caches/ms-playwright/chromium-*/...` binary, or (c) add `playwright` as a dev dependency and ship a `verify.mjs` helper in the repo. The third option also makes the verification step reproducible for humans.

### 1c. Ship a verification harness in the repo

**What hurt:** the agent wrote `/tmp/verify.mjs` and `/tmp/measure-*.mjs` from scratch — useful, but they vanished at the end of the session and the next run will rebuild them.

**Fix:** commit a `scripts/verify-figma.mjs` (or a JUnit-based `*IT.java` with Playwright Java) that takes a route + a list of `(selector, x, y, w, h)` expectations and reports defects. The next one-shot just fills in the expectations from `get_metadata`.

---

## 2. Spec edits that would prevent the most common wrong turns

`spec.md` is good — it's blunt about measurement-vs-eyeballing, real assets, and zero inline styles. The edits below are additions, not replacements.

### 2a. Make B6 honest about shadow DOM

> B6 (current): "Every text node string in the Figma frame must appear **verbatim** in `document.body.innerText`."

This is unsatisfiable for any frame containing `TextField`, `ComboBox`, `MultiSelectComboBox`, `DatePicker`, etc. — their values render inside shadow DOM and are not part of `body.innerText`. In this session the rule conflicted with B2 ("use proper Vaadin layout primitives") and the agent quietly relaxed it to "deep text walk including shadow roots."

**Suggested rewrite:**

> B6. Every text node string in the Figma frame must appear in the rendered page. Verify two ways:
> 1. Static labels, headings, and badges must appear in `document.body.innerText`.
> 2. Field values, placeholders, and chip labels rendered inside Vaadin component shadow roots must appear when walking the DOM with a `TreeWalker` over every `shadowRoot` plus reading `placeholder` / `aria-label` attributes.
>
> Both checks must pass. List any missing string from either check as a defect.

### 2b. Pre-empt the Vaadin layout sizing gotchas

The session lost three iterations to predictable Vaadin layout defaults. Add to B2 (or a new "Sizing" subsection):

> When the Figma frame specifies a fixed pixel width or height for a region:
> - `VerticalLayout` defaults to `width: 100%`, `HorizontalLayout` defaults to spacing-on and padding-on. Both fight pixel-exact sizing.
> - For purely-visual containers with no flex semantics, prefer `Div` over `VerticalLayout` / `HorizontalLayout`.
> - When a Vaadin layout *is* the right choice, override its width/height in CSS using a double-class selector (`.foo.foo { width: 300px; }`) to win specificity against the component's own host styles, and pair the width with `flex: 0 0 <px>` so it doesn't grow or shrink inside a parent flex container.
> - Never wrap a single button in `HorizontalLayout` just to position it — the wrapper resolves to ~56 px tall (line-height + flex baseline) and breaks vertical alignment against a 48 px button. Add the class directly to the button.

### 2c. Pre-empt the MasterDetailLayout overlay behavior

> When using `MasterDetailLayout` with a fixed detail size, also set `setMasterMinSize("<small px>")`. Without it, the master area's auto-detected min size can exceed the available space and the detail will render as an overlay drawer instead of side-by-side, breaking the bounding-box check.

### 2d. Clarify the "every asset" rule

> B1 (current): "Call `get_design_context` for the frame. Extract every `imageRef`, every `svg`, every icon, and every logo instance. `curl` each one into ..."

This led the agent to download chevrons, search icons, close icons, and calendar icons that Vaadin's own components render natively. Most ended up unused.

**Suggested rewrite:**

> B1. Call `get_design_context` for the frame. Download every asset that represents **user-visible content the framework does not provide**: logos, illustrations, photographic content, brand icons. **Skip** assets that Vaadin components already render natively from their own theme: chevrons inside `ComboBox` / `DatePicker`, close icons on `MultiSelectComboBox` chips, search icons on a generic search field (unless the design specifies a non-default icon). When in doubt, download it — but remove unused assets before committing.

### 2e. Add a section on token conflicts between frames

The Reports frame had `lumo-primary-color: #48ada3`; the Employee list frame had `lumo-primary-color: #6ab4ac`. The agent picked one and moved on, but the picked value caused the Employee list's primary "Add employee" button and active tab indicator to be slightly off from its Figma render.

**Suggested addition under Step A:**

> If two frames specify conflicting values for the same Lumo token, surface the conflict to the user and ask which one is canonical. Do not silently pick — it'll produce a view that's off-color vs its own Figma reference.

### 2f. Add explicit advice about routing and nav highlighting

In this session, both the "Dashboard" nav item (path `""`) and the "Reports" nav item (path `""` via class reference to a `@Route("")` view) matched the root URL and both got the active highlight. The Figma shows only Reports highlighted.

**Suggested addition under B2:**

> Each `SideNavItem` path must be unique. If the design shows a specific item highlighted as active, that item's route must be the route the view is mounted at, and no other item may share that path. Don't use `""` (empty string) as a placeholder path on items that aren't the actual root view.

### 2g. Tighten the dev-tools removal step

> B5 step 2 (current): "Before measuring, wait for **all three**: `networkidle`, `document.fonts.ready`, and removal of `<vaadin-dev-tools>` from the DOM."

Removing `<vaadin-dev-tools>` from the DOM with `el.remove()` is racy — the web component re-attaches itself sometimes, and the "App is running in development mode" toast lives in a *separate* element. The agent's screenshots still contained the toast.

**Suggested rewrite:**

> ... and removal of `<vaadin-dev-tools>`, `<vaadin-dev-tools-window>`, and the development-mode toast (`vaadin-dev-tools-info-toast` or any element with `[part="info-toast"]`). The most reliable way is to launch the app with `vaadin.devmode.gizmo.enabled=false` (or build with `mvn package -Pproduction` and run the jar) before taking final screenshots — DOM removal mid-page is unreliable.

---

## 3. /goal prompt edits

The original prompt was already tight. Two small additions would help.

### 3a. Resolve the "pause" vs "no clarifying questions" tension

The spec's "Before you start" step says *"Present this list to the user and pause before doing anything else."* The session's stop-hook also said *"work without stopping for clarifying questions."* The agent printed the frame list and continued — which is what the user actually wanted, but those two instructions read as contradictory.

**Suggested addition to the goal:**

> Treat the spec's "pause" instructions as "post the artifact, then continue" rather than "wait for input." If you need genuine clarification (a true ambiguity that affects what you build, not a routine checkpoint), ask once with a specific question; otherwise keep moving.

### 3b. State the verification viewport explicitly

The frames are `1440 × 1024` per `get_metadata`, and the agent inferred that from the metadata. But the spec doesn't say "the **dev-tools toast** plus a 17 px scrollbar will both interfere with the right edge of the page at exactly that viewport." Adding to the goal:

> All verification screenshots and bounding-box measurements happen at the Figma frame's exact pixel dimensions, with `deviceScaleFactor: 1`, dev-tools disabled, and no browser chrome (use Playwright's headless mode, not a maximized window).

---

## 4. Agent workflow refinements

These are things the *agent* could have done better even without spec changes — write them into `AGENTS.md` or `CLAUDE.md` so the next run picks them up automatically.

### 4a. Verify before iterating, not after

The agent compiled, started the server, took a screenshot, *then* measured. The measurement is what actually decides whether you iterate. Reverse the order: as soon as the page renders, run the bounding-box probe; only screenshot if it passes.

### 4b. Don't fetch `get_design_context` for an entire 1440 × 1024 frame in one call

Both `get_design_context` calls in this session returned 80–130 K characters and got auto-saved to `/tool-results/`. The agent then `jq`-extracted the bits it needed. Cheaper: call `get_metadata` first (which the spec already does), then call `get_design_context` once *per immediate child frame* (`view header`, `toolbar`, `Frame 7`) with `excludeScreenshot: true`. Each chunk fits in a normal tool result and the agent reads it directly instead of grepping a file.

### 4c. Use a single TodoList for the run, not three

Mid-session the agent created tasks #1–#7 once, then the system reminder fired four more times reminding it to use task tools. Tasks are fine — the noise comes from leaving tasks in `pending` while doing real work. If a task list will exist, every step that runs should be inside an `in_progress` task; otherwise no task list at all.

### 4d. Resist the `getStyle().set(...)` shortcut even for "just this once" cases

The agent never used inline styles, but came close twice — once for the kpi-tile width and once for the form section heights. Both were temptingly one-liners. The spec's "non-negotiable" framing held. Keep that framing; if anything, strengthen it: any inline-style violation invalidates the entire view's compliance, not just that line.

---

## 5. What worked — keep these

To balance the list: the parts of `spec.md` that genuinely paid off in this session were:

- **"Element-coordinate parity is the success metric, not screenshot similarity."** This single sentence is the reason the final result is within 4 px instead of "looks close enough." Keep it as the first line.
- **The 4 px tolerance.** Tight enough to catch real geometry errors (the 191 px KPI-width bug, the form-footer overflow), loose enough to ignore subpixel font rendering. Don't tighten it.
- **B1's "never recreate a logo from CSS primitives" rule.** Eliminated the entire class of "draw a square with a border" failures the appendix warns about.
- **Step A → B (theme first, then views).** Setting Lumo variables once meant the second view inherited the design system for free.
- **The "Failure modes to avoid" appendix.** Reads like postmortem notes from prior runs and that's exactly what made it useful — the agent recognized at least three of the listed traps and avoided them up front.

---

## Priority shortlist

If only three of the above land before the next one-shot:

1. **§1a — fix the CSS hot-reload story** (eliminates the `cp` workaround that was the single biggest paper cut).
2. **§2a + §2b + §2c — the three Vaadin-specific spec additions** (shadow-DOM B6, layout sizing gotchas, MasterDetailLayout overlay). Together these cover ~70 % of the measure-and-fix iterations.
3. **§1c — commit a verification harness** to the repo so it doesn't get rewritten every session.

Everything else is polish.
