import { transformRecordToOption } from '@/utils/common';

export const userStatusRecord: Record<Api.SystemManage.UserStatus, App.I18n.I18nKey> = {
  normal: 'page.manage.user.status.normal',
  disabled: 'page.manage.user.status.disabled',
  banned: 'page.manage.user.status.banned',
  cancelled: 'page.manage.user.status.cancelled'
};

export const userStatusOptions = transformRecordToOption(userStatusRecord);

export const userRoleRecord: Record<string, App.I18n.I18nKey> = {
  user: 'page.manage.user.roles.user',
  admin: 'page.manage.user.roles.admin'
};

export const userRoleOptions = transformRecordToOption(userRoleRecord);
