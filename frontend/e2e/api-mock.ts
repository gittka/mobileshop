import { Page, Route } from '@playwright/test';

/**
 * In-browser mock of the backend API (http://localhost:8080/api/v1/...).
 * All app requests are cross-origin, so every response carries CORS headers
 * and OPTIONS preflights are answered as well.
 *
 * `mockApi(page, scenario)` installs one route matching the full API URL
 * pattern and answers every endpoint the Angular app calls with fixtures
 * shaped exactly like the real DTOs (envelope `ApiResponse` where the
 * service unwraps one, bare bodies where the service reads them bare).
 */

export interface ApiScenario {
  /** roles granted on the login response (default: CUSTOMER only). */
  loginRoles?: string[];
  /** login returns HTTP 500 (Spring-style error, no `message` -> errText fallback). */
  loginFailHttp?: boolean;
  /** login returns an error envelope with this message. */
  loginFailEnvelope?: string;
  /** GET /v1/products list -> HTTP 500. */
  productsError?: boolean;
  /** GET /v1/products/:id -> '404' (empty body -> "Ressource introuvable.") or '500'. */
  productDetailError?: '404' | '500';
  /** GET /v1/cart -> HTTP 500. */
  cartError?: boolean;
  /** GET /v1/orders list -> HTTP 500. */
  ordersError?: boolean;
  /** GET /v1/notifications -> HTTP 500. */
  notificationsError?: boolean;
  /** GET /v1/conversations -> HTTP 500. */
  conversationsError?: boolean;
  /** seller endpoints (/v1/seller/**, /v1/products/seller, /v1/stores/my) -> HTTP 500. */
  sellerError?: boolean;
  /** empty-page toggles. */
  emptyProducts?: boolean;
  emptyStores?: boolean;
  emptyCart?: boolean;
  emptyOrders?: boolean;
  emptyReviews?: boolean;
  emptyNotifications?: boolean;
  emptyConversations?: boolean;
  emptyAddresses?: boolean;
  /** artificial latency (ms) on list/detail GETs, to keep skeletons visible. */
  slowMs?: number;
}

// ---------------------------------------------------------------------------
// Fixtures
// ---------------------------------------------------------------------------

const NOW = '2026-12-10T09:30:00Z';
const EARLIER = '2026-12-01T08:15:00Z';

const CATEGORIES = [
  { id: 'cat-1', name: 'Mode', slug: 'mode', sortOrder: 1, isActive: true },
  { id: 'cat-2', name: 'Boissons', slug: 'boissons', sortOrder: 2, isActive: true },
  { id: 'cat-3', name: 'Maison', slug: 'maison', sortOrder: 3, isActive: true },
  { id: 'cat-4', name: 'Technologie', slug: 'technologie', sortOrder: 4, isActive: true },
];

const STORES = [
  {
    id: 'store-1',
    name: 'Boutique Éclat',
    slug: 'boutique-eclat',
    description: 'Mode et accessoires artisanaux.',
    city: 'Yaoundé',
    country: 'Cameroun',
    status: 'ACTIVE',
    isActive: true,
    ratingAverage: 4.6,
    ratingCount: 42,
    totalSales: 1250,
    totalProducts: 3,
    followersCount: 120,
    createdAt: EARLIER,
    updatedAt: EARLIER,
  },
  {
    id: 'store-2',
    name: 'Café Kilomètre',
    slug: 'cafe-kilometre',
    description: 'Spécialités café et boissons locales.',
    city: 'Douala',
    country: 'Cameroun',
    status: 'ACTIVE',
    isActive: true,
    ratingAverage: 4.8,
    ratingCount: 17,
    totalSales: 340,
    totalProducts: 2,
    followersCount: 58,
    createdAt: EARLIER,
    updatedAt: EARLIER,
  },
];

const PRODUCTS = [
  {
    id: 'prod-1',
    storeId: 'store-1',
    category: CATEGORIES[0],
    brand: { id: 'brand-1', name: 'Éclat' },
    name: 'Sac à main cuir',
    slug: 'sac-main-cuir',
    description: 'Sac à main en cuir tanné localement.',
    basePrice: 45000,
    compareAtPrice: 60000,
    currency: 'XAF',
    trackInventory: true,
    totalStock: 12,
    images: [{ id: 'img-1', url: '', altText: 'Sac à main cuir', position: 1, isMain: true }],
    variants: [],
    status: 'ACTIVE',
    createdAt: NOW,
    updatedAt: NOW,
  },
  {
    id: 'prod-2',
    storeId: 'store-1',
    category: CATEGORIES[2],
    brand: { id: 'brand-1', name: 'Éclat' },
    name: 'Tasse artisanale',
    slug: 'tasse-artisanale',
    description: 'Tasse en céramique faite main.',
    basePrice: 8000,
    currency: 'XAF',
    trackInventory: true,
    totalStock: 3,
    images: [{ id: 'img-2', url: '', altText: 'Tasse artisanale', position: 1, isMain: true }],
    variants: [],
    status: 'ACTIVE',
    createdAt: NOW,
    updatedAt: NOW,
  },
  {
    id: 'prod-3',
    storeId: 'store-2',
    category: CATEGORIES[0],
    brand: { id: 'brand-2', name: 'Kilomètre' },
    name: 'Baskets Urban',
    slug: 'baskets-urban',
    description: 'Baskets urbaines, série limitée.',
    basePrice: 55000,
    compareAtPrice: 70000,
    currency: 'XAF',
    trackInventory: true,
    totalStock: 0,
    images: [{ id: 'img-3', url: '', altText: 'Baskets Urban', position: 1, isMain: true }],
    variants: [],
    status: 'ACTIVE',
    createdAt: NOW,
    updatedAt: NOW,
  },
  {
    id: 'prod-4',
    storeId: 'store-2',
    category: CATEGORIES[1],
    brand: { id: 'brand-2', name: 'Kilomètre' },
    name: 'Café moulu 250g',
    slug: 'cafe-moulu-250g',
    description: 'Café moulu 250g, torréfaction locale.',
    basePrice: 6500,
    currency: 'XAF',
    trackInventory: false,
    images: [{ id: 'img-4', url: '', altText: 'Café moulu', position: 1, isMain: true }],
    variants: [],
    status: 'ACTIVE',
    createdAt: NOW,
    updatedAt: NOW,
  },
];

const CART_ITEMS = [
  { id: 'cart-1', productId: 'prod-1', quantity: 2, productName: 'Sac à main cuir', sku: 'ECL-SAC-01', unitPrice: 45000, lineTotal: 90000 },
  { id: 'cart-2', productId: 'prod-4', quantity: 1, productName: 'Café moulu 250g', sku: 'KLM-CAF-250', unitPrice: 6500, lineTotal: 6500 },
];

const ORDERS = [
  {
    id: 'c0ffee01-0000-0000-0000-000000000001',
    customerId: 'cust-1',
    storeId: 'store-1',
    status: 'DELIVERED',
    totalAmount: 8000,
    currency: 'XAF',
    items: [
      { id: 'oi-1', productId: 'prod-2', quantity: 1, priceAtPurchase: 8000, productName: 'Tasse artisanale', sku: 'ECL-TAS-01' },
    ],
    createdAt: EARLIER,
    updatedAt: NOW,
  },
  {
    id: 'c0ffee02-0000-0000-0000-000000000002',
    customerId: 'cust-1',
    storeId: 'store-2',
    status: 'PENDING',
    totalAmount: 51500,
    currency: 'XAF',
    items: [
      { id: 'oi-2', productId: 'prod-4', quantity: 1, priceAtPurchase: 6500, productName: 'Café moulu 250g', sku: 'KLM-CAF-250' },
      { id: 'oi-3', productId: 'prod-1', quantity: 1, priceAtPurchase: 45000, productName: 'Sac à main cuir', sku: 'ECL-SAC-01' },
    ],
    createdAt: EARLIER,
    updatedAt: NOW,
  },
  {
    id: 'c0ffee03-0000-0000-0000-000000000003',
    customerId: 'cust-2',
    storeId: 'store-1',
    status: 'CONFIRMED',
    totalAmount: 110000,
    currency: 'XAF',
    items: [
      { id: 'oi-4', productId: 'prod-3', quantity: 2, priceAtPurchase: 55000, productName: 'Baskets Urban', sku: 'KLM-BSK-01' },
    ],
    createdAt: EARLIER,
    updatedAt: NOW,
  },
];

const REVIEWS = [
  {
    id: 'rev-1',
    productId: 'prod-1',
    storeId: 'store-1',
    orderId: 'c0ffee01-0000-0000-0000-000000000001',
    rating: 5,
    title: 'Superbe',
    content: 'Très belle qualité, je recommande.',
    flagCount: 0,
    createdAt: NOW,
    updatedAt: NOW,
    productName: 'Sac à main cuir',
    storeName: 'Boutique Éclat',
  },
];

const STATS: Record<string, { productId: string; reviewCount: number; averageRating: number; ratingDistribution: number[] }> = {
  'prod-1': { productId: 'prod-1', reviewCount: 3, averageRating: 4.7, ratingDistribution: [0, 0, 1, 1, 1] },
  'prod-2': { productId: 'prod-2', reviewCount: 1, averageRating: 5, ratingDistribution: [0, 0, 0, 0, 1] },
  'prod-3': { productId: 'prod-3', reviewCount: 0, averageRating: 0, ratingDistribution: [0, 0, 0, 0, 0] },
  'prod-4': { productId: 'prod-4', reviewCount: 0, averageRating: 0, ratingDistribution: [0, 0, 0, 0, 0] },
};

const NOTIFICATIONS = [
  { id: 1, type: 'order', title: 'Commande livrée', body: 'Votre commande a été livrée.', read: false, createdAt: NOW, updatedAt: NOW },
  { id: 2, type: 'message', title: 'Nouveau message', body: 'La boutique vous a écrit.', read: true, createdAt: EARLIER, updatedAt: EARLIER },
];

const CONVERSATIONS = [
  {
    id: 'conv-1',
    storeId: 'store-1',
    subject: 'Question livraison',
    unreadCount: 1,
    createdAt: EARLIER,
    updatedAt: NOW,
  },
];

const MESSAGES = [
  {
    id: 'm-1',
    conversationId: 'conv-1',
    senderId: 'store-1',
    senderType: 'STORE',
    content: 'Bonjour, votre colis est en préparation.',
    isRead: false,
    createdAt: EARLIER,
  },
  {
    id: 'm-2',
    conversationId: 'conv-1',
    senderId: 'cust-1',
    senderType: 'CUSTOMER',
    content: 'Merci, quand peut-il partir ?',
    isRead: true,
    createdAt: NOW,
  },
];

const ADDRESSES = [
  { id: 'addr-1', label: 'Domicile', fullName: 'Jean Kamga', addressLine1: '12 Rue des Manguiers', city: 'Yaoundé', country: 'Cameroun' },
  { id: 'addr-2', label: 'Bureau', fullName: 'Jean Kamga', addressLine1: '5 Avenue de la Paix', city: 'Douala', country: 'Cameroun' },
];

const USER = {
  id: 'cust-1',
  email: 'client@example.com',
  firstName: 'Jean',
  lastName: 'Kamga',
  phone: '+237 600 000 000',
  roles: ['CUSTOMER'],
  emailVerified: true,
};

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

const envelope = (data: unknown) => ({ success: true, data });

const pageOf = <T>(content: T[], size = 24) => ({
  content,
  page: 0,
  size,
  totalElements: content.length,
  totalPages: content.length === 0 ? 0 : 1,
  first: true,
  last: true,
});

const springPageOf = <T>(content: T[]) => ({
  content,
  totalElements: content.length,
  totalPages: content.length === 0 ? 0 : 1,
  number: 0,
  size: 20,
  numberOfElements: content.length,
  first: true,
  last: true,
  empty: content.length === 0,
});

const byId = <T extends { id: string }>(list: T[], id: string) => list.find((x) => x.id === id);

/** Spring-style error body WITHOUT a `message` field -> errText() falls back. */
const spring500 = () => ({
  status: 500,
  error: 'Internal Server Error',
  timestamp: NOW,
  path: '',
});

const CORS = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET,POST,PUT,PATCH,DELETE,OPTIONS',
  'Access-Control-Allow-Headers': 'Authorization,Content-Type,X-Requested-With',
  'Access-Control-Max-Age': '600',
} as const;

function json(res: Route, status: number, body: unknown, extra?: Record<string, string>) {
  return res.fulfill({
    status,
    headers: { 'Content-Type': 'application/json', ...CORS, ...extra },
    body: JSON.stringify(body ?? null),
  });
}

/** 404 with an empty body so errText() maps the status ("Ressource introuvable."). */
function notFound(res: Route) {
  return res.fulfill({ status: 404, headers: { 'Content-Type': 'application/json', ...CORS }, body: '' });
}

// ---------------------------------------------------------------------------
// The mock
// ---------------------------------------------------------------------------

export function mockApi(page: Page, scenario: ApiScenario = {}): void {
  void page.route('http://localhost:8080/api/**', async (route) => {
    const req = route.request();
    const method = req.method().toUpperCase();
    const url = new URL(req.url());
    const p = url.pathname.replace(/^\/api/, ''); // -> /v1/...

    if (method === 'OPTIONS') {
      return route.fulfill({ status: 204, headers: { ...CORS } });
    }

    const s = scenario;
    const delay = () => (s.slowMs ? new Promise((r) => setTimeout(r, s.slowMs)) : undefined);

    const body = (() => {
      try {
        const raw = req.postData();
        return raw ? JSON.parse(raw) : undefined;
      } catch {
        return undefined;
      }
    })();

    const err = (route: Route) => json(route, 500, spring500());
    const ok = (data: unknown) => json(route, 200, envelope(data));

    // ----- auth -------------------------------------------------------------
    if (p === '/v1/auth/login' && method === 'POST') {
      if (s.loginFailHttp) return err(route);
      if (s.loginFailEnvelope) {
        return json(route, 200, { success: false, message: s.loginFailEnvelope, errorCode: 'AUTH_INVALID', data: null });
      }
      const roles = s.loginRoles ?? ['CUSTOMER'];
      return ok({
        accessToken: 'test-access-token',
        refreshToken: 'test-refresh-token',
        accessTokenExpiresIn: 900,
        tokenType: 'Bearer',
        user: { ...USER, roles },
      });
    }
    if (p === '/v1/auth/register' && method === 'POST') {
      const roles = s.loginRoles ?? ['CUSTOMER'];
      return ok({
        accessToken: 'test-access-token',
        refreshToken: 'test-refresh-token',
        accessTokenExpiresIn: 900,
        tokenType: 'Bearer',
        user: { ...USER, roles },
      });
    }
    if (p === '/v1/auth/refresh' && method === 'POST') {
      return ok({
        accessToken: 'test-access-token',
        refreshToken: 'test-refresh-token',
        accessTokenExpiresIn: 900,
        tokenType: 'Bearer',
        user: { ...USER, roles: s.loginRoles ?? ['CUSTOMER'] },
      });
    }

    // ----- cart -------------------------------------------------------------
    if (p === '/v1/cart' && method === 'GET') {
      await delay();
      if (s.cartError) return err(route);
      return ok(s.emptyCart ? [] : CART_ITEMS);
    }
    if (p === '/v1/cart/items' && method === 'POST') {
      const prod = byId(PRODUCTS, body?.productId);
      const qty = Number(body?.quantity ?? 1);
      const unitPrice = prod?.basePrice ?? 0;
      return ok({
        id: `cart-${Date.now()}`,
        productId: body?.productId ?? 'prod-1',
        quantity: qty,
        productName: prod?.name ?? 'Produit',
        unitPrice,
        lineTotal: unitPrice * qty,
      });
    }
    let cartItem = p.match(/^\/v1\/cart\/items\/([^/]+)$/);
    if (cartItem) {
      await delay();
      return ok(null); // PATCH ?quantity= / DELETE both resolve to void
    }

    // ----- catalog ----------------------------------------------------------
    if (p === '/v1/products' && method === 'GET') {
      await delay();
      if (s.productsError) return err(route);
      const content = s.emptyProducts ? [] : PRODUCTS;
      return ok(pageOf(content, 8));
    }
    cartItem = p.match(/^\/v1\/products\/by-store\/([^/]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      const content = s.emptyProducts ? [] : PRODUCTS.filter((x) => x.storeId === cartItem[1]);
      return ok(pageOf(content, 50));
    }
    if (p === '/v1/products/seller' && method === 'GET') {
      await delay();
      if (s.sellerError) return err(route);
      return ok(pageOf(PRODUCTS, 50));
    }
    cartItem = p.match(/^\/v1\/products\/([\w-]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      const prod = byId(PRODUCTS, cartItem[1]);
      if (!prod || s.productDetailError === '404') return notFound(route);
      if (s.productDetailError === '500') return err(route);
      // Bare ProductDto — NO envelope (documented exception).
      return json(route, 200, prod);
    }
    if (p === '/v1/categories' && method === 'GET') {
      await delay();
      return ok(pageOf(CATEGORIES, 12));
    }
    if (p === '/v1/categories/tree' && method === 'GET') {
      await delay();
      return ok(CATEGORIES);
    }

    // ----- stores -----------------------------------------------------------
    if (p === '/v1/stores' && method === 'GET') {
      await delay();
      const q = url.searchParams.get('q');
      let content = s.emptyStores ? [] : STORES;
      if (q) content = content.filter((x) => x.name.toLowerCase().includes(q.toLowerCase()));
      return ok(pageOf(content, 100));
    }
    if ((p === '/v1/stores/top-rated' || p === '/v1/stores/newest') && method === 'GET') {
      await delay();
      return ok(pageOf(s.emptyStores ? [] : STORES, 6));
    }
    if (p === '/v1/stores/my' && method === 'GET') {
      await delay();
      if (s.sellerError) return err(route);
      return ok(pageOf([STORES[0]], 50));
    }
    if (p === '/v1/stores' && method === 'POST') {
      return ok({ ...STORES[0], name: body?.name ?? STORES[0].name, description: body?.description });
    }
    cartItem = p.match(/^\/v1\/stores\/([\w-]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      const store = byId(STORES, cartItem[1]);
      if (!store) return notFound(route);
      return ok(store);
    }

    // ----- orders -----------------------------------------------------------
    if (p === '/v1/orders' && method === 'POST') {
      const items = (body?.items ?? []) as { productId: string; quantity: number }[];
      const total = items.reduce((sum, i) => sum + (byId(PRODUCTS, i.productId)?.basePrice ?? 0) * i.quantity, 0);
      const order = {
        id: `c0ffee99-0000-0000-0000-00000000000${Math.floor(Math.random() * 9) + 1}`,
        customerId: 'cust-1',
        storeId: body?.storeId ?? 'store-1',
        status: 'PENDING',
        totalAmount: total,
        currency: 'XAF',
        shippingAddressId: body?.shippingAddressId,
        items: items.map((i, idx) => ({
          id: `oi-new-${idx}`,
          productId: i.productId,
          quantity: i.quantity,
          priceAtPurchase: byId(PRODUCTS, i.productId)?.basePrice ?? 0,
          productName: byId(PRODUCTS, i.productId)?.name ?? 'Produit',
        })),
        createdAt: NOW,
        updatedAt: NOW,
      };
      return ok(order);
    }
    if (p === '/v1/orders' && method === 'GET') {
      await delay();
      if (s.ordersError) return err(route);
      return ok(s.emptyOrders ? [] : ORDERS);
    }
    cartItem = p.match(/^\/v1\/orders\/([\w-]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      const order = byId(ORDERS, cartItem[1]);
      if (!order) return notFound(route);
      return ok(order);
    }
    cartItem = p.match(/^\/v1\/orders\/([\w-]+)\/cancel$/);
    if (cartItem && method === 'POST') {
      const order = byId(ORDERS, cartItem[1]) ?? ORDERS[0];
      return ok({ ...order, status: 'CANCELLED', updatedAt: NOW });
    }
    if (p === '/v1/seller/orders' && method === 'GET') {
      await delay();
      if (s.sellerError) return err(route);
      return ok(s.emptyOrders ? [] : [ORDERS[0], ORDERS[2]]);
    }
    cartItem = p.match(/^\/v1\/seller\/orders\/([\w-]+)\/status$/);
    if (cartItem && method === 'POST') {
      if (s.sellerError) return err(route);
      const order = byId(ORDERS, cartItem[1]) ?? ORDERS[1];
      const status = url.searchParams.get('status') ?? 'CONFIRMED';
      return ok({ ...order, status, updatedAt: NOW });
    }

    // ----- payments ---------------------------------------------------------
    if (p === '/v1/payments' && method === 'POST') {
      const payment = {
        id: 9001,
        amount: body?.amount ?? 0,
        currency: 'XAF',
        status: 'PENDING',
        createdAt: NOW,
        updatedAt: NOW,
      };
      return ok(payment);
    }
    if (p === '/v1/payments' && method === 'GET') {
      return ok([]);
    }
    cartItem = p.match(/^\/v1\/payments\/(\d+)\/simulate-complete$/);
    if (cartItem && method === 'POST') {
      return ok({ id: Number(cartItem[1]), amount: 0, currency: 'XAF', status: 'COMPLETED', createdAt: NOW, updatedAt: NOW });
    }
    cartItem = p.match(/^\/v1\/payments\/(\d+)$/);
    if (cartItem && method === 'GET') {
      return ok({ id: Number(cartItem[1]), amount: 0, currency: 'XAF', status: 'COMPLETED', createdAt: NOW, updatedAt: NOW });
    }

    // ----- reviews ----------------------------------------------------------
    if (p === '/v1/reviews' && method === 'POST') {
      await delay();
      const review = {
        id: `rev-${Date.now()}`,
        productId: body?.productId,
        storeId: body?.storeId,
        orderId: body?.orderId,
        rating: body?.rating,
        title: body?.title,
        content: body?.content,
        flagCount: 0,
        createdAt: NOW,
        updatedAt: NOW,
      };
      return ok(review);
    }
    cartItem = p.match(/^\/v1\/reviews\/product\/([\w-]+)\/stats$/);
    if (cartItem && method === 'GET') {
      await delay();
      return ok(STATS[cartItem[1]] ?? { productId: cartItem[1], reviewCount: 0, averageRating: 0, ratingDistribution: [0, 0, 0, 0, 0] });
    }
    cartItem = p.match(/^\/v1\/reviews\/product\/([\w-]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      const content = s.emptyReviews ? [] : REVIEWS.filter((r) => r.productId === cartItem[1]);
      return ok(springPageOf(content));
    }
    cartItem = p.match(/^\/v1\/reviews\/store\/([\w-]+)\/stats$/);
    if (cartItem && method === 'GET') {
      await delay();
      return ok({ productId: undefined, reviewCount: 1, averageRating: 4.7, ratingDistribution: [0, 0, 1, 1, 1] });
    }
    cartItem = p.match(/^\/v1\/reviews\/store\/([\w-]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      return ok(springPageOf(s.emptyReviews ? [] : REVIEWS));
    }
    if (p === '/v1/reviews/customer' && method === 'GET') {
      await delay();
      return ok(springPageOf(REVIEWS));
    }

    // ----- messaging --------------------------------------------------------
    if (p === '/v1/conversations' && method === 'GET') {
      await delay();
      if (s.conversationsError) return err(route);
      return ok(s.emptyConversations ? [] : CONVERSATIONS);
    }
    cartItem = p.match(/^\/v1\/conversations\/([\w-]+)\/read$/);
    if (cartItem && method === 'POST') {
      return ok(null);
    }
    cartItem = p.match(/^\/v1\/conversations\/([\w-]+)$/);
    if (cartItem && method === 'POST') {
      const conv = {
        id: `conv-${Date.now()}`,
        storeId: cartItem[1],
        subject: body?.subject || undefined,
        orderId: body?.orderId || undefined,
        unreadCount: 0,
        createdAt: NOW,
        updatedAt: NOW,
      };
      return ok(conv);
    }
    cartItem = p.match(/^\/v1\/messages\/conversation\/([\w-]+)$/);
    if (cartItem && method === 'GET') {
      await delay();
      return ok(s.emptyConversations ? [] : MESSAGES.filter((m) => m.conversationId === cartItem[1] || cartItem[1] !== 'conv-1'));
    }
    if (p === '/v1/messages' && method === 'POST') {
      const msg = {
        id: `m-${Date.now()}`,
        conversationId: body?.conversationId ?? 'conv-1',
        senderId: 'cust-1',
        senderType: 'CUSTOMER',
        content: body?.content ?? '',
        isRead: false,
        createdAt: NOW,
      };
      return ok(msg);
    }
    if (p === '/v1/seller/conversations' && method === 'GET') {
      await delay();
      if (s.sellerError) return err(route);
      return ok(s.emptyConversations ? [] : CONVERSATIONS);
    }
    cartItem = p.match(/^\/v1\/seller\/conversations\/([\w-]+)\/messages$/);
    if (cartItem && method === 'GET') {
      await delay();
      return ok(s.emptyConversations ? [] : MESSAGES);
    }
    if (p === '/v1/seller/conversations/messages' && method === 'POST') {
      if (s.sellerError) return err(route);
      return ok({
        id: `m-${Date.now()}`,
        conversationId: body?.conversationId ?? 'conv-1',
        senderId: 'store-1',
        senderType: 'STORE',
        content: body?.content ?? '',
        isRead: false,
        createdAt: NOW,
      });
    }
    cartItem = p.match(/^\/v1\/seller\/conversations\/([\w-]+)\/read$/);
    if (cartItem && method === 'POST') {
      return ok(null);
    }

    // ----- notifications ----------------------------------------------------
    if (p === '/v1/notifications/unread-count' && method === 'GET') {
      await delay();
      return ok(s.emptyNotifications ? 0 : 1);
    }
    if (p === '/v1/notifications/unread' && method === 'GET') {
      await delay();
      return ok(pageOf(s.emptyNotifications ? [] : NOTIFICATIONS.filter((n) => !n.read), 20));
    }
    if (p === '/v1/notifications' && method === 'GET') {
      await delay();
      if (s.notificationsError) return err(route);
      return ok(pageOf(s.emptyNotifications ? [] : NOTIFICATIONS, 50));
    }
    cartItem = p.match(/^\/v1\/notifications\/(\d+)\/read$/);
    if (cartItem && method === 'POST') {
      return ok(null);
    }
    if (p === '/v1/notifications/read-all' && method === 'POST') {
      return ok(null);
    }

    // ----- users ------------------------------------------------------------
    if (p === '/v1/users/me/profile' && method === 'GET') {
      await delay();
      return ok({
        id: 'profile-1',
        userId: 'cust-1',
        displayName: 'Jean Kamga',
        phoneNumber: '+237 600 000 000',
        isPublic: true,
        showEmail: true,
      });
    }
    if (p === '/v1/users/me/addresses' && method === 'GET') {
      await delay();
      return ok(s.emptyAddresses ? [] : ADDRESSES);
    }
    if (p === '/v1/users/me/addresses' && method === 'POST') {
      return ok(ADDRESSES[0]);
    }

    // ----- fallback ---------------------------------------------------------
    // Anything unmapped: 404 (the real app only calls the routes above).
    return notFound(route);
  });
}
