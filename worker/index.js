// Fronts the static site: /download serves the latest release APK from this domain
// (redirects to GitHub if that fails), and the home page shows the live APK size.
const API = "https://api.github.com/repos/dracu-lah/sukkirilauncher/releases/latest";
const RELEASES = "https://github.com/dracu-lah/sukkirilauncher/releases/latest";
const TTL = 600;

async function latestApk(ctx) {
  const key = new Request(API);
  const cache = caches.default;
  let res = await cache.match(key);
  if (!res) {
    res = await fetch(API, { headers: { "User-Agent": "sukkiri-site", Accept: "application/vnd.github+json" } });
    if (!res.ok) return null;
    res = new Response(res.body, res);
    res.headers.set("Cache-Control", `public, max-age=${TTL}`);
    ctx.waitUntil(cache.put(key, res.clone()));
  }
  const rel = await res.json();
  const apk = (rel.assets || []).find((a) => a.name.endsWith(".apk"));
  return apk ? { url: apk.browser_download_url, size: apk.size, version: String(rel.tag_name || "").replace(/^v/, "") } : null;
}

export default {
  async fetch(request, env, ctx) {
    const { pathname } = new URL(request.url);
    if (pathname === "/download" || pathname === "/download.apk") {
      let apk = null;
      try { apk = await latestApk(ctx); } catch {}
      if (apk) {
        const file = await fetch(apk.url, { cf: { cacheEverything: true, cacheTtl: 86400 } }).catch(() => null);
        if (file && file.ok) {
          return new Response(file.body, {
            headers: {
              "Content-Type": "application/vnd.android.package-archive",
              "Content-Disposition": `attachment; filename="${apk.url.split("/").pop()}"`,
              "Content-Length": String(apk.size),
              "Cache-Control": `public, max-age=${TTL}`,
            },
          });
        }
      }
      return new Response(null, { status: 302, headers: { Location: apk ? apk.url : RELEASES, "Cache-Control": "public, max-age=300" } });
    }
    const res = await env.ASSETS.fetch(request);
    if (!res.headers.get("Content-Type")?.includes("text/html")) return res;
    let apk = null;
    try { apk = await latestApk(ctx); } catch {}
    if (!apk) return res;
    const label = `${Math.round(apk.size / 1000)} KB`;
    return new HTMLRewriter()
      .on("[data-apk-size]", { element(e) { e.setInnerContent(label); } })
      .on('script[type="application/ld+json"]', {
        text(t) {
          t.replace(
            t.text.replace(/data-apk-size>[^<]*</g, `data-apk-size>${label}<`).replace(/"fileSize":"\d+ B"/, `"fileSize":"${apk.size} B"`).replace(/"softwareVersion":\s*"[^"]*"/, `"softwareVersion":"${apk.version}"`),
            { html: true },
          );
        },
      })
      .transform(res);
  },
};
