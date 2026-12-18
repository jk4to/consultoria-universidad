import type { RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      { path: '', name: 'inicio', component: () => import('@/pages/IndexPage.vue') },
      {
        path: 'oferente',
        name: 'panel-oferente',
        component: () => import('@/pages/OferentePage.vue'),
        meta: { requiereAuth: true, rol: 'OFERENTE' },
      },
      {
        path: 'consultor',
        name: 'panel-consultor',
        component: () => import('@/pages/ConsultorPage.vue'),
        meta: { requiereAuth: true, rol: 'CONSULTOR_CASUAL' },
      },
      {
        path: 'admin',
        name: 'panel-admin',
        component: () => import('@/pages/AdminPage.vue'),
        meta: { requiereAuth: true, rol: 'ADMINISTRADOR' },
      },
    ],
  },
  {
    path: '/:catchAll(.*)*',
    component: () => import('@/pages/ErrorNotFound.vue'),
  },
];

export default routes;
