import { defineRouter } from '#q-app';
import {
  createMemoryHistory,
  createRouter,
  createWebHashHistory,
  createWebHistory,
} from 'vue-router';

import routes from './routes';

/*
 * If not building with SSR mode, you can
 * directly export the Router instantiation;
 *
 * The function below can be async too; either use
 * async/await or return a Promise which resolves
 * with the Router instance.
 */

export default defineRouter((/* { store, ssrContext } */) => {
  const createHistory = import.meta.env.QUASAR_SERVER
    ? createMemoryHistory
    : import.meta.env.QUASAR_VUE_ROUTER_MODE === 'history'
      ? createWebHistory
      : createWebHashHistory;

  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,

    // Leave this as is and make changes in quasar.conf.js instead!
    // quasar.conf.js -> build -> vueRouterMode
    // quasar.conf.js -> build -> publicPath
    history: createHistory(import.meta.env.QUASAR_VUE_ROUTER_BASE),
  });

    Router.beforeEach((to) => {
    const token = localStorage.getItem('token');
    const usuarioRaw = localStorage.getItem('usuario');
    const usuario = usuarioRaw ? JSON.parse(usuarioRaw) : null;

    if (to.meta.requiereAuth && !token) {
      return { name: 'inicio' };
    }

    if (to.meta.rol && usuario?.rol !== to.meta.rol) {
      if (usuario?.rol === 'OFERENTE') return { name: 'panel-oferente' };
      if (usuario?.rol === 'CONSULTOR_CASUAL') return { name: 'panel-consultor' };
      if (usuario?.rol === 'ADMINISTRADOR') return { name: 'panel-admin' };
      return { name: 'inicio' };
    }

    return true;
  });


  return Router;
});
