import {
  LayoutDashboard,
  Package,
  PlusCircle,
  FolderTree,
  Award,
  Palette,
  Ruler,
  Image,
  Box,
  Boxes,
  Warehouse,
  ArrowLeftRight,
  AlertTriangle,
  ShoppingBag,
  Clock,
  Truck,
  CheckCircle2,
  XCircle,
  RotateCcw,
  CreditCard,
  Users,
  Ticket,
  Percent,
  Megaphone,
  Star,
  MapPin,
  BarChart3,
  UserCog,
  ShieldCheck,
  KeyRound,
  FileClock,
  Settings,
  type LucideIcon,
} from 'lucide-react';
import { PERMISSIONS } from './permissions';

export interface NavItem {
  label: string;
  path: string;
  icon: LucideIcon;
  permission?: string;
}

export interface NavGroup {
  title: string;
  items: NavItem[];
}

export const NAV_GROUPS: NavGroup[] = [
  {
    title: 'Overview',
    items: [
      { label: 'Dashboard', path: '/', icon: LayoutDashboard },
    ],
  },
  {
    title: 'Catalog Management',
    items: [
      { label: 'Products', path: '/products', icon: Package, permission: PERMISSIONS.PRODUCT_VIEW },
      { label: 'Add Product', path: '/products/new', icon: PlusCircle, permission: PERMISSIONS.PRODUCT_CREATE },
      { label: 'Categories', path: '/categories', icon: FolderTree, permission: PERMISSIONS.PRODUCT_VIEW },
      { label: 'Brands', path: '/brands', icon: Award, permission: PERMISSIONS.PRODUCT_VIEW },
      { label: 'Colors & Sizes', path: '/attributes', icon: Palette, permission: PERMISSIONS.PRODUCT_VIEW },
      { label: 'Product Media', path: '/media', icon: Image, permission: PERMISSIONS.PRODUCT_UPDATE },
      { label: '3D Assets', path: '/3d-assets', icon: Box, permission: PERMISSIONS.PRODUCT_UPDATE },
    ],
  },
  {
    title: 'Inventory',
    items: [
      { label: 'Inventory Overview', path: '/inventory', icon: Boxes, permission: PERMISSIONS.INVENTORY_VIEW },
      { label: 'Warehouses', path: '/warehouses', icon: Warehouse, permission: PERMISSIONS.INVENTORY_UPDATE },
      { label: 'Stock Movements', path: '/inventory/movements', icon: ArrowLeftRight, permission: PERMISSIONS.INVENTORY_VIEW },
      { label: 'Low Stock Alerts', path: '/inventory/low-stock', icon: AlertTriangle, permission: PERMISSIONS.INVENTORY_VIEW },
    ],
  },
  {
    title: 'Sales Management',
    items: [
      { label: 'All Orders', path: '/orders', icon: ShoppingBag, permission: PERMISSIONS.ORDER_VIEW },
      { label: 'Pending Orders', path: '/orders?status=PENDING', icon: Clock, permission: PERMISSIONS.ORDER_VIEW },
      { label: 'Shipped Orders', path: '/orders?status=SHIPPED', icon: Truck, permission: PERMISSIONS.ORDER_VIEW },
      { label: 'Delivered Orders', path: '/orders?status=DELIVERED', icon: CheckCircle2, permission: PERMISSIONS.ORDER_VIEW },
      { label: 'Cancelled Orders', path: '/orders?status=CANCELLED', icon: XCircle, permission: PERMISSIONS.ORDER_VIEW },
      { label: 'Returns & Refunds', path: '/returns', icon: RotateCcw, permission: PERMISSIONS.RETURN_MANAGE },
    ],
  },
  {
    title: 'Customers',
    items: [
      { label: 'All Customers', path: '/customers', icon: Users, permission: PERMISSIONS.CUSTOMER_VIEW },
    ],
  },
  {
    title: 'Marketing & Reviews',
    items: [
      { label: 'Coupons', path: '/marketing/coupons', icon: Ticket, permission: PERMISSIONS.COUPON_MANAGE },
      { label: 'Promotions & Banners', path: '/marketing/promotions', icon: Megaphone, permission: PERMISSIONS.PROMOTION_MANAGE },
      { label: 'Product Reviews', path: '/reviews', icon: Star, permission: PERMISSIONS.REVIEW_MODERATE },
    ],
  },
  {
    title: 'Shipping & Payments',
    items: [
      { label: 'Shipping & Couriers', path: '/shipping', icon: MapPin, permission: PERMISSIONS.SHIPPING_MANAGE },
      { label: 'Payment Methods', path: '/payments', icon: CreditCard, permission: PERMISSIONS.SETTINGS_PAYMENT_MANAGE },
    ],
  },
  {
    title: 'Analytics',
    items: [
      { label: 'Reports', path: '/analytics', icon: BarChart3, permission: PERMISSIONS.REPORT_VIEW },
    ],
  },
  {
    title: 'System Management',
    items: [
      { label: 'Staff Management', path: '/staff', icon: UserCog, permission: PERMISSIONS.USER_MANAGE },
      { label: 'Roles & Permissions', path: '/roles', icon: ShieldCheck, permission: PERMISSIONS.ROLE_MANAGE },
      { label: 'Activity Logs', path: '/audit-logs', icon: FileClock, permission: PERMISSIONS.AUDIT_VIEW },
      { label: 'Store Settings', path: '/settings', icon: Settings, permission: PERMISSIONS.SETTINGS_MANAGE },
    ],
  },
];

export { Ruler, Percent, KeyRound };
