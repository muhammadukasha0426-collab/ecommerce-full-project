export interface StaffUser {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string | null;
  userType: 'STAFF' | 'CUSTOMER';
  active: boolean;
  lastLoginAt: string | null;
  roles: string[];
  createdAt: string;
}

export interface CreateStaffRequest {
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  password: string;
  roleCodes: string[];
}

export interface UpdateStaffRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  active?: boolean;
  roleCodes?: string[];
}

export interface RoleItem {
  id: number;
  code: string;
  name: string;
  description: string | null;
  system: boolean;
  permissions: string[];
}

export interface PermissionItem {
  id: number;
  code: string;
  module: string;
  description: string | null;
}

export interface CustomerItem {
  id: number;
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string | null;
  dateOfBirth: string | null;
  gender: string | null;
  marketingOptIn: boolean;
  active: boolean;
  emailVerified: boolean;
  lastActiveAt: string | null;
  createdAt: string;
}

export interface ProductVariantSizeDraft {
  id: string;
  sizeCode: string;
  sku: string;
  priceAdjustment: number;
  stock: number;
  available: boolean;
}

export interface ProductVariantDraft {
  id: string;
  colorName: string;
  hexCode: string;
  priceAdjustment: number;
  isDefault: boolean;
  available: boolean;
  sizes: ProductVariantSizeDraft[];
  imageNames: string[];
  model3dFilename: string | null;
  model3dSizeBytes: number | null;
  textureFilename: string | null;
}
