# Development catalog fixtures

`seed.json` and the `dev-*` assets are development-only fixtures. They verify the catalog contract, import transaction, localization fallback, asset delivery, and Android integration.

`waterfront-v1.json` is the first curated portrait set. Its six `templates/*/v1/` directories contain a full-size WebP preview, a smaller WebP thumbnail derived from the same image, and a transparent SVG camera guide. The five supplied beach portraits and the supplied riverside railing portrait are AI-generated examples; the earlier Instagram screenshots are not catalog assets. `build-waterfront-guides.mjs` regenerates the SVG guides from their measured 941 × 1672 coordinates. Each guide has a fixed normalized `targetSubjectBox` in the manifest for later on-device person-size comparison. The manifest is ready for review and import; importing it is a separate catalog operation.

Do not treat these samples as approved launch content. Replace them through a reviewed catalog manifest; do not edit a published template version in place.

## Selected cafe set

`cafe-v1.json` contains the six user-selected generated examples: original candidate numbers **1, 2, 4, 6, 7, 8**, in that order. Each version includes `preview.webp`, a 360px-wide `thumbnail.webp`, and a fixed transparent `guide.svg` with manually traced subject and dashed structural guides. All share the original 941 × 1672 coordinate space. These are composition cues, not pixel-perfect segmentation masks.

Run `node catalog/build-cafe-assets.mjs` to rebuild SVG guides, the manifest, and `docs/design/cafe-overlay-review.png` from existing previews. To regenerate WebP assets too, pass the original generated-image directory as the first argument. Instagram reference screenshots are not included.

The development Compose service mounts this catalog read-only. Register the selected set in the local database with `docker compose exec -T api npm run catalog:import -- catalog/cafe-v1.json` from the repository root. This adds the cafe set without removing other scenes.

## Selected green-space set

`green-space-v1.json` contains the selected generated candidates **1, 3, 6, 7, 8, 10**. Candidate 1 uses the corrected picnic image (hands on knees). Each has a WebP preview, thumbnail and fixed transparent SVG guide. The 940px-wide arch source is normalized to 941 × 1672 to match the guide coordinate space; these guides are manually drawn composition cues rather than segmentation masks.

Rebuild with `node catalog/build-green-space-assets.mjs` (from `backend`), optionally passing the generated-image directory to rebuild WebPs. The alignment sheet is `docs/design/green-space-overlay-review.png`. Import locally with `docker compose exec -T api npm run catalog:import -- catalog/green-space-v1.json`. Existing scene catalogs are preserved.

## Selected urban-street set

`urban-street-v1.json` contains the selected generated candidates **1, 4, 6, 7, 8, 10**, in that order: alley look-back, crossing step, campus walk, open plaza, street railing, and museum bench. Each has a WebP preview, 360 × 640 thumbnail, and fixed transparent SVG guide in the 941 × 1672 reference space. Solid lines are manually traced pose cues; dashed lines indicate spatial composition. These are composition guides, not segmentation masks.

Rebuild with `node catalog/build-urban-street-assets.mjs` from `backend`, optionally passing the original generated-image directory to rebuild WebPs. Review alignment in `docs/design/urban-street-overlay-review.png`. Register locally with `docker compose exec -T api npm run catalog:import -- catalog/urban-street-v1.json`. Other scenes are preserved; Instagram screenshots are not included.

## Expansion set (2026-11-05)

`expansion-v1.json` adds candidates **33–50**, six each for `flower-greenhouse`, `hanok-alley`, and `stairs-architecture`. Sources are the three generated comparison sheets in `sources/`; Instagram images are research references only and are not shipped. The existing 24 curated templates are preserved by the additive importer.

These sources were generated as square tiles. Number labels and gutters are trimmed to **464 × 464** without stretching or inventing portrait content. The manifest therefore advertises **1:1 only**; do not present these as native 9:16 assets. Android scene recognition and portrait viewport handling are intentionally deferred. Transparent SVG guides contain manually traced approximate pose contours and dashed environmental cues, not segmentation masks. Each asset has Korean/English instructions and normalized subject bounds.

Rebuild: `node catalog/build-expansion-assets.mjs` from `backend`. To replace the source sheets, pass their directory as the first argument. Review the three `docs/design/*-overlay-review.png` files before publishing a new version. Import: `docker compose exec -T api npm run catalog:import -- catalog/expansion-v1.json`.

## Places365-aligned portrait expansion (2026-11-06)

`places-expansion-v1.json` publishes 18 user-approved generated portraits, six per scene: `library` (bookstore / indoor library), `museum` (art gallery / indoor museum), and `greenhouse` (indoor greenhouse only). Each has a 941 × 1672 preview and transparent SVG guide, a 360 × 640 thumbnail, and Korean/English composition instructions. These are native portrait compositions; the earlier square expansion remains separate. Outdoor greenhouses and general botanical gardens are not mapped to the indoor greenhouse category.

Build from the preserved source photographs and traced SVGs with `node catalog/build-places-expansion-assets.mjs` from `backend`. Import with `docker compose exec -T api npm run catalog:import -- catalog/places-expansion-v1.json` from the repository root. The additive import preserves existing templates. The server candidate mapper prioritizes these scene keys from the corresponding raw Places365 labels; Android must also recognize the new categories before its automatic recommendation gate can trigger.

## Refined camera guides (2026-11-15)

`guides-v2.json` publishes version 2 of all 60 curated templates. It reuses the
original previews and thumbnails. The new SVGs use a stronger light stroke
with a narrow dark edge and retain dashed structural guides only for cues
called out in the framing summary. Campus walk also uses a revised pose trace.
The Korean and English summaries tell the photographer what to frame.
The detailed instructions remain available in each template's details.

Import this manifest **after** the original sets on a fresh database, or
directly on an existing catalog to update the current versions. Original
template versions and assets remain available for existing references.
Do not re-import a v1 manifest on its own after publishing v2, because the
importer sets the current version to the one declared in that manifest.

```sh
docker compose exec -T api npm run catalog:import -- catalog/guides-v2.json
```

## Pose clarity revision for review numbers 01–12 (2026-11-19)

Import `guides-v3.json` after v2 to select version 3 for the six cafe
templates and the six flower/greenhouse square templates. The new editable
SVG paths follow the source photograph's head direction, arm bends, hand
placement and seated or standing leg positions. Their light strokes are
thinner than v2, with a narrow dark edge. Structural dashed lines are removed
from this set so the pose remains the focus. Previews and their aspect ratios
are reused. Existing v1/v2 references continue to resolve.

```sh
docker compose exec -T api npm run catalog:import -- catalog/guides-v3.json
```

Review number 07 deliberately keeps the subject small to match the wide
flower-field example. Its full pose is best checked in the example preview.

## Portrait replacements for review numbers 07–24 (2026-11-19)

`portrait-v4.json` replaces the current square flower/greenhouse, hanok and
stairs/architecture sets with 18 portrait compositions. Each v4 directory
contains a newly generated 900 × 1600 WebP preview, a 360 × 640 thumbnail and
a manually traced SVG using the same 900 × 1600 coordinate space. The SVG
viewBox is 300 × 533.333333. The subject boxes are measured from each new
guide's rendered alpha bounds. All 18 templates now advertise 9:16 only.

The source photos were regenerated with the original scene and pose as
references, so framing and visible surroundings may differ from v1. These are
AI-generated composition examples. The previous published assets and versions
continue to resolve. Import v4 after v3 so the earlier manifests do not reset the
current version or template aspect ratios.

```sh
docker compose exec -T api npm run catalog:import -- catalog/portrait-v4.json
```

## Thinner camera guides (2026-11-23)

`thin-guides-v5.json` updates the 36 guides that were still on v2. At a
300-unit reference width, the light stroke is now 1.45 units and its dark
edge is 2.5 units, matching the current v3 and v4 guides. The update reuses
the pose paths, previews, thumbnails and instructions from v2. Import after
the earlier catalogs to select v5 for these templates.

```sh
docker compose exec -T api npm run catalog:import -- catalog/thin-guides-v5.json
```

## Translucent avatar guides (2026-11-27)

`avatar-guides-v7.json` adds a transparent 9:16 PNG guide to each of the 60
curated compositions. Guides use the catalog previews as the reference for
pose, framing and placement. The PNGs carry their own opacity and retain the
full frame. The app displays them as fixed overlays.

Import after the earlier catalogs. Use an Android build that supports
`RASTER_OVERLAY` to review them on a device.

```sh
docker compose exec -T api npm run catalog:import -- catalog/avatar-guides-v7.json
```

## Revised avatar poses (2026-11-27)

`avatar-guides-v8.json` updates 39 guides with individually generated 3D-style
PNG avatars. The seated café guides include
the legs hidden by furniture in the source photos. Distant figures keep
their position in the composition, with a larger guide for the flower field
so the pose can still be followed.

Import v8 after v7 to make the revised poses current.

```sh
docker compose exec -T api npm run catalog:import -- catalog/avatar-guides-v8.json
```
