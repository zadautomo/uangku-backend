const CACHE_NAME = 'uangku-cache-v1';
const assetsToCache = [
  '/',
  '/api/keuangan/ringkasan/1',
  '/api/keuangan/transaksi/riwayat/1'
];

// Install Service Worker
self.addEventListener('install', event => {
  event.waitUntil(
    caches.open(CACHE_NAME).then(cache => {
      return cache.addAll(assetsToCache);
    })
  );
});

// Fetch data
self.addEventListener('fetch', event => {
  event.respondWith(
    fetch(event.request).catch(() => {
      return caches.match(event.request);
    })
  );
});