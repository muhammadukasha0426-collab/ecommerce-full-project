import { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { DashboardLayout } from '@/app/layouts/DashboardLayout';
import { ProtectedRoute } from '@/app/router/ProtectedRoute';
import { PERMISSIONS } from '@/constants/permissions';
import { LoginPage } from '@/features/auth/LoginPage';
import { ModulePreviewPage } from '@/features/common/ModulePreviewPage';

const DashboardPage = lazy(() => import('@/features/dashboard/DashboardPage').then((m) => ({ default: m.DashboardPage })));
const ProductsPage = lazy(() => import('@/features/products/ProductsPage').then((m) => ({ default: m.ProductsPage })));
const ProductFormPage = lazy(() => import('@/features/products/ProductFormPage').then((m) => ({ default: m.ProductFormPage })));
const ThreeDAssetsPage = lazy(() => import('@/features/media/ThreeDAssetsPage').then((m) => ({ default: m.ThreeDAssetsPage })));
const OrdersPage = lazy(() => import('@/features/orders/OrdersPage').then((m) => ({ default: m.OrdersPage })));
const CustomersPage = lazy(() => import('@/features/customers/CustomersPage').then((m) => ({ default: m.CustomersPage })));
const StaffPage = lazy(() => import('@/features/staff/StaffPage').then((m) => ({ default: m.StaffPage })));
const RolesPage = lazy(() => import('@/features/roles/RolesPage').then((m) => ({ default: m.RolesPage })));
const CategoriesPage = lazy(() => import('@/features/categories/CategoriesPage').then((m) => ({ default: m.CategoriesPage })));
const BrandsPage = lazy(() => import('@/features/brands/BrandsPage').then((m) => ({ default: m.BrandsPage })));
const AttributesPage = lazy(() => import('@/features/attributes/AttributesPage').then((m) => ({ default: m.AttributesPage })));
const InventoryPage = lazy(() => import('@/features/inventory/InventoryPage').then((m) => ({ default: m.InventoryPage })));
const WarehousesPage = lazy(() => import('@/features/warehouses/WarehousesPage').then((m) => ({ default: m.WarehousesPage })));
const CouponsPage = lazy(() => import('@/features/marketing/CouponsPage').then((m) => ({ default: m.CouponsPage })));
const SettingsPage = lazy(() => import('@/features/settings/SettingsPage').then((m) => ({ default: m.SettingsPage })));

function PageLoader() {
  return <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading...</div>;
}

export function AppRouter() {
  return (
    <BrowserRouter>
      <Suspense fallback={<PageLoader />}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />

          <Route
            element={
              <ProtectedRoute>
                <DashboardLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<DashboardPage />} />

            <Route path="products" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_VIEW}><ProductsPage /></ProtectedRoute>} />
            <Route path="products/new" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_CREATE}><ProductFormPage /></ProtectedRoute>} />
            <Route path="products/:id/edit" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_UPDATE}><ProductFormPage /></ProtectedRoute>} />
            <Route path="3d-assets" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_UPDATE}><ThreeDAssetsPage /></ProtectedRoute>} />

            <Route path="categories" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_VIEW}><CategoriesPage /></ProtectedRoute>} />
            <Route path="brands" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_VIEW}><BrandsPage /></ProtectedRoute>} />
            <Route path="attributes" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_VIEW}><AttributesPage /></ProtectedRoute>} />
            <Route path="media" element={<ProtectedRoute permission={PERMISSIONS.PRODUCT_UPDATE}><ModulePreviewPage title="Product Media" description="Manage product images and videos" endpointNote="Use Product Form for media uploads" /></ProtectedRoute>} />

            <Route path="inventory" element={<ProtectedRoute permission={PERMISSIONS.INVENTORY_VIEW}><InventoryPage /></ProtectedRoute>} />
            <Route path="warehouses" element={<ProtectedRoute permission={PERMISSIONS.INVENTORY_UPDATE}><WarehousesPage /></ProtectedRoute>} />
            <Route path="inventory/movements" element={<ProtectedRoute permission={PERMISSIONS.INVENTORY_VIEW}><InventoryPage /></ProtectedRoute>} />
            <Route path="inventory/low-stock" element={<ProtectedRoute permission={PERMISSIONS.INVENTORY_VIEW}><InventoryPage /></ProtectedRoute>} />

            <Route path="orders" element={<ProtectedRoute permission={PERMISSIONS.ORDER_VIEW}><OrdersPage /></ProtectedRoute>} />
            <Route path="returns" element={<ProtectedRoute permission={PERMISSIONS.RETURN_MANAGE}><ModulePreviewPage title="Returns & Refunds" description="Approve returns and process refunds" endpointNote="Requires /api/v1/admin/returns and /refunds" /></ProtectedRoute>} />

            <Route path="customers" element={<ProtectedRoute permission={PERMISSIONS.CUSTOMER_VIEW}><CustomersPage /></ProtectedRoute>} />

            <Route path="marketing/coupons" element={<ProtectedRoute permission={PERMISSIONS.COUPON_MANAGE}><CouponsPage /></ProtectedRoute>} />
            <Route path="marketing/promotions" element={<ProtectedRoute permission={PERMISSIONS.PROMOTION_MANAGE}><ModulePreviewPage title="Promotions & Banners" description="Storefront campaigns and hero banners" endpointNote="Requires /api/v1/admin/promotions and /banners" /></ProtectedRoute>} />
            <Route path="reviews" element={<ProtectedRoute permission={PERMISSIONS.REVIEW_MODERATE}><ModulePreviewPage title="Product Reviews" description="Moderate customer reviews" endpointNote="Requires /api/v1/admin/reviews" /></ProtectedRoute>} />

            <Route path="shipping" element={<ProtectedRoute permission={PERMISSIONS.SHIPPING_MANAGE}><ModulePreviewPage title="Shipping & Couriers" description="Zones, rates, and courier integrations" endpointNote="Requires /api/v1/admin/shipping/*" /></ProtectedRoute>} />
            <Route path="payments" element={<ProtectedRoute permission={PERMISSIONS.SETTINGS_PAYMENT_MANAGE}><ModulePreviewPage title="Payment Methods" description="COD and payment gateway configuration" endpointNote="Requires /api/v1/admin/settings/payment" /></ProtectedRoute>} />
            <Route path="analytics" element={<ProtectedRoute permission={PERMISSIONS.REPORT_VIEW}><ModulePreviewPage title="Analytics & Reports" description="Sales, revenue, and CSV exports" endpointNote="Requires /api/v1/admin/reports/*" /></ProtectedRoute>} />

            <Route path="staff" element={<ProtectedRoute permission={PERMISSIONS.USER_MANAGE}><StaffPage /></ProtectedRoute>} />
            <Route path="roles" element={<ProtectedRoute permission={PERMISSIONS.ROLE_MANAGE}><RolesPage /></ProtectedRoute>} />
            <Route path="audit-logs" element={<ProtectedRoute permission={PERMISSIONS.AUDIT_VIEW}><ModulePreviewPage title="Activity Logs" description="Immutable admin audit trail" endpointNote="Requires GET /api/v1/admin/audit-logs" /></ProtectedRoute>} />
            <Route path="settings" element={<ProtectedRoute permission={PERMISSIONS.SETTINGS_MANAGE}><SettingsPage /></ProtectedRoute>} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Suspense>
    </BrowserRouter>
  );
}
