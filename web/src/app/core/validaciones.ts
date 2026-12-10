import { NuevaCuenta } from './auth.service';

export const MAX_DIAS = 15;
const MS_POR_DIA = 86400000;

export interface DatosAlquiler {
  fechaInicio: string;
  fechaFin: string;
}

// '2026-11-10' -> número de día. Date.UTC evita que la zona horaria corra el día.
function numeroDeDia(fecha: string): number {
  const [anio, mes, dia] = fecha.split('-').map(Number);
  return Date.UTC(anio, mes - 1, dia) / MS_POR_DIA;
}

// La fecha de hoy en el computador, como 'AAAA-MM-DD'
export function hoyComoTexto(): string {
  const hoy = new Date();
  const mes = String(hoy.getMonth() + 1).padStart(2, '0');
  const dia = String(hoy.getDate()).padStart(2, '0');
  return `${hoy.getFullYear()}-${mes}-${dia}`;
}

// Cuenta el primero y el último: del 10 al 12 son 3. 0 si falta una fecha o están invertidas.
export function calcularDias(fechaInicio: string, fechaFin: string): number {
  if (!fechaInicio || !fechaFin) {
    return 0;
  }
  const dias = numeroDeDia(fechaFin) - numeroDeDia(fechaInicio) + 1;
  return dias > 0 ? dias : 0;
}

// Lista de errores. Vacía = se puede enviar.
export function validarAlquiler(datos: DatosAlquiler, hoy: string): string[] {
  const errores: string[] = [];

  if (!datos.fechaInicio) {
    errores.push('Escoge la fecha de inicio');
  }
  if (!datos.fechaFin) {
    errores.push('Escoge la fecha de fin');
  }
  if (errores.length > 0) {
    return errores;
  }

  if (numeroDeDia(datos.fechaFin) < numeroDeDia(datos.fechaInicio)) {
    errores.push('La fecha de fin no puede ser anterior a la de inicio');
  }
  if (numeroDeDia(datos.fechaInicio) < numeroDeDia(hoy)) {
    errores.push('La fecha de inicio ya pasó');
  }
  if (calcularDias(datos.fechaInicio, datos.fechaFin) > MAX_DIAS) {
    errores.push(`No se alquila por más de ${MAX_DIAS} días`);
  }

  return errores;
}

// Mismas reglas que RegistroRequest del backend, más la confirmación de contraseña
export function validarCuenta(cuenta: NuevaCuenta, confirmacion: string): string[] {
  const errores: string[] = [];

  if (!cuenta.nombre.trim()) {
    errores.push('El nombre es obligatorio');
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cuenta.email)) {
    errores.push('El email no tiene un formato válido');
  }
  if (cuenta.password.length < 8) {
    errores.push('La contraseña debe tener al menos 8 caracteres');
  }
  if (cuenta.password !== confirmacion) {
    errores.push('Las contraseñas no coinciden');
  }

  return errores;
}