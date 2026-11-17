import { bundle } from "@remotion/bundler";
import { renderStill, selectComposition } from "@remotion/renderer";
import path from "node:path";
import fs from "node:fs";

const jobs = JSON.parse(process.argv[2]); // [["App",150],...]
const outDir = process.argv[3] ?? "out/stills";
fs.mkdirSync(outDir, { recursive: true });
const serveUrl = await bundle({ entryPoint: path.resolve("src/index.ts") });
for (const [id, frame, inputProps = {}, name] of jobs) {
  const composition = await selectComposition({ serveUrl, id, inputProps });
  await renderStill({ composition, serveUrl, frame, inputProps, output: path.join(outDir, name ?? `${id}-${frame}.png`), imageFormat: "png" });
  console.log("ok", id, frame);
}
