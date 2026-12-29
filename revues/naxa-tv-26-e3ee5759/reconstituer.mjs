import { readFileSync, writeFileSync, existsSync } from "node:fs"
import { createHash } from "node:crypto"
import { strict as assert } from "node:assert"

const here = name => new URL(name, import.meta.url)
const digest = bytes => createHash("sha256").update(bytes).digest("hex")
const review = JSON.parse(readFileSync(here("review.json"), "utf8"))
assert.equal(review.package, "cm.naxa.tv")
assert.equal(review.signed, false)
assert.equal(review.releaseAuthorized, false)
assert.equal(review.source, "e3ee57593a78a680458a4e6145ad1d3384549f61")
const bytes = Buffer.concat(review.parts.map((entry, i) => {
  assert.equal(entry.id, i)
  const file = readFileSync(here("blocks/" + String(i).padStart(3, "0") + ".bin"))
  assert.equal(file.length, entry.bytes)
  assert.equal(digest(file), entry.sha256)
  return file
}))
assert.equal(bytes.length, review.bytes)
assert.equal(digest(bytes), review.sha256)
assert.equal(bytes.subarray(0, 4).toString("hex"), "504b0304")
assert(!bytes.includes(Buffer.from("APK Sig Block 42")))
const output = here("NAXA-TV-0.3.23-code26-e3ee5759-unsigned.apk")
if (!existsSync(output)) writeFileSync(output, bytes, {flag:"wx",mode:0o600})
assert.equal(digest(readFileSync(output)), review.sha256)
console.log("Revue interne non signée · Ne pas distribuer", review.sha256)
