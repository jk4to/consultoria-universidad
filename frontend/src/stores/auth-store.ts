import { defineStore } from 'pinia';
import { api } from '@/boot/axios';


export interface UsuarioSesion {
  idUsuario: number;
  correo: string;
  rol: 'CONSULTOR_CASUAL' | 'OFERENTE' | 'ADMINISTRADOR';
}

export interface RegistroPayload {
  correo: string;
  password: string;
  rol: 'CONSULTOR_CASUAL' | 'OFERENTE';
  tipoOferente?: string;
  razonSocial?: string;
  contacto?: string;
  nombres?: string;
  apellidoPaterno?: string;
  apellidoMaterno?: string;
  carrera?: string;
  avanceAcademico?: string;
  habilidades?: string;
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    usuario: JSON.parse(localStorage.getItem('usuario') || 'null') as UsuarioSesion | null,
  }),

  getters: {
    estaAutenticado: (state) => !!state.token && !!state.usuario,
    esOferente: (state) => state.usuario?.rol === 'OFERENTE',
    esConsultor: (state) => state.usuario?.rol === 'CONSULTOR_CASUAL',
    esAdmin: (state) => state.usuario?.rol === 'ADMINISTRADOR',
  },

  actions: {
    guardarSesion(token: string, usuario: UsuarioSesion) {
      this.token = token;
      this.usuario = usuario;
      localStorage.setItem('token', token);
      localStorage.setItem('usuario', JSON.stringify(usuario));
    },

    async login(correo: string, password: string) {
      const { data } = await api.post('/auth/login', { correo, password });
      this.guardarSesion(data.token, {
        idUsuario: data.idUsuario,
        correo: data.correo,
        rol: data.rol,
      });
      return data;
    },

    async registrar(payload: RegistroPayload) {
      const { data } = await api.post('/auth/registro', payload);
      this.guardarSesion(data.token, {
        idUsuario: data.idUsuario,
        correo: data.correo,
        rol: data.rol,
      });
      return data;
    },

    cerrarSesion() {
      this.token = '';
      this.usuario = null;
      localStorage.removeItem('token');
      localStorage.removeItem('usuario');
    },
  },
});
