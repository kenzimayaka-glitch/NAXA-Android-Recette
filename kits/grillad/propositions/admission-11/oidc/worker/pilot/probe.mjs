// Import into an already authorised private test controller, never a public route.
// No global fetch, no request forwarding, no body or header logging.
export async function checkInertBinding(env) {
  const response = await env.GRILLAD_REVIEW.fetch(new Request(
    "https://grillad-review.invalid/challenge", {
      method: "POST", redirect: "manual",
      headers: {"Content-Type":"application/json"}, body: "[]"
    }
  ))
  if (response.status !== 403 || response.redirected ||
      response.headers.get("Cache-Control") !== "no-store" ||
      await response.text() !== '{"denied":true}') throw Error("Unexpected private response")
  return {denialObserved:true, admission:false}
}
