<template>
  <q-page class="q-pa-md q-pa-lg-xl">
    <div class="row q-col-gutter-xl justify-center">
      <!-- COLUMNA IZQUIERDA: TAREAS TEMPORALES DESTACADAS (P1) -->
      <div class="col-12 col-md-7">
        <div class="q-mb-md">
          <h4 class="text-h4 text-weight-bold text-secondary q-my-none">
            Oportunidades Temporales UAJMS
          </h4>
          <p class="text-subtitle1 text-grey-7 q-mt-xs">
            Conecta tu talento universitario con requerimientos reales desde 1 hora hasta 1 año y obtén experiencia certificada.
          </p>
        </div>

        <q-input
          v-model="filtroBusqueda"
          outlined
          dense
          bg-color="white"
          placeholder="Buscar por área, tecnología o palabra clave..."
          class="q-mb-md"
          @keyup.enter="cargarTareas"
        >
          <template #append>
            <q-btn flat round icon="search" @click="cargarTareas" />
          </template>
        </q-input>

        <div v-if="cargandoTareas" class="text-center q-pa-lg">
          <q-spinner color="primary" size="40px" />
        </div>

        <div v-else-if="tareas.length === 0" class="text-center q-pa-lg bg-white rounded-borders shadow-1">
          <q-icon name="work_off" size="48px" color="grey-5" />
          <p class="text-grey-7 q-mt-sm">No hay tareas disponibles con ese criterio en este momento.</p>
        </div>

        <div v-else class="q-gutter-md">
          <q-card v-for="tarea in tareas" :key="tarea.idTarea" flat bordered class="bg-white">
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-h6 text-primary text-weight-bold">{{ tarea.titulo }}</div>
                <q-badge color="secondary" class="q-pa-xs">
                  <q-icon name="schedule" size="14px" class="q-mr-xs" />
                  {{ tarea.duracionHoras }} horas
                </q-badge>
              </div>
              <div class="text-caption text-grey-7 q-mb-sm">
                Publicado por: <strong>{{ tarea.nombreOferente }}</strong>
              </div>
              <p class="text-body2 text-grey-9 q-mb-sm">{{ tarea.descripcion }}</p>
              <div class="text-caption">
                <span class="text-weight-bold">Conocimientos requeridos:</span>
                <q-chip
                  v-for="(skill, idx) in tarea.conocimientosReq.split(',')"
                  :key="idx"
                  dense
                  color="red-1"
                  text-color="primary"
                  size="sm"
                >
                  {{ skill.trim() }}
                </q-chip>
              </div>
            </q-card-section>
          </q-card>
        </div>
      </div>

      <!-- COLUMNA DERECHA: ACCESO Y REGISTRO POR ROL (P1) -->
      <div class="col-12 col-md-5">
        <q-card flat bordered class="bg-white shadow-2">
          <q-tabs
            v-model="modoFormulario"
            dense
            class="text-grey"
            active-color="primary"
            indicator-color="primary"
            align="justify"
          >
            <q-tab name="login" label="Iniciar Sesión" icon="login" />
            <q-tab name="registro" label="Crear Cuenta" icon="person_add" />
          </q-tabs>

          <q-separator />

          <q-tab-panels v-model="modoFormulario" animated>
            <!-- PANEL INICIAR SESIÓN (R2) -->
            <q-tab-panel name="login">
              <q-form @submit.prevent="procesarLogin" class="q-gutter-md">
                <div class="text-subtitle1 text-weight-bold text-secondary">
                  Ingresa a tu cuenta
                </div>

                <q-input
                  v-model="loginForm.correo"
                  label="Correo electrónico"
                  type="email"
                  outlined
                  dense
                  :rules="[(val) => !!val || 'Ingresa tu correo']"
                />

                <q-input
                  v-model="loginForm.password"
                  label="Contraseña"
                  :type="mostrarPass ? 'text' : 'password'"
                  outlined
                  dense
                  :rules="[(val) => !!val || 'Ingresa tu contraseña']"
                >
                  <template #append>
                    <q-icon
                      :name="mostrarPass ? 'visibility_off' : 'visibility'"
                      class="cursor-pointer"
                      @click="mostrarPass = !mostrarPass"
                    />
                  </template>
                </q-input>

                <q-btn
                  type="submit"
                  color="primary"
                  label="Ingresar"
                  class="full-width"
                  :loading="enviando"
                />
              </q-form>
            </q-tab-panel>

            <!-- PANEL REGISTRARSE (R1) -->
            <q-tab-panel name="registro">
              <q-form @submit.prevent="procesarRegistro" class="q-gutter-sm">
                <div class="text-subtitle2 text-weight-bold text-secondary">
                  Selecciona tu perfil en la plataforma:
                </div>

                <q-btn-toggle
                  v-model="registroForm.rol"
                  spread
                  no-caps
                  unelevated
                  toggle-color="primary"
                  color="grey-3"
                  text-color="dark"
                  :options="[
                    { label: 'Consultor Casual UAJMS', value: 'CONSULTOR_CASUAL' },
                    { label: 'Oferente', value: 'OFERENTE' },
                  ]"
                  class="q-mb-md"
                />

                <q-input
                  v-model="registroForm.correo"
                  label="Correo electrónico *"
                  type="email"
                  outlined
                  dense
                  :rules="[(val) => !!val || 'Obligatorio']"
                />

                <q-input
                  v-model="registroForm.password"
                  label="Contraseña (mín. 6 caracteres) *"
                  type="password"
                  outlined
                  dense
                  :rules="[(val) => (val && val.length >= 6) || 'Mínimo 6 caracteres']"
                />

                <!-- CAMPOS DE CONSULTOR CASUAL (ESTUDIANTE) -->
                <template v-if="registroForm.rol === 'CONSULTOR_CASUAL'">
                  <q-input
                    v-model="registroForm.nombres"
                    label="Nombres *"
                    outlined
                    dense
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                  <div class="row q-col-gutter-sm">
                    <div class="col-6">
                      <q-input
                        v-model="registroForm.apellidoPaterno"
                        label="Apellido Paterno *"
                        outlined
                        dense
                        :rules="[(val) => !!val || 'Obligatorio']"
                      />
                    </div>
                    <div class="col-6">
                      <q-input
                        v-model="registroForm.apellidoMaterno"
                        label="Apellido Materno (Opcional)"
                        outlined
                        dense
                      />
                    </div>
                  </div>
                  <q-input
                    v-model="registroForm.carrera"
                    label="Carrera UAJMS *"
                    outlined
                    dense
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                  <q-input
                    v-model="registroForm.avanceAcademico"
                    label="Semestre / Avance Académico *"
                    placeholder="Ej. 8vo Semestre"
                    outlined
                    dense
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                  <q-input
                    v-model="registroForm.habilidades"
                    label="Conocimientos y habilidades (separados por coma)"
                    placeholder="Ej. Java, Contabilidad, AutoCAD"
                    outlined
                    dense
                  />
                </template>

                <!-- CAMPOS DE OFERENTE -->
                <template v-else>
                  <q-select
                    v-model="registroForm.tipoOferente"
                    :options="[
                      { label: 'Persona Natural', value: 'PERSONA_NATURAL' },
                      { label: 'Persona Jurídica / Empresa', value: 'PERSONA_JURIDICA' },
                    ]"
                    emit-value
                    map-options
                    label="Tipo de Oferente *"
                    outlined
                    dense
                  />
                  <q-input
                    v-model="registroForm.razonSocial"
                    label="Nombre completo o Razón Social *"
                    outlined
                    dense
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                  <q-input
                    v-model="registroForm.contacto"
                    label="Teléfono / Celular de contacto *"
                    outlined
                    dense
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                </template>

                <q-btn
                  type="submit"
                  color="primary"
                  label="Registrarme"
                  class="full-width q-mt-md"
                  :loading="enviando"
                />
              </q-form>
            </q-tab-panel>
          </q-tab-panels>
        </q-card>
      </div>
    </div>
  </q-page>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useQuasar } from 'quasar';
//import { api } from 'src/boot/axios';
//import { useAuthStore, type RegistroPayload } from 'src/stores/auth-store';
import { api } from '@/boot/axios';
import { useAuthStore, type RegistroPayload } from '@/stores/auth-store';


interface TareaPublica {
  idTarea: number;
  titulo: string;
  descripcion: string;
  conocimientosReq: string;
  duracionHoras: number;
  nombreOferente: string;
}

const router = useRouter();
const $q = useQuasar();
const authStore = useAuthStore();

const tareas = ref<TareaPublica[]>([]);
const filtroBusqueda = ref('');
const cargandoTareas = ref(false);

const modoFormulario = ref<'login' | 'registro'>('login');
const mostrarPass = ref(false);
const enviando = ref(false);

const loginForm = ref({
  correo: '',
  password: '',
});

const registroForm = ref<RegistroPayload>({
  correo: '',
  password: '',
  rol: 'CONSULTOR_CASUAL',
  tipoOferente: 'PERSONA_NATURAL',
  razonSocial: '',
  contacto: '',
  nombres: '',
  apellidoPaterno: '',
  apellidoMaterno: '',
  carrera: '',
  avanceAcademico: '',
  habilidades: '',
});

async function cargarTareas() {
  cargandoTareas.value = true;
  try {
    const { data } = await api.get('/tareas/publicas', {
      params: { busqueda: filtroBusqueda.value || undefined },
    });
    tareas.value = data;
  } catch {
    $q.notify({ type: 'negative', message: 'No se pudieron cargar las tareas públicas.' });
  } finally {
    cargandoTareas.value = false;
  }
}

function redirigirPorRol(rol: string) {
  if (rol === 'OFERENTE') void router.push({ name: 'panel-oferente' });
  else if (rol === 'CONSULTOR_CASUAL') void router.push({ name: 'panel-consultor' });
  else if (rol === 'ADMINISTRADOR') void router.push({ name: 'panel-admin' });
}

async function procesarLogin() {
  enviando.value = true;
  try {
    const res = await authStore.login(loginForm.value.correo, loginForm.value.password);
    $q.notify({ type: 'positive', message: 'Bienvenido a Consultoría UAJMS' });
    redirigirPorRol(res.rol);
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Credenciales incorrectas';
    $q.notify({ type: 'negative', message: msg });
  } finally {
    enviando.value = false;
  }
}

async function procesarRegistro() {
  enviando.value = true;
  try {
    const res = await authStore.registrar(registroForm.value);
    $q.notify({ type: 'positive', message: 'Cuenta creada exitosamente' });
    redirigirPorRol(res.rol);
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Error al registrar cuenta';
    $q.notify({ type: 'negative', message: msg });
  } finally {
    enviando.value = false;
  }
}

onMounted(() => {
  void cargarTareas();
});
</script>
