import { usePermissionStore } from '@/stores/permission';

export function hasPerm(code) {
  if (!code) return true;
  const permissionStore = usePermissionStore();
  const permissions = permissionStore.permissionCodes || [];
  return permissions.includes(code);
}
