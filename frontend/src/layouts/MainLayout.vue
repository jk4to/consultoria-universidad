<template>
  <q-layout view="hHh lpR fFf" class="bg-grey-2">
    <q-header elevated class="bg-primary text-white">
      <q-toolbar class="q-px-lg">
        <q-icon name="school" size="32px" class="q-mr-sm" />
        <q-toolbar-title class="text-weight-bold cursor-pointer" @click="irInicio">
          Consultoría UAJMS
          <span class="text-caption text-weight-regular q-ml-sm gt-xs">
            Intermediación Laboral Estudiantil
          </span>
        </q-toolbar-title>

        <q-space />

        <template v-if="!authStore.estaAutenticado">
          <q-btn flat label="Explorar Tareas" icon="work_outline" to="/" />
        </template>

        <template v-else>
          <q-btn
            v-if="authStore.esConsultor"
            flat
            icon="dashboard"
            label="Mi Panel Estudiante"
            :to="{ name: 'panel-consultor' }"
            class="q-mr-sm"
          />
          <q-btn
            v-if="authStore.esOferente"
            flat
            icon="business_center"
            label="Panel Oferente"
            :to="{ name: 'panel-oferente' }"
            class="q-mr-sm"
          />
          <q-btn
            v-if="authStore.esAdmin"
            flat
            icon="admin_panel_settings"
            label="Administración"
            :to="{ name: 'panel-admin' }"
            class="q-mr-sm"
          />

          <q-chip color="white" text-color="primary" icon="person" class="gt-xs">
            {{ authStore.usuario?.correo }}
          </q-chip>

          <q-btn
            flat
            round
            dense
            icon="logout"
            class="q-ml-sm"
            @click="salir"
          >
            <q-tooltip>Cerrar sesión</q-tooltip>
          </q-btn>
        </template>
      </q-toolbar>
    </q-header>

    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useQuasar } from 'quasar';
//import { useAuthStore } from 'src/stores/auth-store';
import { useAuthStore } from '@/stores/auth-store';


const router = useRouter();
const $q = useQuasar();
const authStore = useAuthStore();

function irInicio() {
  if (authStore.esConsultor) void router.push({ name: 'panel-consultor' });
  else if (authStore.esOferente) void router.push({ name: 'panel-oferente' });
  else if (authStore.esAdmin) void router.push({ name: 'panel-admin' });
  else void router.push({ name: 'inicio' });
}

function salir() {
  authStore.cerrarSesion();
  $q.notify({ type: 'info', message: 'Sesión cerrada correctamente.' });
  void router.push({ name: 'inicio' });
}
</script>
