# DAWI_T1_Alfaro_Gutierrez_Wilfredo_Jesus

API REST de Biblioteca: Spring Boot 3.3 + Spring Data JPA + MySQL (Java 17).

## Puesta en marcha
1. Ejecutar `database/biblioteca.sql` en MySQL.
2. Ajustar usuario/clave en `src/main/resources/application.yaml`.
3. STS: *File > Import > Existing Maven Projects*, luego *Run As > Spring Boot App*.
4. API en `http://localhost:8080/api/libros`.

## Pruebas rápidas (curl)
```
# 201 crear
curl -i -X POST localhost:8080/api/libros -H "Content-Type: application/json" \
  -d '{"titulo":"Clean Architecture","autor":"Robert C. Martin","isbn":"9780134494166","stock":8}'
# 400 isbn inválido
curl -i -X POST localhost:8080/api/libros -H "Content-Type: application/json" \
  -d '{"titulo":"X","autor":"Y","isbn":"123","stock":1}'
# 409 isbn duplicado
curl -i -X POST localhost:8080/api/libros -H "Content-Type: application/json" \
  -d '{"titulo":"Clean Code","autor":"Robert C. Martin","isbn":"9780132350884","stock":10}'
# 200 / 404
curl -i localhost:8080/api/libros
curl -i localhost:8080/api/libros/1
curl -i localhost:8080/api/libros/999
# PUT 200
curl -i -X PUT localhost:8080/api/libros/1 -H "Content-Type: application/json" \
  -d '{"titulo":"Clean Code 2","autor":"Robert C. Martin","isbn":"9780132350884","stock":12}'
# DELETE 204
curl -i -X DELETE localhost:8080/api/libros/2
# Reservas: 200 / 400 / 409 (libro 3 sin stock) / 422 / 404
curl -i -X POST localhost:8080/api/libros/1/reservas -H "Content-Type: application/json" -d '{"cantidad":3}'
curl -i -X POST localhost:8080/api/libros/1/reservas -H "Content-Type: application/json" -d '{"cantidad":-5}'
curl -i -X POST localhost:8080/api/libros/3/reservas -H "Content-Type: application/json" -d '{"cantidad":1}'
curl -i -X POST localhost:8080/api/libros/1/reservas -H "Content-Type: application/json" -d '{"cantidad":100}'
curl -i -X POST localhost:8080/api/libros/999/reservas -H "Content-Type: application/json" -d '{"cantidad":1}'
```

## Pruebas y cobertura (mínimo 50 %)
```
mvn clean verify
```
- Ejecuta las pruebas unitarias (Mockito + MockMvc standalone, no requieren MySQL).
- JaCoCo genera el reporte en `target/site/jacoco/index.html` y **falla el build si la cobertura es menor al 50 %**.

## Buenas prácticas aplicadas
- Sin `@Autowired`: inyección por constructor (máx. 2 parámetros).
- Se inyectan interfaces (`LibroService`, `LibroRepository`), no clases concretas.
- Ningún constructor con más de 3 parámetros (DTOs y entidad con getters/setters).

## Estructura (igual a la vista en clase)
```
src/main/java/com/cibertec/biblioteca
  configuration/  GlobalExceptionHandler, LibroModelAssembler
  controllers/    LibroController
  models/         ErrorResponse, LibroDTO, LibroEntity, ReservaDTO
  repositories/   ILibroRepository
  services/       ILibroService, LibroService
  BibliotecaApplication
src/main/resources/application.yaml
src/test/java/com/cibertec/biblioteca
  controllers/    LibroControllerTest
  services/       LibroServiceTest
  BibliotecaApplicationTests   (usa H2 en memoria, no requiere MySQL)
```
Los errores 404/409/422/400 del negocio se lanzan con `ResponseStatusException` y los
convierte `GlobalExceptionHandler` al formato `ErrorResponse` del swagger.
Las respuestas incluyen `_links` (HATEOAS) generados por `LibroModelAssembler`.
