import { apiRequest } from '@/services/api/client';
import type { PageResponse } from '@/types/api';
import type {
  CreateStaffRequest,
  CustomerItem,
  PermissionItem,
  RoleItem,
  StaffUser,
  UpdateStaffRequest,
} from '@/types/domain';

export const adminService = {
  listStaff(page = 0, size = 20): Promise<PageResponse<StaffUser>> {
    return apiRequest<PageResponse<StaffUser>>(`/admin/staff?page=${page}&size=${size}`);
  },

  createStaff(payload: CreateStaffRequest): Promise<StaffUser> {
    return apiRequest<StaffUser>('/admin/staff', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  updateStaff(id: number, payload: UpdateStaffRequest): Promise<StaffUser> {
    return apiRequest<StaffUser>(`/admin/staff/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    });
  },

  listRoles(): Promise<RoleItem[]> {
    return apiRequest<RoleItem[]>('/admin/roles');
  },

  listPermissions(): Promise<PermissionItem[]> {
    return apiRequest<PermissionItem[]>('/admin/permissions');
  },

  listCustomers(page = 0, size = 20): Promise<PageResponse<CustomerItem>> {
    return apiRequest<PageResponse<CustomerItem>>(`/admin/customers?page=${page}&size=${size}`);
  },

  getDashboardSummary(): Promise<{
    totalRevenue: number;
    totalOrders: number;
    pendingOrders: number;
    totalCustomers: number;
    totalProducts: number;
    lowStockCount: number;
  }> {
    return apiRequest('/admin/dashboard/summary');
  },

  listProducts(page = 0, size = 20, q = '', status = 'ALL'): Promise<PageResponse<{
    id: number;
    name: string;
    slug: string;
    categoryName: string | null;
    basePrice: number;
    status: string;
    has3d: boolean;
  }>> {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (q.trim()) params.set('q', q.trim());
    if (status && status !== 'ALL') params.set('status', status);
    return apiRequest(`/admin/products?${params.toString()}`);
  },

  listOrders(page = 0, size = 20, status = 'ALL'): Promise<PageResponse<{
    id: number;
    orderNumber: string;
    contactEmail: string;
    contactPhone: string;
    status: string;
    paymentStatus: string;
    shippingStatus: string;
    grandTotal: number;
    currency: string;
    placedAt: string;
  }>> {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (status && status !== 'ALL') params.set('status', status);
    return apiRequest(`/admin/orders?${params.toString()}`);
  },

  updateOrderStatus(id: number, status: string): Promise<unknown> {
    return apiRequest(`/admin/orders/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    });
  },

  getOrder(id: number): Promise<{
    id: number;
    orderNumber: string;
    contactEmail: string;
    contactPhone: string;
    status: string;
    paymentStatus: string;
    shippingStatus: string;
    subtotal: number;
    discountTotal: number;
    shippingTotal: number;
    grandTotal: number;
    currency: string;
    shippingAddressJson: string;
    customerNote: string | null;
    placedAt: string;
    items: {
      id: number;
      productName: string;
      variantColorName: string;
      colorHex: string;
      sizeLabel: string;
      sku: string;
      unitPrice: number;
      quantity: number;
      lineTotal: number;
    }[];
  }> {
    return apiRequest(`/admin/orders/${id}`);
  },

  // Categories
  listCategories(): Promise<{ id: number; parentId: number | null; name: string; slug: string; description: string | null; sortOrder: number; active: boolean }[]> {
    return apiRequest('/admin/categories');
  },
  createCategory(payload: { name: string; description?: string }): Promise<unknown> {
    return apiRequest('/admin/categories', { method: 'POST', body: JSON.stringify(payload) });
  },
  deleteCategory(id: number): Promise<void> {
    return apiRequest(`/admin/categories/${id}`, { method: 'DELETE' });
  },

  // Brands
  listBrands(): Promise<{ id: number; name: string; slug: string; active: boolean }[]> {
    return apiRequest('/admin/brands');
  },
  createBrand(payload: { name: string }): Promise<unknown> {
    return apiRequest('/admin/brands', { method: 'POST', body: JSON.stringify(payload) });
  },
  deleteBrand(id: number): Promise<void> {
    return apiRequest(`/admin/brands/${id}`, { method: 'DELETE' });
  },

  // Attributes
  listColors(): Promise<{ id: number; name: string; hexCode: string }[]> {
    return apiRequest('/admin/colors');
  },
  createColor(payload: { name: string; hexCode: string }): Promise<unknown> {
    return apiRequest('/admin/colors', { method: 'POST', body: JSON.stringify(payload) });
  },
  listSizes(): Promise<{ id: number; code: string; label: string; sortOrder: number }[]> {
    return apiRequest('/admin/sizes');
  },

  // Products
  getProduct(id: number): Promise<{
    id: number;
    name: string;
    slug: string;
    shortDescription: string | null;
    description: string | null;
    categoryId: number | null;
    brandId: number | null;
    fabric: string | null;
    basePrice: number;
    compareAtPrice: number | null;
    status: string;
    featured: boolean;
    seoTitle: string | null;
    seoDescription: string | null;
  }> {
    return apiRequest(`/admin/products/${id}`);
  },
  createProduct(payload: Record<string, unknown>): Promise<{ id: number }> {
    return apiRequest('/admin/products', { method: 'POST', body: JSON.stringify(payload) });
  },
  updateProduct(id: number, payload: Record<string, unknown>): Promise<{ id: number }> {
    return apiRequest(`/admin/products/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
  },
  deleteProduct(id: number): Promise<void> {
    return apiRequest(`/admin/products/${id}`, { method: 'DELETE' });
  },
  listModels3d(): Promise<{ id: number; productId: number; variantId: number | null; glbKey: string; url: string; sizeBytes: number | null; status: string; active: boolean }[]> {
    return apiRequest('/admin/3d-models');
  },

  // Warehouses & Inventory
  listWarehouses(): Promise<{ id: number; code: string; name: string; city: string | null; province: string | null; isDefault: boolean; active: boolean }[]> {
    return apiRequest('/admin/warehouses');
  },
  createWarehouse(payload: { code: string; name: string; city?: string; province?: string }): Promise<unknown> {
    return apiRequest('/admin/warehouses', { method: 'POST', body: JSON.stringify(payload) });
  },
  listInventory(page = 0, size = 20): Promise<PageResponse<{ id: number; warehouseCode: string; variantSizeId: number; sku: string; productName: string; quantityOnHand: number; quantityReserved: number; available: number; lowStockThreshold: number }>> {
    return apiRequest(`/admin/inventory?page=${page}&size=${size}`);
  },
  listLowStock(): Promise<{ id: number; warehouseCode: string; sku: string; productName: string; available: number; lowStockThreshold: number }[]> {
    return apiRequest('/admin/inventory/low-stock');
  },
  recentMovements(): Promise<{ id: number; inventoryItemId: number; movementType: string; quantityDelta: number; balanceAfter: number; reason: string | null; createdAt: string }[]> {
    return apiRequest('/admin/inventory/movements');
  },
  adjustStock(id: number, delta: number, reason: string): Promise<unknown> {
    return apiRequest(`/admin/inventory/${id}/adjust`, { method: 'POST', body: JSON.stringify({ delta, reason }) });
  },

  // Coupons
  listCoupons(): Promise<{ id: number; code: string; discountType: string; value: number; minOrderTotal: number | null; usageLimit: number | null; endsAt: string | null; active: boolean }[]> {
    return apiRequest('/admin/coupons');
  },
  createCoupon(payload: { code: string; discountType: string; value: number; minOrderTotal?: number }): Promise<unknown> {
    return apiRequest('/admin/coupons', { method: 'POST', body: JSON.stringify(payload) });
  },
  deleteCoupon(id: number): Promise<void> {
    return apiRequest(`/admin/coupons/${id}`, { method: 'DELETE' });
  },

  // Settings
  getSettings(group: string): Promise<{ key: string; value: string; valueType: string; groupName: string }[]> {
    return apiRequest(`/admin/settings/${group}`);
  },
  updateSettings(group: string, values: Record<string, string>): Promise<unknown> {
    return apiRequest(`/admin/settings/${group}`, { method: 'PUT', body: JSON.stringify(values) });
  },
};
