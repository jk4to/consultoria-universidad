<template>
  <q-page class="q-pa-md q-pa-lg-xl">
    <!-- TARJETAS DE INDICADORES GLOBALES (R19.2) -->
    <div class="row q-col-gutter-md q-mb-lg">
      <div class="col-12 col-sm-6 col-md-3">
        <q-card flat bordered class="bg-white">
          <q-card-section class="row items-center">
            <q-icon name="group" size="40px" color="primary" class="q-mr-md" />
            <div>
              <div class="text-h5 text-weight-bold">{{ stats.totalUsuarios }}</div>
              <div class="text-caption text-grey-7">Usuarios Registrados</div>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-sm-6 col-md-3">
        <q-card flat bordered class="bg-white">
          <q-card-section class="row items-center">
            <q-icon name="work" size="40px" color="secondary" class="q-mr-md" />
            <div>
              <div class="text-h5 text-weight-bold">{{ stats.totalTareas }}</div>
              <div class="text-caption text-grey-7">Tareas y Contratos</div>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-sm-6 col-md-3">
        <q-card flat bordered class="bg-white">
          <q-card-section class="row items-center">
            <q-icon name="workspace_premium" size="40px" color="positive" class="q-mr-md" />
            <div>
              <div class="text-h5 text-weight-bold">{{ stats.totalCertificadosEmitidos }}</div>
              <div class="text-caption text-grey-7">Certificados Emitidos</div>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <div class="col-12 col-sm-6 col-md-3">
        <q-card flat bordered class="bg-white">
          <q-card-section class="row items-center">
            <q-icon name="report_problem" size="40px" color="warning" class="q-mr-md" />
            <div>
              <div class="text-h5 text-weight-bold">{{ stats.incidenciasPendientes }}</div>
              <div class="text-caption text-grey-7">Incidencias Pendientes</div>
            </div>
          </q-card-section>
        </q-card>
      </div>
    </div>

    <!-- PESTAÑAS DE GESTIÓN ADMINISTRATIVA (Wireframe P5) -->
    <q-card flat bordered class="bg-white">
      <q-tabs
        v-model="tabActiva"
        dense
        class="text-grey"
        active-color="primary"
        indicator-color="primary"
        align="left"
      >
        <q-tab name="usuarios" icon="manage_accounts" label="Gestión de Cuentas y Roles (R16)" />
        <q-tab name="moderacion" icon="gavel" label="Moderación de Publicaciones (R17)" />
        <q-tab name="eventos" icon="history" label="Incidencias y Logs de Auditoría (R18 - R19)" />
      </q-tabs>

      <q-separator />

      <q-tab-panels v-model="tabActiva" animated>
        <!-- 1. GESTIÓN DE CUENTAS Y ROLES (R16) -->
        <q-tab-panel name="usuarios">
          <div class="row q-col-gutter-sm q-mb-md">
            <div class="col-12 col-sm-5">
              <q-input
                v-model="filtroCorreo"
                outlined
                dense
                placeholder="Buscar por correo electrónico..."
                @keyup.enter="cargarUsuarios"
              >
                <template #append>
                  <q-btn flat round icon="search" @click="cargarUsuarios" />
                </template>
              </q-input>
            </div>
            <div class="col-12 col-sm-4">
              <q-select
                v-model="filtroRol"
                :options="[
                  { label: 'Todos los roles', value: '' },
                  { label: 'Consultores Casuales', value: 'CONSULTOR_CASUAL' },
                  { label: 'Oferentes', value: 'OFERENTE' },
                  { label: 'Administradores', value: 'ADMINISTRADOR' },
                ]"
                emit-value
                map-options
                outlined
                dense
                @update:model-value="cargarUsuarios"
              />
            </div>
            <div class="col-12 col-sm-3">
              <q-select
                v-model="filtroEstadoUsuario"
                :options="[
                  { label: 'Todos los estados', value: '' },
                  { label: 'Activos', value: 'ACTIVO' },
                  { label: 'Suspendidos', value: 'SUSPENDIDO' },
                  { label: 'Inactivos', value: 'INACTIVO' },
                ]"
                emit-value
                map-options
                outlined
                dense
                @update:model-value="cargarUsuarios"
              />
            </div>
          </div>

          <q-markup-table flat bordered>
            <thead class="bg-grey-2">
              <tr>
                <th class="text-left">ID</th>
                <th class="text-left">Correo</th>
                <th class="text-center">Rol</th>
                <th class="text-center">Estado</th>
                <th class="text-right">Acciones de Control</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="u in usuarios" :key="u.idUsuario">
                <td>{{ u.idUsuario }}</td>
                <td class="text-weight-bold">{{ u.correo }}</td>
                <td class="text-center">
                  <q-badge color="secondary">{{ u.rol }}</q-badge>
                </td>
                <td class="text-center">
                  <q-badge :color="u.estado === 'ACTIVO' ? 'positive' : 'negative'">
                    {{ u.estado }}
                  </q-badge>
                </td>
                <td class="text-right q-gutter-xs">
                  <q-btn
                    v-if="u.estado !== 'ACTIVO'"
                    size="sm"
                    color="positive"
                    label="Activar"
                    @click="cambiarEstadoUsuario(u.idUsuario, 'ACTIVO')"
                  />
                  <q-btn
                    v-if="u.estado === 'ACTIVO' && u.rol !== 'ADMINISTRADOR'"
                    size="sm"
                    color="negative"
                    label="Suspender"
                    @click="cambiarEstadoUsuario(u.idUsuario, 'SUSPENDIDO')"
                  />
                </td>
              </tr>
            </tbody>
          </q-markup-table>
        </q-tab-panel>

        <!-- 2. MODERACIÓN DE PUBLICACIONES (R17) -->
        <q-tab-panel name="moderacion">
          <div class="text-subtitle1 text-weight-bold text-secondary q-mb-sm">
            Convocatorias Publicadas Activas
          </div>

          <q-markup-table flat bordered>
            <thead class="bg-grey-2">
              <tr>
                <th class="text-left">ID</th>
                <th class="text-left">Título</th>
                <th class="text-left">Oferente</th>
                <th class="text-center">Duración</th>
                <th class="text-right">Moderación</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="t in tareasPublicas" :key="t.idTarea">
                <td>{{ t.idTarea }}</td>
                <td class="text-weight-bold">{{ t.titulo }}</td>
                <td>{{ t.nombreOferente }}</td>
                <td class="text-center">{{ t.duracionHoras }} h</td>
                <td class="text-right">
                  <q-btn
                    size="sm"
                    color="negative"
                    icon="block"
                    label="Dar de Baja"
                    @click="confirmarBajaTarea(t.idTarea)"
                  />
                </td>
              </tr>
            </tbody>
          </q-markup-table>
        </q-tab-panel>

        <!-- 3. INCIDENCIAS, QUEJAS Y LOGS DE AUDITORÍA (R18 & R19) -->
        <q-tab-panel name="eventos">
          <div class="row q-col-gutter-sm q-mb-md">
            <div class="col-12 col-sm-4">
              <q-select
                v-model="filtroTipoEvento"
                :options="[
                  { label: 'Todos los registros', value: '' },
                  { label: 'Incidencias / Quejas', value: 'INCIDENCIA' },
                  { label: 'Reportes de Moderación', value: 'MODERACION' },
                  { label: 'Logs de Auditoría', value: 'AUDITORIA' },
                ]"
                emit-value
                map-options
                outlined
                dense
                @update:model-value="cargarEventos"
              />
            </div>
          </div>

          <q-markup-table flat bordered>
            <thead class="bg-grey-2">
              <tr>
                <th class="text-left">Tipo</th>
                <th class="text-left">Detalle / Descripción</th>
                <th class="text-left">Usuario Vinculado</th>
                <th class="text-center">Estado</th>
                <th class="text-left">Resolución</th>
                <th class="text-right">Acción</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="ev in eventos" :key="ev.idRegistro">
                <td>
                  <q-badge :color="ev.tipoEvento === 'AUDITORIA' ? 'info' : 'warning'">
                    {{ ev.tipoEvento }}
                  </q-badge>
                </td>
                <td>{{ ev.descripcion }}</td>
                <td>{{ ev.correoUsuario || 'Sistema' }}</td>
                <td class="text-center">
                  <q-badge :color="ev.estado === 'ABIERTA' ? 'negative' : 'positive'">
                    {{ ev.estado }}
                  </q-badge>
                </td>
                <td>{{ ev.resolucion || 'Pendiente' }}</td>
                <td class="text-right">
                  <q-btn
                    v-if="ev.estado !== 'CERRADA' && ev.estado !== 'RESUELTA'"
                    size="sm"
                    color="primary"
                    label="Resolver"
                    @click="abrirModalResolver(ev)"
                  />
                </td>
              </tr>
            </tbody>
          </q-markup-table>
        </q-tab-panel>
      </q-tab-panels>
    </q-card>

    <!-- MODAL RESOLVER INCIDENCIA (R18.2) -->
    <q-dialog v-model="modalResolver" persistent>
      <q-card style="min-width: 450px; max-width: 90vw">
        <q-card-section class="bg-primary text-white row items-center">
          <div class="text-h6">Resolver Incidencia #{{ eventoSeleccionado?.idRegistro }}</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section class="q-gutter-md">
          <div class="text-body2 bg-grey-2 q-pa-sm rounded-borders">
            {{ eventoSeleccionado?.descripcion }}
          </div>

          <q-select
            v-model="formResolver.estado"
            :options="['EN_PROCESO', 'RESUELTA', 'CERRADA']"
            label="Nuevo Estado *"
            outlined
          />

          <q-input
            v-model="formResolver.resolucion"
            label="Detalle de la resolución aplicada *"
            type="textarea"
            rows="3"
            outlined
          />
        </q-card-section>

        <q-card-actions align="right" class="q-pa-md">
          <q-btn flat label="Cancelar" v-close-popup />
          <q-btn color="positive" label="Guardar Resolución" @click="guardarResolucion" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useQuasar } from 'quasar';
import { api } from '@/boot/axios';

interface UsuarioAdmin {
  idUsuario: number;
  correo: string;
  rol: string;
  estado: string;
}

interface TareaPublica {
  idTarea: number;
  titulo: string;
  nombreOferente: string;
  duracionHoras: number;
}

interface EventoAdmin {
  idRegistro: number;
  tipoEvento: string;
  descripcion: string;
  correoUsuario?: string;
  estado: string;
  resolucion?: string;
}

const $q = useQuasar();

const tabActiva = ref<'usuarios' | 'moderacion' | 'eventos'>('usuarios');
const stats = ref({
  totalUsuarios: 0,
  totalTareas: 0,
  totalCertificadosEmitidos: 0,
  incidenciasPendientes: 0,
});

// Usuarios
const usuarios = ref<UsuarioAdmin[]>([]);
const filtroCorreo = ref('');
const filtroRol = ref('');
const filtroEstadoUsuario = ref('');

// Moderación
const tareasPublicas = ref<TareaPublica[]>([]);

// Eventos / Incidencias
const eventos = ref<EventoAdmin[]>([]);
const filtroTipoEvento = ref('');
const modalResolver = ref(false);
const eventoSeleccionado = ref<EventoAdmin | null>(null);
const formResolver = ref({
  estado: 'RESUELTA',
  resolucion: '',
});

async function cargarDashboard() {
  const { data } = await api.get('/admin/dashboard');
  stats.value = data;
}

async function cargarUsuarios() {
  const { data } = await api.get('/admin/usuarios', {
    params: {
      busqueda: filtroCorreo.value || undefined,
      rol: filtroRol.value || undefined,
      estado: filtroEstadoUsuario.value || undefined,
    },
  });
  usuarios.value = data;
}

async function cambiarEstadoUsuario(idUsuario: number, estado: string) {
  try {
    await api.patch(`/admin/usuarios/${idUsuario}/estado`, null, { params: { estado } });
    $q.notify({ type: 'positive', message: `Cuenta actualizada a ${estado}` });
    await cargarUsuarios();
    await cargarEventos();
  } catch {
    $q.notify({ type: 'negative', message: 'Error al actualizar estado de cuenta.' });
  }
}

async function cargarTareas() {
  const { data } = await api.get('/tareas/publicas');
  tareasPublicas.value = data;
}

function confirmarBajaTarea(idTarea: number) {
  $q.dialog({
    title: 'Moderar Publicación',
    message: 'Ingresa el motivo por el cual se dará de baja esta convocatoria:',
    prompt: { model: 'Incumplimiento de términos institucionales', type: 'text' },
    cancel: true,
    persistent: true,
  }).onOk((motivo: string) => {
    void (async () => {
      try {
        await api.patch(`/admin/tareas/${idTarea}/moderar`, null, { params: { motivo } });
        $q.notify({ type: 'info', message: 'Publicación dada de baja correctamente.' });
        await cargarTareas();
        await cargarDashboard();
        await cargarEventos();
      } catch {
        $q.notify({ type: 'negative', message: 'Error al moderar publicación.' });
      }
    })();
  });
}

async function cargarEventos() {
  const { data } = await api.get('/admin/eventos', {
    params: { tipoEvento: filtroTipoEvento.value || undefined },
  });
  eventos.value = data;
}

function abrirModalResolver(ev: EventoAdmin) {
  eventoSeleccionado.value = ev;
  formResolver.value = { estado: 'RESUELTA', resolucion: '' };
  modalResolver.value = true;
}

async function guardarResolucion() {
  if (!eventoSeleccionado.value || !formResolver.value.resolucion.trim()) {
    $q.notify({ type: 'warning', message: 'Debes escribir una resolución.' });
    return;
  }
  try {
    await api.put(`/admin/eventos/${eventoSeleccionado.value.idRegistro}/resolver`, formResolver.value);
    $q.notify({ type: 'positive', message: 'Incidencia resuelta.' });
    modalResolver.value = false;
    await cargarEventos();
    await cargarDashboard();
  } catch {
    $q.notify({ type: 'negative', message: 'No se pudo guardar la resolución.' });
  }
}

onMounted(() => {
  void cargarDashboard();
  void cargarUsuarios();
  void cargarTareas();
  void cargarEventos();
});
</script>
