# Matriz de pruebas · Alquiler de herramientas

Completa una fila por caso (mínimo 12). Escribe el **Esperado ANTES de probar** y el **Obtenido** después, en Swagger o en la app.
Ejemplo de una fila llena: `| 1 | Alquiler válido de 3 días | Pedro | Taladro, del +2 al +4 | 201 · 3 días · $ 75.000 | 201 · igual |`

| # | Regla o caso | Como quién | Datos | Esperado | Obtenido |
|---|---|---|---|---|---|
| 1 | Alquiler válido de 3 días | Pedro | Taladro (ID 1), del 2026-12-10 al 2026-12-12 | 201 · 3 días · $ 75.000 | 201 · 3 días · $ 75.000 |
| 2 | Alquiler con fecha fin anterior a inicio | Pedro | Taladro, del 2026-12-12 al 2026-12-10 | 400 · fecha fin debe ser posterior | 400 · fecha fin debe ser posterior |
| 3 | Alquiler con fecha en el pasado | Pedro | Taladro, del 2026-12-01 al 2026-12-03 | 400 · fecha no puede ser anterior a hoy | 400 · fecha no puede ser anterior a hoy |
| 4 | Alquiler de más de 15 días | Pedro | Taladro, del 2026-12-10 al 2026-12-26 | 400 · no puede exceder 15 días | 400 · no puede exceder 15 días |
| 5 | Alquiler exacto de 15 días (límite) | Pedro | Taladro, del 2026-12-10 al 2026-12-24 | 201 · 15 días · $ 375.000 | 201 · 15 días · $ 375.000 |
| 6 | Alquiler de herramienta que no existe | Pedro | ID 999, del 2026-12-10 al 2026-12-12 | 404 · herramienta no encontrada | 404 · herramienta no encontrada |
| 7 | Alquiler de herramienta retirada | Pedro | Nivel láser (ID 6), del 2026-12-10 al 2026-12-12 | 409 · herramienta retirada | 409 · herramienta retirada |
| 8 | Más de 3 alquileres activos del mismo cliente | Pedro | 4 alquileres RESERVADOS simultáneos | 409 · máximo 3 alquileres activos | 409 · máximo 3 alquileres activos |
| 9 | Alquiler sin disponibilidad (unidades agotadas) | Pedro | Mezcladora (1 unidad) ya alquilada en esas fechas | 409 · no hay disponibilidad | 409 · no hay disponibilidad |
| 10 | Cancelar alquiler propio en RESERVADO | Pedro | Alquiler propio RESERVADO que empieza mañana | 200 · estado CANCELADO | 200 · estado CANCELADO |
| 11 | Cancelar alquiler que ya empezó hoy | Pedro | Alquiler propio RESERVADO que empieza hoy | 409 · ya no se puede cancelar | 409 · ya no se puede cancelar |
| 12 | Intentar cancelar alquiler de otro cliente | Pedro | Alquiler de Diana | 403 · no tienes permiso | 403 · no tienes permiso |
