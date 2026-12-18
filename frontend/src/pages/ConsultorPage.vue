<template>
  <q-page class="q-pa-md q-pa-lg-xl">
    <div class="row q-col-gutter-lg">
      <!-- MENÚ LATERAL DEL CONSULTOR CASUAL (Wireframes P3 y P3.1) -->
      <div class="col-12 col-md-3">
        <q-card flat bordered class="bg-white">
          <q-card-section class="bg-primary text-white">
            <div class="text-subtitle1 text-weight-bold">
              {{ perfil?.nombres }} {{ perfil?.apellidoPaterno }}
            </div>
            <div class="text-caption">{{ perfil?.carrera || 'Estudiante UAJMS' }}</div>
            <div class="q-mt-xs">
              <q-badge color="amber-8" text-color="white">
                <q-icon name="star" size="12px" class="q-mr-xs" />
                Ponderado: {{ perfil?.promedioPonderado || 0 }} / 100
              </q-badge>
            </div>
          </q-card-section>

          <q-list separator>
            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'buscar'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'buscar'"
            >
              <q-item-section avatar><q-icon name="search" /></q-item-section>
              <q-item-section>Buscar Tareas</q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'postulaciones'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'postulaciones'"
            >
              <q-item-section avatar><q-icon name="send" /></q-item-section>
              <q-item-section>Mis Postulaciones</q-item-section>
              <q-item-section side>
                <q-badge color="secondary" :label="misPostulaciones.length" />
              </q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'adjudicadas'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'adjudicadas'"
            >
              <q-item-section avatar><q-icon name="assignment_turned_in" /></q-item-section>
              <q-item-section>Tareas Adjudicadas</q-item-section>
              <q-item-section side>
                <q-badge color="positive" :label="tareasAdjudicadas.length" />
              </q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'perfil'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'perfil'"
            >
              <q-item-section avatar><q-icon name="school" /></q-item-section>
              <q-item-section>Perfil Académico y Saberes</q-item-section>
            </q-item>

            <q-item
              clickable
              v-ripple
              :active="seccionActiva === 'certificado'"
              active-class="bg-red-1 text-primary text-weight-bold"
              @click="seccionActiva = 'certificado'"
            >
              <q-item-section avatar><q-icon name="workspace_premium" /></q-item-section>
              <q-item-section>Certificado UAJMS</q-item-section>
            </q-item>
          </q-list>
        </q-card>
      </div>

      <!-- CONTENIDO PRINCIPAL -->
      <div class="col-12 col-md-9">
        <!-- 1. BUSCAR Y FILTRAR TAREAS DISPONIBLES (Wireframe P3 - R8, R9) -->
        <div v-if="seccionActiva === 'buscar'" class="q-gutter-md">
          <q-card flat bordered class="bg-white q-pa-md">
            <div class="text-h5 text-weight-bold text-secondary q-mb-sm">
              Catálogo de Tareas y Contratos Disponibles
            </div>
            <div class="row q-col-gutter-sm">
              <div class="col-12 col-sm-7">
                <q-input
                  v-model="filtroBusqueda"
                  outlined
                  dense
                  placeholder="Buscar por palabra clave, carrera o habilidad..."
                  @keyup.enter="buscarTareas"
                >
                  <template #append>
                    <q-btn flat round icon="search" @click="buscarTareas" />
                  </template>
                </q-input>
              </div>
              <div class="col-12 col-sm-5">
                <q-select
                  v-model="filtroDuracion"
                  :options="[
                    { label: 'Todas las duraciones (1h - 1 año)', value: 'todas' },
                    { label: 'Puntual (1 hora - 24 horas)', value: 'corta' },
                    { label: 'Corta (1 día - 1 semana / 40h)', value: 'semana' },
                    { label: 'Mediana (1 semana - 1 mes / 160h)', value: 'mes' },
                    { label: 'Larga (Más de 1 mes hasta 1 año)', value: 'larga' },
                  ]"
                  emit-value
                  map-options
                  outlined
                  dense
                  @update:model-value="buscarTareas"
                />
              </div>
            </div>
          </q-card>

          <div v-if="cargandoTareas" class="text-center q-pa-lg">
            <q-spinner color="primary" size="40px" />
          </div>

          <q-card v-else-if="tareasDisponibles.length === 0" flat bordered class="bg-white q-pa-lg text-center">
            <q-icon name="search_off" size="48px" color="grey-5" />
            <p class="text-grey-7 q-mt-sm">No se encontraron tareas abiertas con los filtros seleccionados.</p>
          </q-card>

          <q-card v-for="tarea in tareasDisponibles" :key="tarea.idTarea" flat bordered class="bg-white">
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-h6 text-primary text-weight-bold">{{ tarea.titulo }}</div>
                <q-badge color="secondary" class="q-pa-xs">
                  <q-icon name="schedule" size="14px" class="q-mr-xs" />
                  {{ tarea.duracionHoras }} horas
                </q-badge>
              </div>
              <div class="text-caption text-grey-7 q-mb-sm">
                Oferente: <strong>{{ tarea.nombreOferente }}</strong>
              </div>
              <p class="text-body2 q-mb-sm">{{ tarea.descripcion }}</p>
              <div class="text-caption text-grey-9 q-mb-xs">
                <strong>Entregables:</strong> {{ tarea.entregables }}
              </div>
              <div class="q-mt-xs">
                <q-chip
                  v-for="(skill, i) in tarea.conocimientosReq.split(',')"
                  :key="i"
                  dense
                  color="red-1"
                  text-color="primary"
                  size="sm"
                >
                  {{ skill.trim() }}
                </q-chip>
              </div>
            </q-card-section>
            <q-separator />
            <q-card-actions align="right" class="q-px-md">
              <q-btn
                color="primary"
                icon="how_to_vote"
                label="Postularme"
                @click="abrirModalPostulacion(tarea)"
              />
            </q-card-actions>
          </q-card>
        </div>

        <!-- 2. MIS POSTULACIONES (R9) -->
        <div v-else-if="seccionActiva === 'postulaciones'" class="q-gutter-md">
          <div class="text-h5 text-weight-bold text-secondary">Mis Postulaciones</div>

          <q-card v-if="misPostulaciones.length === 0" flat bordered class="bg-white q-pa-lg text-center">
            <q-icon name="outgoing_mail" size="48px" color="grey-5" />
            <p class="text-grey-7 q-mt-sm">Aún no te has postulado a ninguna tarea.</p>
          </q-card>

          <q-card v-for="post in misPostulaciones" :key="post.idPostulacion" flat bordered class="bg-white">
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-h6 text-secondary text-weight-bold">{{ post.tituloTarea }}</div>
                <q-badge :color="colorEstadoPostulacion(post.estado)">{{ post.estado }}</q-badge>
              </div>
              <div v-if="post.mensaje" class="text-body2 text-grey-8 q-mt-xs">
                Nota enviada: "{{ post.mensaje }}"
              </div>
            </q-card-section>
            <q-card-actions v-if="post.estado === 'ENVIADA'" align="right">
              <q-btn
                flat
                color="negative"
                icon="undo"
                label="Retirar Postulación"
                @click="retirarPostulacion(post.idPostulacion)"
              />
            </q-card-actions>
          </q-card>
        </div>

        <!-- 3. TAREAS ADJUDICADAS Y EJECUCIÓN (Wireframe P3 - R11) -->
        <div v-else-if="seccionActiva === 'adjudicadas'" class="q-gutter-md">
          <div class="text-h5 text-weight-bold text-secondary">Mis Tareas y Contratos Adjudicados</div>

          <q-card v-if="tareasAdjudicadas.length === 0" flat bordered class="bg-white q-pa-lg text-center">
            <q-icon name="work_history" size="48px" color="grey-5" />
            <p class="text-grey-7 q-mt-sm">Todavía no tienes tareas adjudicadas en tu historial.</p>
          </q-card>

          <q-card v-for="tarea in tareasAdjudicadas" :key="tarea.idTarea" flat bordered class="bg-white">
            <q-card-section>
              <div class="row items-center justify-between">
                <div class="text-h6 text-primary text-weight-bold">{{ tarea.titulo }}</div>
                <q-badge :color="colorEstadoTarea(tarea.estado)">{{ tarea.estado }}</q-badge>
              </div>
              <div class="text-caption text-grey-7">
                Oferente: <strong>{{ tarea.nombreOferente }}</strong> | Duración: {{ tarea.duracionHoras }} horas
              </div>
              <p class="text-body2 q-mt-sm q-mb-xs">{{ tarea.descripcion }}</p>
              <div class="text-caption text-grey-8">
                <strong>Entregables acordados:</strong> {{ tarea.entregables }}
              </div>
            </q-card-section>

            <q-separator />

            <q-card-actions align="right" class="q-px-md">
              <q-btn
                v-if="tarea.estado === 'ADJUDICADA'"
                color="info"
                icon="play_arrow"
                label="Iniciar Ejecución"
                @click="cambiarAvanceTarea(tarea.idTarea, 'iniciar')"
              />
              <q-btn
                v-if="['ADJUDICADA', 'EN_EJECUCION'].includes(tarea.estado)"
                color="positive"
                icon="task_alt"
                label="Registrar Entrega Concluida"
                @click="cambiarAvanceTarea(tarea.idTarea, 'entregar')"
              />
              <span v-if="tarea.estado === 'EN_REVISION'" class="text-caption text-accent text-weight-bold">
                Entregado: esperando evaluación de desempeño del oferente
              </span>
            </q-card-actions>
          </q-card>
        </div>

        <!-- 4. PERFIL ACADÉMICO Y CONOCIMIENTOS (Wireframe P3.1 - R5) -->
        <q-card v-else-if="seccionActiva === 'perfil' && perfil" flat bordered class="bg-white">
          <q-card-section>
            <div class="text-h5 text-weight-bold text-secondary">
              Perfil Académico y Conocimientos Adquiridos (UAJMS)
            </div>
            <div class="text-caption text-grey-7">
              Esta información respalda tus postulaciones y queda registrada al momento de adjudicarte una tarea.
            </div>
          </q-card-section>
          <q-separator />
          <q-card-section>
            <q-form @submit.prevent="guardarPerfil" class="q-gutter-md">
              <div class="row q-col-gutter-md">
                <div class="col-12 col-sm-4">
                  <q-input
                    v-model="perfil.nombres"
                    label="Nombres *"
                    outlined
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                </div>
                <div class="col-12 col-sm-4">
                  <q-input
                    v-model="perfil.apellidoPaterno"
                    label="Apellido Paterno *"
                    outlined
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                </div>
                <div class="col-12 col-sm-4">
                  <q-input
                    v-model="perfil.apellidoMaterno"
                    label="Apellido Materno (Opcional)"
                    outlined
                  />
                </div>
              </div>

              <div class="row q-col-gutter-md">
                <div class="col-12 col-sm-6">
                  <q-input
                    v-model="perfil.carrera"
                    label="Carrera UAJMS *"
                    outlined
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                </div>
                <div class="col-12 col-sm-6">
                  <q-input
                    v-model="perfil.avanceAcademico"
                    label="Semestre / Avance Académico *"
                    outlined
                    :rules="[(val) => !!val || 'Obligatorio']"
                  />
                </div>
              </div>

              <q-input
                v-model="perfil.habilidades"
                label="Conocimientos y habilidades adquiridas (separados por coma)"
                type="textarea"
                rows="2"
                outlined
              />

              <div v-if="perfil.habilidades" class="q-gutter-xs">
                <span class="text-caption text-grey-7 q-mr-sm">Vista previa de etiquetas:</span>
                <q-chip
                  v-for="(tag, idx) in perfil.habilidades.split(',').filter((t) => t.trim())"
                  :key="idx"
                  color="secondary"
                  text-color="white"
                  size="sm"
                >
                  {{ tag.trim() }}
                </q-chip>
              </div>

              <div class="row justify-end">
                <q-btn type="submit" color="primary" icon="save" label="Actualizar Saberes y Perfil" :loading="guardando" />
              </div>
            </q-form>
          </q-card-section>
        </q-card>

        <!-- 5. HISTORIAL DE EVALUACIONES Y CERTIFICADO PONDERADO UAJMS (Wireframes P3.1 y P4 - R13, R15) -->
        <div v-else-if="seccionActiva === 'certificado'" class="q-gutter-md">
          <q-card flat bordered class="bg-white">
            <q-card-section class="row items-center justify-between">
              <div>
                <div class="text-h5 text-weight-bold text-secondary">
                  Historial de Desempeño y Certificado UAJMS
                </div>
                <div class="text-caption text-grey-7">
                  Consolidado de tareas evaluadas y calificación ponderada por horas ejecutadas.
                </div>
              </div>
              <q-btn
                color="primary"
                icon="picture_as_pdf"
                label="Descargar Certificado PDF"
                :disable="historialEval.length === 0"
                :loading="descargandoPdf"
                @click="descargarCertificadoPdf"
              />
            </q-card-section>

            <q-separator />

            <q-card-section class="row q-col-gutter-md text-center">
              <div class="col-4">
                <div class="text-h4 text-weight-bold text-primary">{{ resumenHistorial.promedioPonderado }}</div>
                <div class="text-caption text-grey-7">Promedio Ponderado (/100)</div>
              </div>
              <div class="col-4">
                <div class="text-h4 text-weight-bold text-secondary">{{ resumenHistorial.totalTareasConcluidas }}</div>
                <div class="text-caption text-grey-7">Tareas Concluidas</div>
              </div>
              <div class="col-4">
                <div class="text-h4 text-weight-bold text-accent">{{ resumenHistorial.totalHorasAcumuladas }} h</div>
                <div class="text-caption text-grey-7">Horas Certificadas</div>
              </div>
            </q-card-section>
          </q-card>

          <q-card flat bordered class="bg-white">
            <q-card-section>
              <div class="text-subtitle1 text-weight-bold text-secondary q-mb-sm">
                Detalle de Evaluaciones Recibidas
              </div>

              <div v-if="historialEval.length === 0" class="text-center q-pa-md text-grey-7">
                Aún no tienes evaluaciones registradas. Concluye una tarea adjudicada para habilitar tu certificado.
              </div>

              <q-markup-table v-else flat bordered>
                <thead class="bg-grey-2">
                  <tr>
                    <th class="text-left">Tarea / Contrato</th>
                    <th class="text-left">Oferente</th>
                    <th class="text-center">Duración</th>
                    <th class="text-center">Calificación</th>
                    <th class="text-left">Observaciones</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="ev in historialEval" :key="ev.idEvaluacion">
                    <td class="text-weight-bold">{{ ev.tituloTarea }}</td>
                    <td>{{ ev.nombreOferente }}</td>
                    <td class="text-center">{{ ev.duracionHoras }} h</td>
                    <td class="text-center">
                      <q-badge color="positive" class="q-pa-xs">{{ ev.calificacion }} / 100</q-badge>
                    </td>
                    <td>{{ ev.observaciones || 'Sin observaciones' }}</td>
                  </tr>
                </tbody>
              </q-markup-table>
            </q-card-section>
          </q-card>
        </div>
      </div>
    </div>

    <!-- MODAL DE POSTULACIÓN (R9.1) -->
    <q-dialog v-model="modalPostular" persistent>
      <q-card style="min-width: 480px; max-width: 90vw">
        <q-card-section class="bg-primary text-white row items-center">
          <div class="text-h6">Postularme a Tarea</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section class="q-gutter-md">
          <div>
            <div class="text-caption text-grey-7">Convocatoria seleccionada:</div>
            <div class="text-subtitle1 text-weight-bold">{{ tareaAPostular?.titulo }}</div>
            <div class="text-caption">Duración: {{ tareaAPostular?.duracionHoras }} horas</div>
          </div>

          <q-input
            v-model="formPostulacion.mensaje"
            label="Mensaje de presentación o propuesta (Opcional)"
            placeholder="Describe brevemente por qué tus conocimientos se ajustan a esta tarea..."
            type="textarea"
            rows="3"
            outlined
          />

          <q-checkbox
            v-model="formPostulacion.disponibilidad"
            label="Confirmo que tengo disponibilidad de tiempo para cumplir con los plazos y entregables."
            color="primary"
          />
        </q-card-section>

        <q-card-actions align="right" class="q-pa-md">
          <q-btn flat label="Cancelar" v-close-popup />
          <q-btn
            color="primary"
            icon="send"
            label="Enviar Postulación"
            :disable="!formPostulacion.disponibilidad"
            :loading="guardando"
            @click="enviarPostulacion"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useQuasar } from 'quasar';
import { api } from '@/boot/axios';

interface PerfilConsultor {
  idConsultor: number;
  nombres: string;
  apellidoPaterno: string;
  apellidoMaterno?: string;
  carrera: string;
  avanceAcademico: string;
  habilidades?: string;
  promedioPonderado: number;
}

interface Tarea {
  idTarea: number;
  titulo: string;
  descripcion: string;
  entregables: string;
  conocimientosReq: string;
  duracionHoras: number;
  estado: string;
  nombreOferente: string;
}

interface Postulacion {
  idPostulacion: number;
  tituloTarea: string;
  mensaje?: string;
  estado: string;
}

interface Evaluacion {
  idEvaluacion: number;
  tituloTarea: string;
  nombreOferente: string;
  duracionHoras: number;
  calificacion: number;
  observaciones?: string;
}

const $q = useQuasar();

const seccionActiva = ref<'buscar' | 'postulaciones' | 'adjudicadas' | 'perfil' | 'certificado'>('buscar');
const perfil = ref<PerfilConsultor | null>(null);
const guardando = ref(false);

// Catálogo y búsqueda
const tareasDisponibles = ref<Tarea[]>([]);
const filtroBusqueda = ref('');
const filtroDuracion = ref('todas');
const cargandoTareas = ref(false);

// Postulaciones y Adjudicadas
const misPostulaciones = ref<Postulacion[]>([]);
const tareasAdjudicadas = ref<Tarea[]>([]);
const modalPostular = ref(false);
const tareaAPostular = ref<Tarea | null>(null);
const formPostulacion = ref({
  mensaje: '',
  disponibilidad: true,
});

// Historial y Certificado
const historialEval = ref<Evaluacion[]>([]);
const resumenHistorial = ref({
  promedioPonderado: 0,
  totalTareasConcluidas: 0,
  totalHorasAcumuladas: 0,
});
const descargandoPdf = ref(false);

function colorEstadoPostulacion(estado: string) {
  if (estado === 'ACEPTADA') return 'positive';
  if (estado === 'RECHAZADA') return 'negative';
  if (estado === 'RETIRADA') return 'grey';
  return 'info';
}

function colorEstadoTarea(estado: string) {
  if (estado === 'ADJUDICADA') return 'info';
  if (estado === 'EN_EJECUCION') return 'primary';
  if (estado === 'EN_REVISION') return 'accent';
  if (estado === 'FINALIZADA') return 'positive';
  return 'grey';
}

async function buscarTareas() {
  cargandoTareas.value = true;
  let minHoras: number | undefined;
  let maxHoras: number | undefined;

  if (filtroDuracion.value === 'corta') { minHoras = 1; maxHoras = 24; }
  else if (filtroDuracion.value === 'semana') { minHoras = 25; maxHoras = 40; }
  else if (filtroDuracion.value === 'mes') { minHoras = 41; maxHoras = 160; }
  else if (filtroDuracion.value === 'larga') { minHoras = 161; maxHoras = 8760; }

  try {
    const { data } = await api.get('/tareas/publicas', {
      params: {
        busqueda: filtroBusqueda.value || undefined,
        minHoras,
        maxHoras,
      },
    });
    tareasDisponibles.value = data;
  } catch {
    $q.notify({ type: 'negative', message: 'Error al buscar tareas.' });
  } finally {
    cargandoTareas.value = false;
  }
}

async function cargarTodo() {
  try {
    const [resPerfil, resPost, resAdj, resHist] = await Promise.all([
      api.get('/perfiles/consultor/mi-perfil'),
      api.get('/postulaciones/mis-postulaciones'),
      api.get('/postulaciones/mis-adjudicadas'),
      api.get('/evaluaciones/mi-historial'),
    ]);
    perfil.value = resPerfil.data;
    misPostulaciones.value = resPost.data;
    tareasAdjudicadas.value = resAdj.data;
    historialEval.value = resHist.data.evaluaciones;
    resumenHistorial.value = {
      promedioPonderado: resHist.data.promedioPonderado,
      totalTareasConcluidas: resHist.data.totalTareasConcluidas,
      totalHorasAcumuladas: resHist.data.totalHorasAcumuladas,
    };
  } catch {
    $q.notify({ type: 'negative', message: 'Error al sincronizar datos del estudiante.' });
  }
}

function abrirModalPostulacion(tarea: Tarea) {
  tareaAPostular.value = tarea;
  formPostulacion.value = { mensaje: '', disponibilidad: true };
  modalPostular.value = true;
}

async function enviarPostulacion() {
  if (!tareaAPostular.value) return;
  guardando.value = true;
  try {
    await api.post(`/postulaciones/tarea/${tareaAPostular.value.idTarea}`, formPostulacion.value);
    $q.notify({ type: 'positive', message: 'Postulación enviada correctamente.' });
    modalPostular.value = false;
    await cargarTodo();
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'No se pudo enviar la postulación';
    $q.notify({ type: 'negative', message: msg });
  } finally {
    guardando.value = false;
  }
}

async function retirarPostulacion(idPostulacion: number) {
  try {
    await api.patch(`/postulaciones/${idPostulacion}/retirar`);
    $q.notify({ type: 'info', message: 'Postulación retirada.' });
    await cargarTodo();
  } catch {
    $q.notify({ type: 'negative', message: 'No se pudo retirar la postulación.' });
  }
}

async function cambiarAvanceTarea(idTarea: number, accion: 'iniciar' | 'entregar') {
  try {
    await api.patch(`/postulaciones/tarea/${idTarea}/${accion}`);
    $q.notify({
      type: 'positive',
      message: accion === 'iniciar' ? 'Ejecución iniciada.' : 'Entrega registrada. El oferente ya puede evaluarte.',
    });
    await cargarTodo();
  } catch (err: unknown) {
    const msg = (err as { response?: { data?: { error?: string } } })?.response?.data?.error || 'Error al actualizar estado';
    $q.notify({ type: 'negative', message: msg });
  }
}

async function guardarPerfil() {
  if (!perfil.value) return;
  guardando.value = true;
  try {
    await api.put('/perfiles/consultor/mi-perfil', perfil.value);
    $q.notify({ type: 'positive', message: 'Perfil académico y conocimientos actualizados.' });
  } catch {
    $q.notify({ type: 'negative', message: 'Error al actualizar perfil.' });
  } finally {
    guardando.value = false;
  }
}

async function descargarCertificadoPdf() {
  descargandoPdf.value = true;
  try {
    const response = await api.get('/evaluaciones/certificado/descargar', {
      responseType: 'blob',
    });
    const url = window.URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'Certificado_Experiencia_UAJMS.pdf');
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
    $q.notify({ type: 'positive', message: 'Certificado UAJMS descargado correctamente.' });
  } catch {
    $q.notify({ type: 'negative', message: 'Error al generar el certificado PDF.' });
  } finally {
    descargandoPdf.value = false;
  }
}

onMounted(() => {
  void buscarTareas();
  void cargarTodo();
});
</script>
