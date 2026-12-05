# Proyecto 3: Club Deportivo Séneca

**Diseño y Programación Orientada a Objetos (ISIS-1226)**  
**Grupo 1:** Felipe Castillo, María Paula Duque y Susana Herrera

Sistema del club deportivo con interfaz gráfica en Swing. Las reglas del negocio están en los gestores desde el Proyecto 1; en el Proyecto 2 la interfaz eran consolas y en el Proyecto 3 se reemplazaron por ventanas, con gráficas hechas con JFreeChart. Al iniciar se cargan los datos de la carpeta `datos/` y se guardan ahí al cerrar sesión.

## 1. Cómo ejecutar

### Desde Eclipse

1. **File > Import > General > Existing Projects into Workspace** y escoger esta carpeta. Aparece el proyecto **Proyecto3**.
2. El proyecto ya trae en el build path las dos librerías de `lib/` y JUnit 5. Si Eclipse marca error en alguna, ir a **Build Path > Configure Build Path > Libraries > Add JARs...** y agregar:
   - `lib/jfreechart-1.5.6.jar` (gráficas)
   - `lib/org.json-1.6-20240205.jar` (persistencia en JSON)
3. Clic derecho en `src/presentacion/FLogin.java` > **Run As > Java Application**.

Se necesita Java 17 o superior (se probó con Java 21 y 25).

### Desde la terminal (macOS o Linux)

```bash
javac -d bin -cp "lib/*" $(find src -name "*.java")
java -cp "bin:lib/*" presentacion.FLogin
```

En Windows el separador del classpath es `;` en lugar de `:`.

## 2. Usuarios de prueba

Todos están en `datos/usuarios.json`. Al iniciar sesión se abre la ventana del rol, con un botón por área.

| Login | Contraseña | Rol | Qué conviene probar |
|---|---|---|---|
| `admin` | `123` | Administrador | Todas las áreas administrativas y "Gráficas del club" |
| `e1` | `pass` | Entrenador (Águilas FC, Halcones FC) | Equipos y partidos internos, entrenamientos y resultados de partidos de práctica |
| `e2`, `e3` | `pass` | Entrenadores (baloncesto; Gaviotas y Panteras Voley) | Partidos oficiales de los que son responsables |
| `f1` | `pass` | Fisioterapeuta | Tienda, turnos y sugerencias, torneos |
| `s1` a `s9` | `pass` | Socios de academias | `s1`, `s2`, `s3` y `s8` juegan tenis y tienen historial de ELO |
| `j1` a `j14`, `b1` a `b14` y los demás socios | `pass` | Socios de equipos | `j1` tiene un bono de torneo para la tienda |
| `x1`, `x2`, `x3` | `pass` | Participantes externos | Solo ven "Torneos internos" |

Si una operación no cumple alguna regla del club, la ventana muestra el motivo y no cambia nada. Al cerrar sesión o la ventana del rol se guardan los cambios en `datos/`.

## 3. Qué se puede hacer con cada rol

| Rol | Áreas (ventanas) |
|---|---|
| Socio | Deportes y competencias · Academias y prácticas · Tienda y cafetería · Torneos internos |
| Entrenador | Equipos y partidos internos · Entrenamientos · Tienda y cafetería · Turnos y sugerencias · Torneos internos |
| Fisioterapeuta | Tienda y cafetería · Turnos y sugerencias · Torneos internos |
| Participante externo | Torneos internos |
| Administrador | Equipos y jugadores · Competencias externas · Academias y reservas · Inventario de tienda y cafetería · Turnos y sugerencias del personal · Reportes y mensualidades · Torneos internos · Gráficas del club |

### Gráficas del club (administrador)

Cada gráfica se calcula en un método del gestor con los datos del sistema y se actualiza sola cuando cambian (patrón Observer).

| Gráfica | Tipo | Filtros | Método que la calcula |
|---|---|---|---|
| Resultados de un equipo | Pastel | Equipo; competencia o partidos internos | `GestorDeportes.consultarResultados` |
| Estadísticas por jugador | Barras | Equipo; dato (goles, puntos o aces); competencia o partidos internos | `GestorDeportes.consultarDatoPorJugador` |
| Evolución del ELO | Líneas | Disciplina y jugador | `GestorAcademias.consultarEvolucionELO` |
| Ingresos por rubro | Barras | Fecha inicial de un rango de 5 días; por día o total | `GestorReportes.consultarIngresosPorRubro` |
| Evolución de una competencia (complementaria) | Líneas | Competencia | `GestorCompetencias.consultarEvolucionPuntos` |

Los datos de ejemplo de ventas y mensualidades van del 23 de noviembre al 4 de diciembre de 2026. La fecha del club es la del computador; si en los últimos 5 días no hubo ingresos, la gráfica de ingresos abre en los últimos 5 días que sí tienen.

## 4. Estructura

```text
Proyecto3/
├── .project, .classpath        # Proyecto de Eclipse (Proyecto3)
├── lib/                        # jfreechart-1.5.6.jar y org.json-1.6-20240205.jar
├── datos/                      # Un archivo JSON por área (usuarios, deportes, competencias,
│                               # torneos, academias, entrenamiento, tienda, personal)
├── docs/
│   ├── documentacion_Diagramas_Secuencia_modelo.pdf   # Documento de diseño
│   ├── Historias de Usuario - Proyecto 3.pdf         # Historias de usuario (banco oficial y torneos HU-TI)
│   ├── historias-usuario.pdf                          # Historias del Proyecto 2, como historial
│   ├── diagrama-clases-diseno.pdf   (.png, .uxf)      # Diagrama de clases completo
│   ├── diagrama-alto-nivel.pdf      (.png, .uxf)      # Alto nivel del sistema
│   ├── diagrama-alto-nivel-interfaz.pdf (.png, .uxf)  # Alto nivel de la interfaz y su relación con el dominio
│   └── diagramas/
│       ├── secuencias/          # Diagramas de secuencia: imagenes/ y fuentes Mermaid en formato_raiz/
│       │   └── proyecto2/       # Versiones del Proyecto 2 (con consolas), como historial
│       └── sustentacion/        # Diagramas de flujo y de estados
├── src/
│   ├── presentacion/           # Interfaz Swing: FLogin, ventanas por rol (FRol) y por área (FArea),
│   │                           # un subpaquete por área y graficas/ (JFreeChart)
│   ├── controlador/            # Controlador: única entrada de la interfaz a la lógica
│   ├── logica/                 # Club y los nueve gestores (heredan de Gestor, que es Observable)
│   ├── modelo/                 # Clases del dominio, un subpaquete por área
│   ├── persistencia/           # Carga y guardado en JSON (CentralPersistencia)
│   ├── excepciones/            # Jerarquía con base en ClubException
│   ├── consola/                # Consolas del Proyecto 2, solo como referencia
│   └── pruebas/                # Programas de prueba de la Entrega 2
└── test/                       # Pruebas JUnit 5
```

## 5. Arquitectura en pocas palabras

- **Las reglas están en los gestores.** `Club` guarda el estado y cada gestor tiene las reglas de un área. Un gestor valida todo antes de modificar algo y, si una regla no se cumple, lanza una `ClubException` con el motivo.
- **El Controlador es la única entrada de la interfaz a la lógica.** Carga y guarda el club, guarda el usuario de la sesión y tiene una sola instancia de cada gestor. Las ventanas le piden el gestor; nunca crean uno.
- **MVC con Observer.** `Gestor` hereda de `Observable` y cada método que cambia algo termina con `notificar(...)`. Los paneles que muestran datos implementan `Observer` y se actualizan solos, aunque estén en otra ventana.
- **Los paneles no conocen a los gestores.** Le piden todo a su ventana, y solo la ventana habla con el Controlador. La lógica y el modelo no importan nada de Swing.

El documento de diseño (`docs/documentacion_Diagramas_Secuencia_modelo.pdf`) explica estas decisiones con los diagramas.

## 6. Pruebas

Las pruebas están en `test/`, con los mismos paquetes de `src/`. Para correrlas: clic derecho sobre la carpeta `test` > **Run As > JUnit Test**. Son **212 pruebas**.

- **Unitarias** (`test/modelo`, `test/persistencia`): una clase del modelo o de persistencia sin gestor.
- **De integración** (`test/logica`): llaman a los gestores, con al menos un caso aceptado y uno rechazado por regla.
- Las pruebas no usan los archivos de `datos/`: cada `ClubDePrueba...` arma un club pequeño en memoria con una fecha fija, así dan lo mismo cualquier día.
- El nombre de cada prueba empieza por la historia que verifica (por ejemplo `huS07...` o `rf10...`). El documento de historias (`docs/Historias de Usuario - Proyecto 3.pdf`) dice qué pruebas cubren cada historia.

## 7. Persistencia

`CentralPersistencia` carga y guarda todo el club con un módulo por área (`IPersistenciaArea`), cada uno con su archivo en `datos/`. Los datos se cargan cuando `FLogin` crea el Controlador y se guardan al cerrar sesión o al cerrar la ventana del rol. Para volver a los datos de ejemplo después de probar: `git restore datos/`.
