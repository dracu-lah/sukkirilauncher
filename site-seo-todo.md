# Search Console and IndexNow: steps for you

Auto mode blocked reading Google credentials, so nothing was submitted from this machine. Do these yourself.

## Google Search Console
1. Open https://search.google.com/search-console and add a Domain property: sukkirilauncher.com.
2. Copy the DNS TXT value, add it in Cloudflare DNS (type TXT, name @), then click Verify.
3. After you deploy the site, go to Sitemaps and submit https://sukkirilauncher.com/sitemap.xml.
4. URL Inspection: paste https://sukkirilauncher.com/ and click Request indexing. Repeat for /compare/ and /guides/launcher-ram-usage.
5. Optional CLI later: gcloud auth application-default login --scopes=https://www.googleapis.com/auth/webmasters,https://www.googleapis.com/auth/cloud-platform, then PUT to https://www.googleapis.com/webmasters/v3/sites/sc-domain%3Asukkirilauncher.com/sitemaps/https%3A%2F%2Fsukkirilauncher.com%2Fsitemap.xml

## Bing and Yandex (IndexNow)
Key file: web/public/01f3fc9aa2cb64075148fafe5a772112.txt (served at https://sukkirilauncher.com/01f3fc9aa2cb64075148fafe5a772112.txt). Deploy first, then run:

```sh
curl -X POST https://api.indexnow.org/indexnow -H 'Content-Type: application/json' -d '{"host":"sukkirilauncher.com","key":"01f3fc9aa2cb64075148fafe5a772112","keyLocation":"https://sukkirilauncher.com/01f3fc9aa2cb64075148fafe5a772112.txt","urlList":["https://sukkirilauncher.com/","https://sukkirilauncher.com/compare/","https://sukkirilauncher.com/guides/launcher-ram-usage","https://sukkirilauncher.com/guides/","https://sukkirilauncher.com/guides/what-is-an-android-launcher","https://sukkirilauncher.com/guides/change-default-launcher","https://sukkirilauncher.com/guides/minimal-android-phone-setup","https://sukkirilauncher.com/guides/hide-apps-on-android","https://sukkirilauncher.com/privacy"]}'
```

Also add the site in Bing Webmaster Tools (import from Search Console). Resubmit the sitemap after each deploy.
