import assert from "node:assert/strict";
import path from "node:path";
import { describe, it } from "node:test";
import sharp from "sharp";
import {
  catalogManifestSchema,
  readCatalogManifest,
  validateCatalogAssets,
} from "../../src/catalog/manifest.js";

const catalogRoot = path.resolve("catalog");

describe("catalog manifest", () => {
  it("accepts the development fixture and verifies every referenced asset", async () => {
    const manifest = await readCatalogManifest(path.join(catalogRoot, "seed.json"));
    await validateCatalogAssets(manifest, path.join(catalogRoot, "assets"));
    assert.equal(manifest.templates.length, 4);
    assert.ok(manifest.templates.every((template) => template.id.startsWith("dev-")));
  });

  it("validates all curated scene assets and rejects an inverted target subject box", async () => {
    const sceneNames = ["waterfront", "cafe", "green-space", "urban-street"];
    for (const sceneName of sceneNames) {
      const manifest = await readCatalogManifest(path.join(catalogRoot, `${sceneName}-v1.json`));
      await validateCatalogAssets(manifest, path.join(catalogRoot, "assets"));
      assert.equal(manifest.templates.length, 6);
      assert.ok(manifest.templates.every((template) => template.versions[0].guide.config.targetSubjectBox));
    }

    const invalid = structuredClone(await readCatalogManifest(path.join(catalogRoot, "waterfront-v1.json")));
    invalid.templates[0].versions[0].guide.config.targetSubjectBox = {
      left: 0.8,
      top: 0.45,
      right: 0.56,
      bottom: 0.79,
    };
    assert.equal(catalogManifestSchema.safeParse(invalid).success, false);
  });

  it("validates all 18 new portrait templates and their indoor scene references", async () => {
    const manifest = await readCatalogManifest(path.join(catalogRoot, "places-expansion-v1.json"));
    await validateCatalogAssets(manifest, path.join(catalogRoot, "assets"));
    assert.deepEqual(manifest.scenes.map((scene) => scene.key), ["library", "museum", "greenhouse"]);
    for (const scene of manifest.scenes) {
      assert.equal(manifest.templates.filter((template) =>
        template.scenes.some((reference) => reference.key === scene.key)
      ).length, 6);
    }
    for (const template of manifest.templates) {
      assert.deepEqual(template.supportedAspectRatios, ["9:16"]);
      const version = template.versions[0];
      assert.equal(version.guide.config.referenceWidth, 941);
      assert.equal(version.guide.config.referenceHeight, 1672);
      assert.ok(version.localizations["ko-KR"]);
      assert.ok(version.localizations["en-US"]);
    }
  });

  it("publishes four localized solo portraits with matching raster assets for each scene", async () => {
    const manifest = await readCatalogManifest(path.join(catalogRoot, "solo-portraits-v1.json"));
    const assetRoot = path.join(catalogRoot, "assets");
    await validateCatalogAssets(manifest, assetRoot);
    assert.equal(manifest.scenes.length, 10);
    assert.equal(manifest.templates.length, 40);
    for (const scene of manifest.scenes) {
      assert.equal(manifest.templates.filter((template) =>
        template.scenes.some((reference) => reference.key === scene.key)
      ).length, 4);
    }
    for (const template of manifest.templates) {
      assert.equal(template.peopleCount, 1);
      assert.equal(template.scenes.length, 1);
      assert.deepEqual(template.supportedAspectRatios, ["9:16"]);
      const version = template.versions[0];
      assert.equal(version.guide.type, "RASTER_OVERLAY");
      assert.ok(version.guide.config.targetSubjectBox);
      const { referenceWidth, referenceHeight } = version.guide.config;
      assert.deepEqual([referenceWidth, referenceHeight], [1080, 1920]);
      const [preview, guide] = await Promise.all([
        sharp(path.join(assetRoot, version.previewPath)).metadata(),
        sharp(path.join(assetRoot, version.guide.assetPath)).metadata(),
      ]);
      assert.deepEqual([preview.width, preview.height], [referenceWidth, referenceHeight]);
      assert.deepEqual([guide.width, guide.height], [referenceWidth, referenceHeight]);
      assert.equal(guide.format, "png");
      assert.equal(guide.hasAlpha, true);
      for (const locale of ["ko-KR", "en-US"]) {
        assert.ok(version.localizations[locale].summary);
        assert.ok(version.localizations[locale].instructions[0].text);
      }
    }
  });

  it("rejects traversal paths and versions without the required fallback locale", () => {
    const invalid = {
      catalogVersion: "bad",
      scenes: [
        {
          key: "beach",
          active: true,
          thumbnailPath: "../secret.svg",
          sortOrder: 1,
          localizations: { "ko-KR": { displayName: "바다" } },
        },
      ],
      templates: [],
    };
    const result = catalogManifestSchema.safeParse(invalid);
    assert.equal(result.success, false);
    assert.match(JSON.stringify(result.error?.issues), /unsafe|en-US/u);
  });

  it("rejects a manifest that points at a missing file", async () => {
    const manifest = await readCatalogManifest(path.join(catalogRoot, "seed.json"));
    manifest.scenes[0].thumbnailPath = "scenes/does-not-exist.svg";
    await assert.rejects(
      validateCatalogAssets(manifest, path.join(catalogRoot, "assets")),
      /missing or unsafe/u,
    );
  });
});
