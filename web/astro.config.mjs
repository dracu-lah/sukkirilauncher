import { defineConfig } from 'astro/config';

// Static English-only site. 'preserve' keeps every existing URL (/privacy.html, /compare/sukkiri-vs-kiss.html, /guides/index.html).
export default defineConfig({
  output: 'static',
  site: 'https://sukkirilauncher.com',
  build: { format: 'preserve' },
  trailingSlash: 'ignore',
  compressHTML: false,
});
