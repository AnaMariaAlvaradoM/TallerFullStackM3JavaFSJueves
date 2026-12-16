export function calcularDias(fechaInicio: string, fechaFin: string): number {
  if (!fechaInicio || !fechaFin) {
    return 0;
  }

  const inicio = parsearFecha(fechaInicio);
  const fin = parsearFecha(fechaFin);

  if (inicio === null || fin === null) {
    return 0;
  }

  if (inicio > fin) {
    return 0;
  }

  const unDiaEnMs = 24 * 60 * 60 * 1000;
  return Math.floor((fin - inicio) / unDiaEnMs) + 1;
}

export function validarAlquiler(datos: { fechaInicio: string; fechaFin: string }, hoy: string): string[] {
  const errores: string[] = [];

  if (!datos.fechaInicio) {
    errores.push('La fecha de inicio es requerida');
  }
  if (!datos.fechaFin) {
    errores.push('La fecha de fin es requerida');
  }

  if (!datos.fechaInicio || !datos.fechaFin) {
    return errores;
  }

  const inicio = parsearFecha(datos.fechaInicio);
  const fin = parsearFecha(datos.fechaFin);
  const fechaHoy = parsearFecha(hoy);

  if (inicio === null || fin === null || fechaHoy === null) {
    return errores;
  }

  if (inicio > fin) {
    errores.push('La fecha de fin debe ser posterior a la fecha de inicio');
  }

  if (inicio < fechaHoy) {
    errores.push('La fecha de inicio no puede ser anterior a hoy');
  }

  const dias = calcularDias(datos.fechaInicio, datos.fechaFin);
  if (dias > 15) {
    errores.push('El alquiler no puede exceder 15 días');
  }

  return errores;
}

export function validarCuenta(
  datos: { nombre: string; email: string; password: string },
  confirmacion: string
): string[] {
  const errores: string[] = [];

  if (!datos.nombre || datos.nombre.trim().length === 0) {
    errores.push('El nombre es obligatorio');
  }

  if (!datos.email || datos.email.trim().length === 0) {
    errores.push('El email es obligatorio');
  } else if (!datos.email.includes('@') || !datos.email.includes('.')) {
    errores.push('El email no tiene un formato válido');
  }

  if (!datos.password || datos.password.length < 8) {
    errores.push('La contraseña debe tener al menos 8 caracteres');
  }

  if (datos.password !== confirmacion) {
    errores.push('La confirmación de la contraseña no coincide');
  }

  return errores;
}

function parsearFecha(fecha: string): number | null {
  const partes = fecha.split('-');
  if (partes.length !== 3) {
    return null;
  }

  const anio = parseInt(partes[0], 10);
  const mes = parseInt(partes[1], 10) - 1;
  const dia = parseInt(partes[2], 10);

  if (isNaN(anio) || isNaN(mes) || isNaN(dia)) {
    return null;
  }

  return Date.UTC(anio, mes, dia);
}
