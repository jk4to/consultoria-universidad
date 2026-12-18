<template>
  <q-page class="q-pa-md q-pa-lg-xl">
    <div class="row q-col-gutter-lg">
      <!-- MENÚ LATERAL DEL OFERENTE (Wireframe P2) -->
      <div class="col-12 col-md-3">
        <q-card flat bordered class="bg-white">
          <q-card-section class="bg-secondary text-white">
            <div class="text-subtitle1 text-weight-bold">
              {{ perfil?.razonSocial || 'Panel del Oferente' }}
            </div>
            <div class="text-caption">
              <q-badge :color="perfil?.verificado ? 'positive' : 'warning'">
                {{ perfil?.verificado ? 'Oferente Verificado' : 'Pendiente de Verificación' }}
              </q-badge>
            </div>
          </q-card-section>

          <q-list separator>
            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'publicar'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'publicar'"
            >
              <q-item-section avatar><q-icon name="add_circle" /></q-item-section>
              <q-item-section>Publicar Tarea (1h - 1 año)</q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'publicaciones'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'publicaciones'"
            >
              <q-item-section avatar><q-icon name="list_alt" /></q-item-section>
              <q-item-section>Mis Publicaciones</q-item-section>
              <q-item-section side>
                <q-badge color="primary" :label="publicaciones.length" />
              </q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'evaluaciones'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'evaluaciones'"
            >
              <q-item-section avatar><q-icon name="star_rate" /></q-item-section>
              <q-item-section>Evaluaciones Pendientes</q-item-section>
              <q-item-section side>
                <q-badge color="accent" :label="tareasPorEvaluar.length" />
              </q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'perfil'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'perfil'"
            >
              <q-item-section avatar><q-icon name="business" /></q-item-section>
              <q-item-section>Mi Perfil Oferente</q-item-section>
            </q-item>
          </q-list>
        </q-card>
      </div>

      <!-- CONTENIDO PRINCIPAL -->
      <div class="col-12 col-md-9">
        <!-- 1. PUBLICAR NUEVA TAREA O CONTRATO (R6) -->
        <q-card v-if="seccionActiva === 'publicar'" flat bordered class="bg-white">
          <q-card-section>
            <div class="text-h5 text-weight-bold text-secondary">
              Publicar Nueva Tarea o Contrato Temporal
            </div>
            <div class="text-caption text-grey-7">
              Define los requerimientos y la duración estimada desde 1 hora hasta 1 año (8760 horas).
            </div>
          </q-card-section>

          <q-separator />

          <q-card-section>
            <q-form @submit.prevent="publicarTarea" class="q-gutter-md">
              <q-input
                v-model="formTarea.titulo"
                label="Título de la Tarea o Contrato *"
                placeholder="Ej. Desarrollo de Módulo Contable o Soporte Técnico"
                outlined
                :rules="[(val) => !!val || 'El título es obligatorio']"
              />

              <q-input
                v-model="formTarea.descripcion"
                label="Descripción detallada de actividades *"
                type="textarea"
                rows="3"
                outlined
                :rules="[(val) => !!val || 'La descripción es obligatoria']"
              />

              <q-input
                v-model="formTarea.entregables"
                label="Entregables esperados al concluir *"
                placeholder="Ej. Informe técnico, código fuente, planos digitales..."
                outlined
                :rules="[(val) => !!val || 'Los entregables son obligatorios']"
              />

              <q-input
                v-model="formTarea.conocimientosReq"
                label="Conocimientos y habilidades requeridas (separados por coma) *"
                placeholder="Ej. Excel Avanzado, Contabilidad, Java, AutoCAD"
                outlined
                :rules="[(val) => !!val || 'Indica al menos un conocimiento requerido']"
              />

              <div class="row q-col-gutter-md items-center">
                <div class="col-12 col-sm-6">
                  <q-input
                    v-model.number="formTarea.duracionHoras"
                    label="Duración total en horas (1 a 8760) *"
                    type="number"
                    outlined
                    :rules="[
                      (val) => (val >= 1 && val <= 8760) || 'Debe estar entre 1 y 8760 horas',
                    ]"
                  />
                </div>
                <div class="col-12 col-sm-6">
                  <div class="text-caption text-grey-7 q-mb-xs">Atajos rápidos de duración:</div>
                  <div class="q-gutter-xs">
                    <q-btn size="sm" outline color="secondary" label="1 hora" @click="formTarea.duracionHoras = 1" />
                    <q-btn size="sm" outline color="secondary" label="1 semana (40h)" @click="formTarea.duracionHoras = 40" />
                    <q-btn size="sm" outline color="secondary" label="1 mes (160h)" @click="formTarea.duracionHoras = 160" />
                    <q-btn size="sm" outline color="secondary" label="6 meses (960h)" @click="formTarea.duracionHoras = 960" />
                    <q-btn size="sm" outline color="secondary" label="1 año (8760h)" @click="formTarea.duracionHoras = 8760" />
                  </div>
                </div>
              </div>

              <div class="row justify-end q-mt-md">
                <q-btn
                  type="submit"
                  color="primary"
                  icon="publish"
                  label="Publicar Convocatoria"
                  :loading="guardando"
                />
              </div>
            </q-form>
          </q-card-section>
        </q-card>

        <!-- 2. MIS PUBLICACIONES Y REVISIÓN DE POSTULANTES (R7, R10) -->
        <div v-else-if="seccionActiva === 'publicaciones'" class="q-gutter-md">
          <div class="row items-center justify-between">
            <div class="text-h5 text-weight-bold text-secondary">Mis Publicaciones</div>
            <q-btn color="primary" icon="add" label="Nueva Tarea" @click="seccionActiva = 'publicar'" />
          </div>

          <q-card v-if="publicaciones.length === 0" flat bordered class="bg-white q-pa-lg text-center">
            <q-icon name="assignment" size="48px" color="grey-5" />
            <p class="text-grey-7 q-mt-sm">Aún no has publicado ninguna tarea o contrato.</p>
          </q-card>

          <q-card v-for="tarea in publicaciones" :key="tarea.idTarea" flat bordered class="bg-white">
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-h6 text-primary text-weight-bold">{{ tarea.titulo }}</div>
                <q-badge :color="colorEstado(tarea.estado)" class="q-pa-xs">
                  {{ tarea.estado }}
                </q-badge>
              </div>
              <div class="text-caption text-grey-7 q-mb-sm">
                Duración: <strong>{{ tarea.duracionHoras }} horas</strong> | Requerimientos: {{ tarea.conocimientosReq }}
              </div>
              <p class="text-body2 q-mb-none">{{ tarea.descripcion }}</p>
            </q-card-section>

            <q-separator />

            <q-card-actions align="right" class="q-px-md">
              <q-btn
                v-if="tarea.estado === 'ABIERTA'"
                flat
                color="secondary"
                icon="people"
                label="Ver Postulantes y Adjudicar"
                @click="abrirModalPostulantes(tarea)"
              />
              <q-btn
                v-if="tarea.estado === 'ABIERTA'"
                flat
                color="info"
                icon="edit"
                label="Editar"
                @click="abrirModalEditar(tarea)"
              />
              <q-btn
                v-if="tarea.estado === 'ABIERTA'"
                flat
                color="negative"
                icon="cancel"
                label="Cerrar Convocatoria"
                @click="confirmarCerrarTarea(tarea.idTarea)"
              />
              <q-btn
                v-if="['ADJUDICADA', 'EN_EJECUCION', 'EN_REVISION'].includes(tarea.estado)"
                unelevated
                color="accent"
                icon="rate_review"
                label="Concluir y Evaluar Desempeño"
                @click="abrirModalEvaluacion(tarea)"
              />
            </q-card-actions>
          </q-card>
        </div>

        <!-- 3. EVALUACIONES PENDIENTES (Wireframe P4 - R12) -->
        <div v-else-if="seccionActiva === 'evaluaciones'" class="q-gutter-md">
          <div class="text-h5 text-weight-bold text-secondary">
            Tareas Adjudicadas y Pendientes de Evaluación
          </div>

          <q-card v-if="tareasPorEvaluar.length === 0" flat bordered class="bg-white q-pa-lg text-center">
            <q-icon name="check_circle" size="48px" color="positive" />
            <p class="text-grey-7 q-mt-sm">No tienes tareas pendientes de evaluación en este momento.</p>
          </q-card>

          <q-card v-for="tarea in tareasPorEvaluar" :key="tarea.idTarea" flat bordered class="bg-white">
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-h6 text-secondary text-weight-bold">{{ tarea.titulo }}</div>
                <q-badge :color="colorEstado(tarea.estado)">{{ tarea.estado }}</q-badge>
              </div>
              <div class="text-caption text-grey-7 q-mt-xs">
                Duración: {{ tarea.duracionHoras }} horas | Snapshot de conocimientos: {{ tarea.conocimientosAdjudicados }}
              </div>
            </q-card-section>
            <q-card-actions align="right">
              <q-btn
                color="primary"
                icon="star"
                label="Evaluar Cumplimiento y Desempeño"
                @click="abrirModalEvaluacion(tarea)"
              />
            </q-card-actions>
          </q-card>
        </div>

        <!-- 4. MI PERFIL OFERENTE (R4) -->
        <q-card v-else-if="seccionActiva === 'perfil' && perfil" flat bordered class="bg-white">
          <q-card-section>
            <div class="text-h5 text-weight-bold text-secondary">Mi Perfil de Oferente</div>
            <div class="text-caption text-grey-7">Mantén actualizados tus datos institucionales o de contacto.</div>
          </q-card-section>
          <q-separator />
          <q-card-section>
            <q-form @submit.prevent="guardarPerfil" class="q-gutter-md">
              <q-select
                v-model="perfil.tipoOferente"
                :options="[
                  { label: 'Persona Natural', value: 'PERSONA_NATURAL' },
                  { label: 'Persona Jurídica / Empresa', value: 'PERSONA_JURIDICA' },
                ]"
                emit-value
                map-options
                label="Tipo de Oferente *"
                outlined
              />
              <q-input
                v-model="perfil.razonSocial"
                label="Nombre completo o Razón Social *"
                outlined
                :rules="[(val) => !!val || 'Obligatorio']"
              />
              <q-input
                v-model="perfil.contacto"
                label="Teléfono / Medio de Contacto *"
                outlined
                :rules="[(val) => !!val || 'Obligatorio']"
              />
              <div class="row justify-end">
                <q-btn type="submit" color="primary" icon="save" label="Guardar Cambios" :loading="guardando" />
              </div>
            </q-form>
          </q-card-section>
        </q-card>
      </div>
    </div>

    <!-- MODAL 1: POSTULANTES Y ADJUDICACIÓN (Wireframe P2 - R10) -->
    <q-dialog v-model="modalPostulantes" persistent>
      <q-card style="min-width: 600px; max-width: 90vw">
        <q-card-section class="bg-secondary text-white row items-center">
          <div class="text-h6">Postulantes: {{ tareaSeleccionada?.titulo }}</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section v-if="cargandoPostulantes" class="text-center q-pa-lg">
          <q-spinner color="primary" size="36px" />
        </q-card-section>

        <q-card-section v-else-if="postulantes.length === 0" class="text-center q-pa-lg">
          <q-icon name="person_search" size="48px" color="grey-5" />
          <p class="text-grey-7 q-mt-sm">Aún no hay estudiantes postulados a esta convocatoria.</p>
        </q-card-section>

        <q-card-section v-else class="q-gutter-md" style="max-height: 65vh; overflow-y: auto">
          <q-card v-for="post in postulantes" :key="post.idPostulacion" flat bordered>
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-subtitle1 text-weight-bold text-primary">
                  {{ post.nombresConsultor }} {{ post.apellidoPaternoConsultor }} {{ post.apellidoMaternoConsultor || '' }}
                </div>
                <q-chip color="amber-2" text-color="dark" icon="star" size="sm">
                  Promedio Ponderado: {{ post.promedioPonderadoConsultor || 0 }} / 100
                </q-chip>
              </div>
              <div class="text-caption text-grey-8">
                <strong>Carrera UAJMS:</strong> {{ post.carreraConsultor }} ({{ post.avanceAcademicoConsultor }})
              </div>
              <div class="text-caption text-grey-8 q-mt-xs">
                <strong>Conocimientos adquiridos:</strong> {{ post.habilidadesConsultor || 'No registrados' }}
              </div>
              <div v-if="post.mensaje" class="bg-grey-2 q-pa-sm rounded-borders q-mt-sm text-body2">
                "{{ post.mensaje }}"
              </div>
            </q-card-section>
            <q-card-actions align="right">
              <q-btn
                color="positive"
                icon="how_to_reg"
                label="Adjudicar Tarea"
                @click="adjudicar(post.idPostulacion)"
              />
            </q-card-actions>
          </q-card>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- MODAL 2: EDITAR TAREA (R7.1) -->
    <q-dialog v-model="modalEditar">
      <q-card style="min-width: 500px; max-width: 90vw">
        <q-card-section class="bg-info text-white row items-center">
          <div class="text-h6">Editar Convocatoria</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>
        <q-card-section>
          <q-form @submit.prevent="guardarEdicionTarea" class="q-gutter-sm">
            <q-input v-model="formEditar.titulo" label="Título *" outlined dense />
            <q-input v-model="formEditar.descripcion" label="Descripción *" type="textarea" rows="3" outlined dense />
            <q-input v-model="formEditar.entregables" label="Entregables *" outlined dense />
            <q-input v-model="formEditar.conocimientosReq" label="Conocimientos requeridos *" outlined dense />
            <q-input v-model.number="formEditar.duracionHoras" label="Duración en horas (1 a 8760) *" type="number" outlined dense />
            <div class="row justify-end q-mt-md">
              <q-btn type="submit" color="info" label="Actualizar" />
            </div>
          </q-form>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- MODAL 3: EVALUAR CUMPLIMIENTO Y DESEMPEÑO (Wireframe P4 - R12) -->
    <q-dialog v-model="modalEvaluacion" persistent>
      <q-card style="min-width: 500px; max-width: 90vw">
        <q-card-section class="bg-primary text-white row items-center">
          <div class="text-h6">Evaluar Cumplimiento y Desempeño</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section class="q-gutter-md">
          <div>
            <div class="text-caption text-grey-7">Tarea / Contrato concluido:</div>
            <div class="text-subtitle1 text-weight-bold">{{ tareaSeleccionada?.titulo }}</div>
          </div>

          <div>
            <div class="text-subtitle2 q-mb-xs">
              Calificación de Desempeño: <strong class="text-primary text-h6">{{ formEval.calificacion }} / 100 pts</strong>
            </div>
            <q-slider
              v-model="formEval.calificacion"
              :min="1"
              :max="100"
              label
              color="primary"
            />
          </div>

          <q-input
            v-model="formEval.observaciones"
            label="Observaciones de cumplimiento (calidad, puntualidad, aporte)"
            type="textarea"
            rows="3"
            outlined
          />
        </q-card-section>

        <q-card-actions align="right" class="q-pa-md">
          <q-btn flat label="Cancelar" v-close-popup />
          <q-btn
            color="positive"
            icon="check_circle"
            label="Concluir y Guardar Evaluación"
            :loading="guardando"
            @click="enviarEvaluacion"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useQuasar } from 'quasar';
import { api } from '@/boot/axios';

interface PerfilOferente {
  idOferente: number;
  tipoOferente: string;
  razonSocial: string;
  contacto: string;
  verificado: boolean;
}

interface Tarea {
  idTarea: number;
  titulo: string;
  descripcion: string;
  entregables: string;
  conocimientosReq: string;
  conocimientosAdjudicados?: string;
  duracionHoras: number;
  estado: string;
}

interface Postulante {
  idPostulacion: number;
  mensaje: string;
  nombresConsultor: string;
  apellidoPaternoConsultor: string;
  apellidoMaternoConsultor?: string;
  carreraConsultor: string;
  avanceAcademicoConsultor: string;
  habilidadesConsultor?: string;
  promedioPonderadoConsultor?: number;
}

const $q = useQuasar();

const seccionActiva = ref<'publicar' | 'publicaciones' | 'evaluaciones' | 'perfil'>('publicaciones');
const perfil = ref<PerfilOferente | null>(null);
const publicaciones = ref<Tarea[]>([]);
const guardando = ref(false);

const formTarea = ref({
  titulo: '',
  descripcion: '',
  entregables: '',
  conocimientosReq: '',
  duracionHoras: 40,
});

// Postulantes y Adjudicación
const modalPostulantes = ref(false);
const cargandoPostulantes = ref(false);
const tareaSeleccionada = ref<Tarea | null>(null);
const postulantes = ref<Postulante[]>([]);

// Edición
const modalEditar = ref(false);
const formEditar = ref({
  idTarea: 0,
  titulo: '',
  descripcion: '',
  entregables: '',
  conocimientosReq: '',
  duracionHoras: 1,
});

// Evaluación (P4)
const modalEvaluacion = ref(false);
const formEval = ref({
  calificacion: 90,
  observaciones: '',
});

const tareasPorEvaluar = computed(() =>
  publicaciones.value.filter((t) => ['ADJUDICADA', 'EN_EJECUCION', 'EN_REVISION'].includes(t.estado))
);

function colorEstado(estado: string) {
  switch (estado) {
    case 'ABIERTA': return 'positive';
    case 'ADJUDICADA': return 'info';
    case 'EN_EJECUCION': return 'primary';
    case 'EN_REVISION': return 'accent';
    case 'FINALIZADA': return 'secondary';
    default: return 'grey';
  }
}

async function cargarDatos() {
  try {
    const [resPerfil, resTareas] = await Promise.all([
      api.get('/perfiles/oferente/mi-perfil'),
      api.get('/tareas/mis-publicaciones'),
    ]);
    perfil.value = resPerfil.data;
    publicaciones.value = resTareas.data;
  } catch {
    $q.notify({ type: 'negative', message: 'Error al cargar datos del oferente.' });
  }
}

async function publicarTarea() {
  guardando.value = true;
  try {
    await api.post('/tareas', formTarea.value);
    $q.notify({ type: 'positive', message: 'Tarea o contrato publicado correctamente.' });
    formTarea.value = { titulo: '', descripcion: '', entregables: '', conocimientosReq: '', duracionHoras: 40 };
    seccionActiva.value = 'publicaciones';
    await cargarDatos();
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Error al publicar';
    $q.notify({ type: 'negative', message: msg });
  } finally {
    guardando.value = false;
  }
}

async function abrirModalPostulantes(tarea: Tarea) {
  tareaSeleccionada.value = tarea;
  modalPostulantes.value = true;
  cargandoPostulantes.value = true;
  try {
    const { data } = await api.get(`/postulaciones/tarea/${tarea.idTarea}/postulantes`);
    postulantes.value = data;
  } catch {
    $q.notify({ type: 'negative', message: 'No se pudieron cargar los postulantes.' });
  } finally {
    cargandoPostulantes.value = false;
  }
}

async function adjudicar(idPostulacion: number) {
  if (!tareaSeleccionada.value) return;
  try {
    await api.post(`/postulaciones/tarea/${tareaSeleccionada.value.idTarea}/adjudicar/${idPostulacion}`);
    $q.notify({ type: 'positive', message: 'Tarea adjudicada exitosamente. Se registró el snapshot de conocimientos.' });
    modalPostulantes.value = false;
    await cargarDatos();
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Error al adjudicar';
    $q.notify({ type: 'negative', message: msg });
  }
}

function abrirModalEditar(tarea: Tarea) {
  formEditar.value = { ...tarea };
  modalEditar.value = true;
}

async function guardarEdicionTarea() {
  try {
    await api.put(`/tareas/${formEditar.value.idTarea}`, formEditar.value);
    $q.notify({ type: 'positive', message: 'Convocatoria actualizada.' });
    modalEditar.value = false;
    await cargarDatos();
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Error al editar';
    $q.notify({ type: 'negative', message: msg });
  }
}

function confirmarCerrarTarea(idTarea: number) {
  $q.dialog({
    title: 'Cerrar Convocatoria',
    message: '¿Estás seguro de que deseas cancelar/cerrar esta convocatoria? Ya no recibirá postulaciones.',
    cancel: true,
    persistent: true,
  }).onOk(() => {
    void (async () => {
      try {
        await api.patch(`/tareas/${idTarea}/cerrar`);
        $q.notify({ type: 'info', message: 'Convocatoria cerrada.' });
        await cargarDatos();
      } catch {
        $q.notify({ type: 'negative', message: 'No se pudo cerrar la convocatoria.' });
      }
    })();
  });
}

function abrirModalEvaluacion(tarea: Tarea) {
  tareaSeleccionada.value = tarea;
  formEval.value = { calificacion: 90, observaciones: '' };
  modalEvaluacion.value = true;
}

async function enviarEvaluacion() {
  if (!tareaSeleccionada.value) return;
  guardando.value = true;
  try {
    await api.post(`/evaluaciones/tarea/${tareaSeleccionada.value.idTarea}`, formEval.value);
    $q.notify({ type: 'positive', message: 'Evaluación registrada y tarea finalizada.' });
    modalEvaluacion.value = false;
    await cargarDatos();
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Error al evaluar';
    $q.notify({ type: 'negative', message: msg });
  } finally {
    guardando.value = false;
  }
}

async function guardarPerfil() {
  if (!perfil.value) return;
  guardando.value = true;
  try {
    await api.put('/perfiles/oferente/mi-perfil', perfil.value);
    $q.notify({ type: 'positive', message: 'Perfil de oferente actualizado.' });
  } catch {
    $q.notify({ type: 'negative', message: 'Error al actualizar el perfil.' });
  } finally {
    guardando.value = false;
  }
}

onMounted(() => {
  void cargarDatos();
});
</script>
