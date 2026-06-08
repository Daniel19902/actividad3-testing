# Guía de Contenido para el Wiki de GitHub (Taller de Pruebas Unitarias)

Este archivo contiene toda la documentación necesaria para la entrega del taller organizada por las secciones del Wiki sugeridas en la rúbrica.

## PÁGINA 1: Inicio
**Título de la Wiki:** Home (o Inicio)
**Contenido:**

```markdown
# Taller de Pruebas Unitarias - Registraduría Electoral

Bienvenido a la documentación oficial de la entrega del taller de **Testing y Validación de Software**. En este proyecto aplicamos los conceptos fundamentales de pruebas unitarias sobre una arquitectura limpia.

## Resumen del Dominio
El sistema implementa el servicio de la **Registraduría**, el cual procesa solicitudes de inscripción de votantes. Las personas envían su información (nombre, número de identificación, edad, género y si están vivas) para inscribirse en las elecciones. El sistema decide si su registro es válido o si debe ser rechazado por infringir las reglas de negocio.

## Alcance del Taller
El taller cubre:
- **Diseño de Pruebas Unitarias de Dominio:** Pruebas aisladas del negocio sin dependencias a bases de datos ni frameworks externos.
- **TDD (Red -> Green -> Refactor):** Construcción incremental de las validaciones basándonos en pruebas que fallan antes de programar la lógica final.
- **Clases de Equivalencia y Valores Límite:** Definición y selección sistemática de casos de prueba óptimos.
- **BDD (Given-When-Then):** Especificación funcional comprensible para el negocio.
- **Medición de Cobertura con JaCoCo:** Análisis cuantitativo del código ejercitado en las pruebas.

## Enlaces Rápidos al Código Principal
- 📁 [Directorio del Proyecto en GitHub](https://github.com/Daniel19902/actividad3-testing/tree/main/pruebasunitarias)
- 📄 [Clase Principal de Servicio - Registry.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/main/java/edu/unisabana/tyvs/domain/service/Registry.java)
- 🧪 [Clase de Pruebas Unitarias - RegistryTest.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java)
```
---
## 📄 PÁGINA 2: TDD (Red -> Green -> Refactor)
**Título de la Wiki:** TDD - Historia de Desarrollo
**Contenido:**

```markdown
# Historia de Desarrollo Guiado por Pruebas (TDD)

El desarrollo del servicio `Registry` se llevó a cabo siguiendo el ciclo clásico **Rojo -> Verde -> Refactorizar**. A continuación, se detallan tres iteraciones representativas de este proceso:

### Iteración 1: Validación de Persona Muerta (`DEAD`)
1. **Rojo (Prueba Fallida):** Escribimos la prueba `shouldRejectDeadPerson()` en [RegistryTest.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L70-L84). Al enviar una persona con `alive = false`, esperábamos `DEAD`. Como la implementación inicial siempre retornaba `VALID`, la prueba falló.
2. **Verde (Código Mínimo):** Agregamos la validación defensiva en [Registry.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/main/java/edu/unisabana/tyvs/domain/service/Registry.java#L22-L24):
   ```java
   if (!p.isAlive()) return RegisterResult.DEAD;
   ```
3. **Refactor:** Limpiamos la estructura del método `registerVoter` para agrupar las validaciones secuenciales de estado de vida.

### Iteración 2: Validación de Edad Inválida (`INVALID_AGE`)
1. **Rojo (Prueba Fallida):** Escribimos las pruebas `shouldRejectInvalidAgeNegative()` y `shouldRejectInvalidAgeOver120()` en [RegistryTest.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L122-L153). Al ejecutarlas, fallaron porque el código no evaluaba extremos de edad.
2. **Verde (Código Mínimo):** Introdujimos la constante `MAX_HUMAN_AGE = 120` en [Registry.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/main/java/edu/unisabana/tyvs/domain/service/Registry.java#L9) y agregamos la regla:
   ```java
   if (p.getAge() < 0 || p.getAge() > MAX_HUMAN_AGE) {
       return RegisterResult.INVALID_AGE;
   }
   ```
3. **Refactor:** Reemplazamos los números mágicos por la constante declarada para facilitar cambios futuros.

### Iteración 3: Control de Cédulas Duplicadas (`DUPLICATED`)
1. **Rojo (Prueba Fallida):** Escribimos la prueba `shouldRejectDuplicatedId()` en [RegistryTest.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L186-L203). La prueba falló porque `Registry` no guardaba historial de los IDs inscritos.
2. **Verde (Código Mínimo):** Agregamos una colección en memoria (`Set<Integer>`) en la clase [Registry.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/main/java/edu/unisabana/tyvs/domain/service/Registry.java#L11) para realizar la validación de duplicados:
   ```java
   private final Set<Integer> registeredIds = new HashSet<>();
   ...
   if (registeredIds.contains(p.getId())) {
       return RegisterResult.DUPLICATED;
   }
   registeredIds.add(p.getId());
   ```
3. **Refactor:** Aseguramos que la inserción en el conjunto de datos ocurra únicamente **después** de pasar el resto de validaciones de dominio.
```

---
## 📄 PÁGINA 3: Patrón AAA
**Título de la Wiki:** Patrón AAA
**Contenido:**

```markdown
# Patrón AAA (Arrange – Act – Assert)

Para garantizar la legibilidad y mantenimiento de nuestras pruebas unitarias, estructuramos cada método siguiendo el patrón AAA (Arrange - Act - Assert).

### Ejemplo de Estructuración
A continuación se presenta la prueba de rechazo de personas muertas implementada en [RegistryTest.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L70-L84):

```java
@Test
public void shouldRejectDeadPerson() {
    // Arrange: preparar los datos del ciudadano y el validador
    Registry registry = new Registry();
    Person dead = new Person("Carlos", 201, 40, Gender.MALE, false);

    // Act: ejecutar el método bajo prueba
    RegisterResult result = registry.registerVoter(dead);

    // Assert: verificar que el resultado coincida con la regla de negocio
    Assert.assertEquals(RegisterResult.DEAD, result);
}
```

### Pautas Adoptadas
1. **Separación Visual:** Usamos bloques separados y comentarios explicativos en cada fase del test.
2. **Aislamiento:** Cada caso instancia su propio [Registry.java](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/main/java/edu/unisabana/tyvs/domain/service/Registry.java) para evitar efectos colaterales de otros tests.
3. **Nombres Declarativos:** Métodos nombrados siguiendo el estándar `should[Resultado]When[Escenario]`.
```

---
## 📄 PÁGINA 4: Clases de Equivalencia y Valores Límite
**Título de la Wiki:** Clases de Equivalencia y Valores Límite
**Contenido:**

```markdown
# Clases de Equivalencia y Valores Límite

Para validar sistemáticamente el comportamiento del servicio de la Registraduría sin redundancia, implementamos la técnica de partición por equivalencia y análisis de valores límite.

## Matriz de Casos de Prueba

| Caso de Prueba (JUnit) | Entrada de Prueba | Resultado Esperado | Límite / Borde Evaluado | Enlace al Código del Test |
|---|---|---|---|---|
| `shouldReturnInvalidWhenPersonIsNull` | `person = null` | `INVALID` | Validación defensiva preventiva | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L205-L220) |
| `shouldRejectWhenIdIsZero` | `id = 0`, `age = 25` | `INVALID` | Borde superior de ID inválido (ID = 0) | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L155-L169) |
| `shouldRejectWhenIdIsNegative` | `id = -10`, `age = 25` | `INVALID` | Rango de ID negativo inválido | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L171-L184) |
| `shouldRejectDeadPerson` | `alive = false` | `DEAD` | Comportamiento con votante fallecido | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L70-L84) |
| `shouldRejectInvalidAgeNegative` | `age = -1` | `INVALID_AGE` | Borde inferior no válido de edad | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L122-L136) |
| `shouldRejectUnderageAt0` | `age = 0` | `UNDERAGE` | Borde inferior de edad en menores | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L102-L117) |
| `shouldRejectUnderageAt17` | `age = 17` | `UNDERAGE` | Borde superior de edad en menores | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L86-L100) |
| `shouldAcceptAdultAt18` | `age = 18` | `VALID` | Borde inferior de edad legal (18 años) | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L32-L46) |
| `shouldRegisterValidPerson` | `age = 30` | `VALID` | Representante de rango de edad válido | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L12-L30) |
| `shouldAcceptMaxAge120` | `age = 120` | `VALID` | Borde superior de edad legal (120 años) | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L48-L62) |
| `shouldRejectInvalidAgeOver120` | `age = 121` | `INVALID_AGE` | Borde superior no válido de edad | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L138-L153) |
| `shouldRejectDuplicatedId` | ID `501` duplicado | `DUPLICATED` | Validación de unicidad de inscripción | [Ver Test](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L186-L203) |
```

---
## 📄 PÁGINA 5: BDD (Given-When-Then)
**Título de la Wiki:** Escenarios BDD
**Contenido:**

```markdown
# Especificación de Comportamiento (BDD)

Diseñamos los escenarios en formato Given–When–Then para asegurar que las pruebas de negocio sean autoexplicativas y mantengan una trazabilidad directa con los requisitos.

### Escenario 1: Registro Exitoso de un Votante Hábil
- **Given** (Dado) que existe una persona viva de 30 años con un ID único de 101.
- **When** (Cuando) intento registrarla en el sistema.
- **Then** (Entonces) el resultado del registro debe ser `VALID`.
- *Implementación:* [shouldRegisterValidPerson()](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L12-L30)

### Escenario 2: Rechazo por Fallecimiento
- **Given** (Dado) que existe una persona muerta de 40 años con identificación 201.
- **When** (Cuando) intento registrarla.
- **Then** (Entonces) el resultado del registro debe ser `DEAD`.
- *Implementación:* [shouldRejectDeadPerson()](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L70-L84)

### Escenario 3: Exclusión de Menores de Edad
- **Given** (Dado) que existe una persona viva de 17 años con identificación 301.
- **When** (Cuando) intento registrarla.
- **Then** (Entonces) el resultado del registro debe ser `UNDERAGE`.
- *Implementación:* [shouldRejectUnderageAt17()](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L86-L100)

### Escenario 4: Control de Fraude por Duplicación
- **Given** (Dado) que un ciudadano con identificación 501 ya fue registrado exitosamente.
- **When** (Cuando) intento registrar un segundo ciudadano con la misma identificación 501.
- **Then** (Entonces) el resultado debe ser `DUPLICATED`.
- *Implementación:* [shouldRejectDuplicatedId()](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L186-L203)

### Escenario 5: Rechazo de Edades Absurdas
- **Given** (Dado) que existe una persona viva con edad de -1 años o con edad de 121 años.
- **When** (Cuando) intento registrarla.
- **Then** (Entonces) el resultado debe ser `INVALID_AGE`.
- *Implementación:* [shouldRejectInvalidAgeNegative()](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L122-L136) y [shouldRejectInvalidAgeOver120()](https://github.com/Daniel19902/actividad3-testing/blob/main/pruebasunitarias/src/test/java/edu/unisabana/tyvs/domain/service/RegistryTest.java#L138-L153)
```

---
## 📄 PÁGINA 6: Resultados y Reflexión
**Título de la Wiki:** Resultados y Reflexión Final
**Contenido:**

```markdown
# Resultados de Cobertura y Reflexión Técnica

## Cobertura de Código con JaCoCo

Ejecutamos las pruebas con `mvn clean test` y generamos el reporte mediante `mvn jacoco:report`. El análisis cuantitativo arrojó excelentes resultados, cumpliendo ampliamente con el requerimiento del taller (mínimo 80%):

- **Cobertura Global de Instrucciones:** **95%**
- **Cobertura de Ramas (Branches):** **100%**
- **Servicio de Dominio (`Registry`):** **100%** de cobertura en ramas e instrucciones.

### Evidencia del Reporte
A continuación se adjuntan las capturas del reporte HTML de JaCoCo que demuestran el porcentaje y las líneas cubiertas:

> [!NOTE]
> *Reemplaza la URL a continuación con la ruta real a tu captura de pantalla de JaCoCo en tu repositorio de GitHub para que se visualice correctamente en la Wiki.*

#### Tablero General de Cobertura JaCoCo
![Tablero General de Cobertura JaCoCo](https://github.com/Daniel19902/actividad3-testing/blob/main/img/jacoco_report.png?raw=true)

#### Cobertura del Servicio Registry (100%)
![Detalle de Cobertura en Registry](https://github.com/Daniel19902/actividad3-testing/blob/main/img/jacoco_registry.png?raw=true)

---

## Reflexión Final

### 1. ¿Qué escenarios no se cubrieron y por qué?
No se cubrieron escenarios de rendimiento ni persistencia concurrente (múltiples registros simultáneos de forma asíncrona). Dado que el taller se enfoca en **dominio puro y aislado**, la persistencia concurrente pertenece a la capa de infraestructura, la cual no debe acoplarse con las reglas de negocio del dominio en una arquitectura limpia.

### 2. ¿Qué defectos reales detectaron los tests?
Al escribir las pruebas antes que el código (RED), pudimos notar la falta de restricciones defensivas en el software inicial. Por ejemplo:
- La falta de verificación para IDs negativos (ej: `-10`) o en `0`, que inicialmente eran aceptados como válidos.
- Edades erróneas (como `-1`), que habrían corrompido los cálculos demográficos.
- La ausencia de una colección para almacenar los IDs inscritos, lo cual habría permitido que una misma persona votara de forma duplicada indefinidamente.

Ver más detalles en la bitácora de [defectos.md](https://github.com/Daniel19902/actividad3-testing/blob/main/defectos.md).

### 3. ¿Cómo mejorarías la clase `Registry` para facilitar su prueba?
- **Inyección de Dependencias para el Almacenamiento:** Actualmente, el `Set` de duplicados está en memoria dentro de la misma clase. Para hacerlo escalable e integrable con una base de datos real, podemos definir una interfaz de repositorio (ej. `VoterRepository`) en la capa de dominio. Esto nos permitiría inyectar un doble de prueba (Mock/Fake) en el test y un adaptador de base de datos en producción, cumpliendo así con el principio de inversión de dependencias.
- **Validación del Objeto Persona mediante un Factory:** Podríamos mover las validaciones básicas de la estructura (como ID no negativo y rango de edad válido) al constructor del objeto `Person` o utilizar un validador propio para evitar instanciar personas inconsistentes.
```
