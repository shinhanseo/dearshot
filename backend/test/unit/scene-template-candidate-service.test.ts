import assert from "node:assert/strict";
import { describe, it } from "node:test";
import {
  selectSceneCandidates,
  type CandidateQuery,
} from "../../src/scene-analysis/scene-template-candidate-service.js";

const query: CandidateQuery = { locale: "ko-KR", imageWidth: 1080, imageHeight: 1920, deviceAnalysis: null };

function classify(...labels: [string, number][]): CandidateQuery {
  return {
    ...query,
    deviceAnalysis: {
      sceneClassifier: {
        model: "resnet18-places365",
        modelVersion: "1",
        runtime: "onnxruntime-android",
        candidates: labels.map(([label, confidence]) => ({ label, confidence })),
      },
    },
  };
}

const template = (templateId: string, ...sceneKeys: string[]) => ({
  templateId, templateVersion: 1, peopleCount: 1, aspectRatios: ["9:16"], sceneKeys,
});

const catalog = [
  template("cafe-window", "cafe"),
  template("cafe-terrace", "cafe"),
  template("beach-horizon", "waterfront"),
  template("urban-alley-look-back", "urban-street"),
  template("forest-trail", "green-space"),
  template("greenhouse-arches", "greenhouse"),
  template("library-shelves", "library"),
  template("museum-bench", "museum"),
];

function ids(input: CandidateQuery, maximum: number, candidates = catalog) {
  return selectSceneCandidates(candidates, input, maximum).map(({ templateId }) => templateId);
}

describe("scene candidate selection", () => {
  it("keeps a strongly supported place first after aggregating its normalized labels", () => {
    const input = classify(["restaurant/patio", 0.24], ["Coffee Shop", 0.23], ["beach", 0.16]);
    assert.deepEqual(ids(input, 2), ["cafe-window", "cafe-terrace"]);
  });

  it("includes a road template even when the snowy walkway image has no mapped street label", () => {
    const input = classify(
      ["ice_floe", 0.74587], ["snowfield", 0.05029], ["ice_shelf", 0.03321],
      ["orchard", 0.01584], ["pond", 0.00934],
    );
    assert.deepEqual(ids(input, 4), [
      "forest-trail", "cafe-window", "beach-horizon", "urban-alley-look-back",
    ]);
  });

  it("diversifies close mapped results and fills the remaining slots without duplicating templates", () => {
    const candidates = [...catalog, template("park-terrace", "cafe", "green-space")];
    const input = classify(["coffee_shop", 0.45], ["forest/broadleaf", 0.41]);
    const result = ids(input, candidates.length, candidates);
    assert.deepEqual(result.slice(0, 3), ["cafe-window", "park-terrace", "beach-horizon"]);
    assert.equal(new Set(result).size, candidates.length);
  });

  it("diversifies when hints are absent or the recognized place has no published candidates", () => {
    for (const input of [query, classify(["Greenhouse/Indoor", 0.85], ["constructor", 0.03])]) {
      const candidates = catalog.filter((item) => item.sceneKeys[0] !== "greenhouse");
      assert.deepEqual(ids(input, 3, candidates), ["cafe-window", "beach-horizon", "urban-alley-look-back"]);
    }
  });

  it("recognizes indoor catalog categories from Places365 labels", () => {
    assert.deepEqual(ids(classify(["bookstore", 0.8]), 1), ["library-shelves"]);
    assert.deepEqual(ids(classify(["museum/indoor", 0.8]), 1), ["museum-bench"]);
    assert.deepEqual(ids(classify(["greenhouse/indoor", 0.8]), 1), ["greenhouse-arches"]);
  });
});
