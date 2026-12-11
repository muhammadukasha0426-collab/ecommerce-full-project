export interface ApiResponse<T> {
  success: boolean;
  message: string | null;
  data: T;
  timestamp: string;
}

export interface UserSummary {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string | null;
  userType: 'STAFF' | 'CUSTOMER';
  emailVerified: boolean;
}

export interface AuthResponse {
  accessToken: string;
  expiresIn: number;
  user: UserSummary;
}

export interface ProductMediaItem {
  id: number;
  url: string;
  alt: string;
  isPrimary: boolean;
}

export interface Product3DModelData {
  id: number;
  glbUrl: string;
  posterUrl?: string;
  scale?: number;
}

export interface VariantSizeItem {
  variantSizeId: number;
  size: string;
  sku: string;
  price: number;
  stock: number;
  inStock: boolean;
}

export interface ProductVariantItem {
  id: number;
  colorName: string;
  hex: string;
  available: boolean;
  price: number;
  images: ProductMediaItem[];
  model3d: Product3DModelData | null;
  sizes: VariantSizeItem[];
}

export interface StoreProduct {
  id: number;
  slug: string;
  name: string;
  description: string;
  category: { id: number; name: string; slug: string } | null;
  brand: { id: number; name: string } | null;
  basePrice: number;
  compareAtPrice: number | null;
  currency: 'PKR';
  has3d: boolean;
  isNewArrival?: boolean;
  variants: ProductVariantItem[];
}

export interface CartItem {
  variantSizeId: number;
  productId: number;
  productSlug: string;
  productName: string;
  colorName: string;
  colorHex: string;
  size: string;
  sku: string;
  imageUrl: string;
  unitPrice: number;
  quantity: number;
  maxStock: number;
}
