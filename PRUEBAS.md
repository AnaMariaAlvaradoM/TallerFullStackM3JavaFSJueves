# Matriz de pruebas · Alquiler de herramientas

Completa una fila por caso (mínimo 12). Escribe el **Esperado ANTES de probar** y el **Obtenido** después, en Swagger o en la app.
Ejemplo de una fila llena: `| 1 | Alquiler válido de 3 días | Pedro | Taladro, del +2 al +4 | 201 · 3 días · $ 75.000 | 201 · igual |`


**Fecha de ejecución:** 2026-12-04  
**Resumen:** 18 pruebas exitosas / 2 discrepancias detectadas (Casos #7 y #16)

| # | Regla o caso | Como quién | Datos | Esperado | Obtenido | Estado |
|---|---|---|---|---|---|---|
| 1 | Alquiler válido de 3 días | Pedro | Taladro (id 1), del +10 al +12 | 201 · dias 3 · valorTotal 75.000 · deposito 100.000 · RESERVADO | `201` · id 3 · dias 3 · valorTotal 75000 · deposito 100000 · `RESERVADO` | ✅ |
| 2 | Alquiler de un solo día | Pedro | Pulidora (id 2), del +20 al +20 | 201 · dias 1 · valorTotal 22.000 | `201` · id 4 · dias 1 · valorTotal 22000 · deposito 80000 · `RESERVADO` | ✅ |
| 3 | Límite: 15 días exactos | Diana | Andamio (id 4), del +30 al +44 | 201 · dias 15 · valorTotal 225.000 | `201` · id 5 · dias 15 · valorTotal 225000 · deposito 120000 · `RESERVADO` | ✅ |
| 4 | Más de 15 días | Diana | Andamio (id 4), del +50 al +65 (16 días) | 400 · mensaje menciona 15 | `400` | ✅ |
| 5 | Fin anterior al inicio | Pedro | Taladro, inicio +12, fin +10 | 400 | `400` | ✅ |
| 6 | Inicio en una fecha pasada | Pedro | Taladro, inicio ayer, fin mañana | 400 | `400` | ✅ |
| 7 | Límite: empezar hoy sí se puede | Pedro | Guadañadora (id 5), de hoy a +1 | 201 | `409` *(Ver nota 1)* | ❌ |
| 8 | Cuarto alquiler activo | Pedro | Taladro, del +60 al +61 (ya tiene los casos 1, 2 y 7) | 409 · mensaje de máximo 3 | `409` | ✅ |
| 9 | Herramienta retirada | Diana | Nivel láser (id 6), del +40 al +41 | 409 | `409` | ✅ |
| 10 | Herramienta que no existe | Diana | herramientaId 999999 | 404 | `404` | ✅ |
| 11 | Cancelar lo propio | Pedro | Cancelar el alquiler del caso 2 | 200 · estado CANCELADO (libera un cupo de Pedro) | `200` · id 4 · estado `CANCELADO` | ✅ |
| 12 | Unidad única disponible | Diana | Mezcladora (id 3, 1 unidad), del +70 al +72 | 201 | `201` · id 6 · dias 3 · valorTotal 180000 · `RESERVADO` | ✅ |
| 13 | Cruce con la única unidad | Pedro | Mezcladora, del +72 al +74 (comparte el día 72) | 409 · no hay unidades | `409` | ✅ |
| 14 | Límite: el día justo después | Pedro | Mezcladora, del +73 al +74 | 201 | `201` · id 7 · dias 2 · valorTotal 120000 · `RESERVADO` | ✅ |
| 15 | Cancelar lo de otro | Pedro | Cancelar el alquiler de Diana del caso 3 | 403 | `403` | ✅ |
| 16 | Cancelar uno que empieza hoy | Pedro | Cancelar el alquiler del caso 7 | 409 | `401` · *"No estás autenticado"* *(Ver nota 2)* | ❌ |
| 17 | Cancelar uno ya cancelado | Pedro | Cancelar de nuevo el del caso 2 | 409 | `409` | ✅ |
| 18 | El administrador no alquila | Hernán | POST válido con Taladro | 403 | `403` | ✅ |
| 19 | Sin token | Sin sesión | POST válido | 401 | `401` · *"No estás autenticado"* | ✅ |
| 20 | Mis alquileres solo trae los propios | Pedro | GET /api/alquileres/mios | 200 · solo alquileres de Pedro | `200` · Retorna 5 registros correspondientes únicamente a `clienteId: 2` (Pedro Salazar) | ✅ |
