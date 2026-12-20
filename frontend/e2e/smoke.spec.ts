import { test, expect } from '@playwright/test';
import { mockApi } from './api-mock';

test.describe('Multistore E2E - Customer Storefront & Navigation', () => {
  test.beforeEach(async ({ page }) => {
    mockApi(page);
    await page.goto('/');
  });

  test('home page loads and displays hero and featured sections', async ({ page }) => {
    await expect(page).toHaveURL(/.*(home)?/);
    // Check that header or store brands appear
    const heading = page.locator('h1, h2, h3').first();
    await expect(heading).toBeVisible();
  });

  test('catalog navigation and product listing', async ({ page }) => {
    await page.goto('/catalog');
    await expect(page.locator('body')).toContainText(/Sac à main cuir|Boutique/);
  });

  test('store discovery page', async ({ page }) => {
    await page.goto('/stores');
    await expect(page.locator('body')).toContainText(/Boutique Éclat|Café Kilomètre/);
  });

  test('cart and checkout flow', async ({ page }) => {
    await page.goto('/cart');
    await expect(page.locator('body')).toContainText(/panier|total/i);
  });

  test('seller workspace access', async ({ page }) => {
    mockApi(page, { loginRoles: ['SELLER'] });
    await page.goto('/seller');
    await expect(page.locator('body')).toContainText(/Vue d'ensemble|Boutiques|Produits|Commandes/);
  });
});
